package com.h4ny.kernelmanager.data.monitoring

import kotlinx.coroutines.flow.collect
import android.app.Application
import android.os.SystemClock
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticRepository
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticSnapshot
import com.h4ny.kernelmanager.data.diagnostics.RootAccessState
import com.h4ny.kernelmanager.data.diagnostics.RuntimeIntegrationInformation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class DiagnosticUiState(
    val snapshot: DiagnosticSnapshot? = null,
    val isRefreshing: Boolean = false,
    val isVerifyingRoot: Boolean = false,
    val hasError: Boolean = false,
    val monitoringStatus: MonitoringStatus =
        MonitoringStatus.STOPPED,
    val monitoringPausedByUser: Boolean = false,
    val backgroundServiceActive: Boolean = false,
    val monitoringConfiguration: MonitoringConfiguration =
        MonitoringConfiguration()
)

internal class SharedMonitoringController(
    application: Application
) {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var foregroundOwner: Any? = null

    fun setForegroundOwner(owner: Any, active: Boolean) {
        if (active) {
            foregroundOwner = owner
            setMonitoringForeground(true)
        } else if (foregroundOwner === owner) {
            foregroundOwner = null
            setMonitoringForeground(false)
        }
    }


    private val repository =
        DiagnosticRepository(application)

    private val _state =
        MutableStateFlow(DiagnosticUiState())

    val state: StateFlow<DiagnosticUiState> =
        _state.asStateFlow()

    private var diagnosticJob: Job? = null

    private val diagnosticMutex = Mutex()
    private val monitoringScheduler = MonitoringScheduler()
    private val monitoringHistory = MonitoringHistory()

    private val liveEngine = LiveSamplingEngine(
        repository,
        monitoringHistory
    )

    private var monitoringJob: Job? = null
    private var foreground = false
    private var rootVerificationCompleted = false

    private var backgroundServiceActive = false

    private val monitoringPreferences =
        com.h4ny.kernelmanager.data.repository.PreferencesRepository(
            application
        )

    private var configuration =
        MonitoringConfiguration()

    fun setMonitoringConfiguration(
        value: MonitoringConfiguration
    ) {
        if (configuration == value) return

        val previousIntervals = effectiveIntervals()

        configuration = value

        _state.value = _state.value.copy(
            monitoringConfiguration = value
        )

        if (previousIntervals != effectiveIntervals()) {
            restartMonitoring()
        }

        initializeBackgroundDiagnostics()
    }

    fun setBackgroundServiceActive(active: Boolean) {
        if (backgroundServiceActive == active) return

        backgroundServiceActive = active

        _state.value = _state.value.copy(
            backgroundServiceActive = active
        )

        if (!foreground && !active) {
            diagnosticJob?.cancel()
        }

        restartMonitoring()
        initializeBackgroundDiagnostics()
    }

    private fun initializeBackgroundDiagnostics() {
        if (
            backgroundRequested() &&
            !pausedByUser &&
            _state.value.snapshot == null
        ) {
            runDiagnostics(verifyRoot = false)
        }
    }

    private fun backgroundRequested(): Boolean =
        backgroundServiceActive &&
            configuration.mode != MonitoringMode.FOREGROUND_ONLY

    private fun effectiveIntervals(): Map<SamplingGroup, Long> {
        val intervals = mutableMapOf<SamplingGroup, Long>()

        if (backgroundRequested()) {
            intervals.putAll(
                BackgroundMonitoringPolicy.intervals(configuration)
            )
        }

        if (foreground) {
            MonitoringPolicy.groups(monitoringTarget)
                .forEach { group ->
                    intervals[group] = minOf(
                        intervals[group] ?: Long.MAX_VALUE,
                        group.intervalMillis
                    )
                }
        }

        return intervals
    }
    private var pausedByUser = false

    private var monitoringTarget =
        MonitoringTarget.DASHBOARD

    private var monitoringGeneration = 0L

    fun setMonitoringForeground(active: Boolean) {
        if (foreground == active) return

        foreground = active

        if (!active && !backgroundRequested()) {
            diagnosticJob?.cancel()
        }

        restartMonitoring()

        if (
            active &&
            (!rootVerificationCompleted ||
                _state.value.snapshot == null)
        ) {
            verifyRootAccess()
        }
    }

    fun setMonitoringTarget(target: MonitoringTarget) {
        if (monitoringTarget == target) return

        monitoringTarget = target
        restartMonitoring()
    }

    fun setMonitoringPaused(paused: Boolean) {
        if (pausedByUser == paused) return

        pausedByUser = paused

        _state.value = _state.value.copy(
            monitoringPausedByUser = paused
        )

        restartMonitoring()
        initializeBackgroundDiagnostics()
    }

    fun isMonitoringPausedByUser(): Boolean =
        pausedByUser

    fun history(
        metric: MonitoringMetric
    ): List<MonitoringSample> =
        monitoringHistory.snapshot(
            metric,
            SystemClock.elapsedRealtime()
        )

    fun historyRevision(metric: MonitoringMetric): StateFlow<Long> =
        monitoringHistory.revision(metric)

    private fun stopMonitoring() {
        if (monitoringJob?.isActive == true) {
            monitoringHistory.markDiscontinuity(
                SystemClock.elapsedRealtime()
            )
        }

        monitoringGeneration++
        monitoringJob?.cancel()
        monitoringJob = null
    }

    private fun restartMonitoring() {
        stopMonitoring()

        monitoringHistory.prune(SystemClock.elapsedRealtime())
        val intervals = effectiveIntervals()

        val status = when {
            pausedByUser ->
                MonitoringStatus.PAUSED_BY_USER

            !foreground && !backgroundRequested() ->
                MonitoringStatus.PAUSED_IN_BACKGROUND

            intervals.isEmpty() ->
                MonitoringStatus.PAUSED_IN_SETTINGS

            _state.value.isRefreshing ||
                _state.value.isVerifyingRoot ||
                _state.value.snapshot == null ->
                MonitoringStatus.STOPPED

            else -> MonitoringStatus.RUNNING
        }

        _state.value = _state.value.copy(
            monitoringStatus = status
        )

        if (status != MonitoringStatus.RUNNING) return

        val generation = monitoringGeneration

        monitoringJob = scope.launch(start = CoroutineStart.LAZY) {
            try {
                diagnosticMutex.withLock {
                    currentCoroutineContext().ensureActive()
                    liveEngine.resetCpuBaseline()
                }

                monitoringScheduler.run(intervals) { group, interval ->
                    diagnosticMutex.withLock {
                        currentCoroutineContext().ensureActive()

                        val snapshot = _state.value.snapshot
                            ?: return@withLock

                        val updated = liveEngine.sample(
                            group = group,
                            snapshot = snapshot,
                            allowRoot =
                                runtime.rootAccess ==
                                    RootAccessState.GRANTED,
                            intervalMillis = interval
                        )

                        currentCoroutineContext().ensureActive()

                        if (generation == monitoringGeneration) {
                            monitoringHistory.prune(
                                SystemClock.elapsedRealtime()
                            )
                            _state.value = _state.value.copy(
                                snapshot = updated,
                                hasError = false
                            )
                        }
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (generation == monitoringGeneration) {
                    _state.value = _state.value.copy(
                        monitoringStatus =
                            MonitoringStatus.STOPPED,
                        hasError = true
                    )
                }
            }
        }
        monitoringJob?.start()
    }


    private var runtime =
        RuntimeIntegrationInformation()



    fun refresh() {
        // Recheck the version and existing root authorization only for
        // a user-initiated foreground refresh, not background initialization.
        runDiagnostics(
            verifyRoot = false,
            recheckAuthorizedRoot = foreground &&
                runtime.rootAccess == RootAccessState.GRANTED
        )
    }

    // Startup verification or explicit user recheck.
    fun verifyRootAccess() {
        runDiagnostics(verifyRoot = true)
    }

    private fun runDiagnostics(
        verifyRoot: Boolean,
        recheckAuthorizedRoot: Boolean = false
    ) {

        if (verifyRoot && !foreground) return
        if (!foreground && !backgroundRequested()) return
        if (diagnosticJob?.isCompleted == false) return

        stopMonitoring()

        diagnosticJob = scope.launch(start = CoroutineStart.LAZY) {

            var cancelled = false

            _state.value = _state.value.copy(
                isRefreshing = !verifyRoot,
                isVerifyingRoot = verifyRoot,
                hasError = false
            )

            try {
                diagnosticMutex.withLock {
                currentCoroutineContext().ensureActive()

                if (verifyRoot || (recheckAuthorizedRoot && foreground)) {
                    runtime = RuntimeIntegrationInformation()

                    runtime =
                        repository.verifyRuntimeIntegration()

                    rootVerificationCompleted = true
                }

                _state.value = _state.value.copy(
                    snapshot = repository.snapshot(runtime),
                    monitoringStatus = MonitoringStatus.STOPPED
                )
                }

            } catch (error: CancellationException) {
                cancelled = true
                throw error

            } catch (error: Exception) {
                runtime = RuntimeIntegrationInformation()

                _state.value = _state.value.copy(
                    snapshot = null,
                    hasError = true
                )

            } finally {
                _state.value = _state.value.copy(
                    isRefreshing = false,
                    isVerifyingRoot = false
                )

                diagnosticJob = null
                restartMonitoring()

                if (
                    foreground &&
                    (
                        (cancelled &&
                            _state.value.snapshot == null) ||
                        (!verifyRoot &&
                            !rootVerificationCompleted)
                    )
                ) {
                    verifyRootAccess()
                } else if (cancelled) {
                    initializeBackgroundDiagnostics()
                }
            }
        }
        diagnosticJob?.start()
    }

    init {
        scope.launch {
            monitoringPreferences.monitoringConfiguration.collect {
                setMonitoringConfiguration(it)
            }
        }
    }
}
