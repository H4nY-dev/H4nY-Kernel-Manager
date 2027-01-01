package com.h4ny.kernelmanager.ui.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.h4ny.kernelmanager.data.diagnostics.*
import com.h4ny.kernelmanager.data.profiles.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.h4ny.kernelmanager.H4nYApplication
import com.h4ny.kernelmanager.data.monitoring.MonitoringMetric
import com.h4ny.kernelmanager.data.monitoring.MonitoringSample
import com.h4ny.kernelmanager.data.monitoring.MonitoringTarget
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle

typealias DiagnosticUiState =
    com.h4ny.kernelmanager.data.monitoring.DiagnosticUiState

class DiagnosticViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val controller =
        (application as H4nYApplication).monitoringController

    private val foregroundOwner = Any()
    private val profileEngine by lazy {
        (application as H4nYApplication).cpuProfileEngine
    }
    private val _profiles = MutableStateFlow(CpuProfilesUiState())
    internal val profiles = _profiles.asStateFlow()

    private fun profilesAvailable(): Boolean {
        val current = state.value
        val integration = (current.snapshot?.integration as? DiagnosticResult.Available)?.value
            ?: return false
        return _profiles.value.foreground && !current.isRefreshing &&
            !current.isVerifyingRoot && integration.rootAccess == RootAccessState.GRANTED &&
            integration.compatibility == KernelCompatibility.COMPATIBLE &&
            integration.device == "onclite" && integration.kernelRelease == PROFILE_KERNEL &&
            (integration.selinux as? DiagnosticResult.Available)?.value == SelinuxState.ENFORCING
    }

    internal fun refreshProfiles() = runProfileAction(null)
    internal fun applyProfile(profile: CpuProfile) {
        val inspection = _profiles.value.inspection ?: return
        if (inspection.recoveryRequired || inspection.storageError ||
            inspection.snapshot == null) return
        runProfileAction { profileEngine.apply(profile) }
    }

    internal fun restoreProfile() {
        if (_profiles.value.inspection?.canRestore != true) return
        runProfileAction { profileEngine.restoreOriginal() }
    }

    private fun runProfileAction(action: (suspend () -> CpuProfileResult)?) {
        if (!profilesAvailable() || _profiles.value.busy) return
        _profiles.value = _profiles.value.copy(busy = true, result = null)
        viewModelScope.launch {
            try {
                val result = action?.invoke()
                val inspection = profileEngine.inspect()
                _profiles.value = _profiles.value.copy(
                    inspection = inspection,
                    result = result?.status
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _profiles.value = _profiles.value.copy(
                    inspection = null, result = CpuProfileStatus.UNAVAILABLE
                )
            } finally {
                _profiles.value = _profiles.value.copy(busy = false)
            }
        }
    }

    val state: StateFlow<DiagnosticUiState> =
        controller.state

    fun setMonitoringForeground(active: Boolean) {
        if (_profiles.value.foreground != active) {
            _profiles.value = _profiles.value.copy(foreground = active, inspection = null)
        }
        controller.setForegroundOwner(
            foregroundOwner,
            active
        )
    }

    fun setMonitoringTarget(target: MonitoringTarget) {
        controller.setMonitoringTarget(target)
    }

    fun setMonitoringPaused(paused: Boolean) {
        controller.setMonitoringPaused(paused)
    }

    fun isMonitoringPausedByUser(): Boolean =
        controller.isMonitoringPausedByUser()

    fun history(
        metric: MonitoringMetric
    ): List<MonitoringSample> =
        controller.history(metric)

    fun historyRevision(metric: MonitoringMetric): StateFlow<Long> =
        controller.historyRevision(metric)

    fun refresh() {
        controller.refresh()
    }

    fun verifyRootAccess() {
        controller.verifyRootAccess()
    }

    override fun onCleared() {
        controller.setForegroundOwner(
            foregroundOwner,
            false
        )

        super.onCleared()
    }
}

internal data class CpuProfilesUiState(
    val foreground: Boolean = false,
    val busy: Boolean = false,
    val inspection: CpuProfileInspection? = null,
    val result: CpuProfileStatus? = null
)

/**
 * Only expose the values a given screen/section actually consumes.
 * DiagnosticResult timestamps and unrelated sampling groups must not
 * invalidate an otherwise unchanged screen.
 */
@Composable
internal fun <T> DiagnosticViewModel.collectSelection(
    scrollState: ScrollableState? = null,
    select: (DiagnosticUiState) -> T
): State<T> {
    val selectedFlow = remember(this, scrollState, select) {
        val updates = if (scrollState == null) {
            state
        } else {
            state.whileScrollIdle(scrollState)
        }
        updates.map(select).distinctUntilChanged()
    }
    val initialSelection = remember(selectedFlow) {
        select(state.value)
    }

    return selectedFlow.collectAsStateWithLifecycle(
        initialValue = initialSelection
    )
}

internal data class DiagnosticScreenStatus(
    val isRefreshing: Boolean,
    val isVerifyingRoot: Boolean,
    val hasError: Boolean,
    val hasSnapshot: Boolean
)

@Composable
internal fun DiagnosticViewModel.collectScreenStatus() =
    collectSelection {
        DiagnosticScreenStatus(
            it.isRefreshing, it.isVerifyingRoot,
            it.hasError, it.snapshot != null
        )
    }
