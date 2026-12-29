package com.h4ny.kernelmanager.data.monitoring

import android.os.SystemClock
import com.h4ny.kernelmanager.data.diagnostics.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal class LiveSamplingEngine(
    private val repository: DiagnosticRepository,
    private val history: MonitoringHistory
) {
    private var previousCpuCounters =
        emptyMap<String, CpuTimes>()

    private var previousCpuTimestamp: Long? = null

    fun resetCpuBaseline() {
        previousCpuCounters = emptyMap()
        previousCpuTimestamp = null
    }

    suspend fun sample(
        group: SamplingGroup,
        snapshot: DiagnosticSnapshot,
        allowRoot: Boolean,
        intervalMillis: Long = group.intervalMillis
    ): DiagnosticSnapshot {

        require(intervalMillis > 0L)

        currentCoroutineContext().ensureActive()

        return when (group) {
            SamplingGroup.CPU_USAGE ->
                sampleCpuUsage(snapshot, allowRoot, intervalMillis)

            SamplingGroup.MEMORY ->
                sampleMemory(snapshot, intervalMillis)

            SamplingGroup.BATTERY ->
                sampleBattery(snapshot, intervalMillis)

            SamplingGroup.CPU_FREQUENCY ->
                snapshot.copy(
                    cpu = snapshot.cpu.copy(
                        policies = repository.sampleLiveFrequencies(
                            snapshot.cpu.policies
                        )
                    )
                )

            SamplingGroup.CPU_ONLINE -> {
                val result = repository.sampleLiveOnline()

                val online =
                    (result as? DiagnosticResult.Available)
                        ?.value
                        ?.let(CpuDiagnosticParser::parseCpuList)

                snapshot.copy(
                    cpuOnline = result,
                    cpu = snapshot.cpu.copy(
                        onlineCpus = online
                    )
                )
            }

            SamplingGroup.CPU_THERMAL -> {
                val sensors =
                    repository.sampleLiveThermal(allowRoot)

                currentCoroutineContext().ensureActive()

                val cpu = snapshot.cpu.copy(
                    thermalSensors = sensors
                )

                history.append(
                    MonitoringMetric.CPU_TEMPERATURE,
                    SystemClock.elapsedRealtime(),
                    cpu.temperatureCelsius?.toFloat(),
                    intervalMillis
                )

                snapshot.copy(cpu = cpu)
            }

            SamplingGroup.CPU_STATISTICS ->
                snapshot.copy(
                    cpu = repository.sampleLiveCpuStatistics(
                        snapshot.cpu
                    )
                )

            SamplingGroup.RAM_DETAILS ->
                snapshot.copy(
                    ram = repository.sampleLiveRamDetails(
                        allowRoot
                    )
                )

            SamplingGroup.BATTERY_DETAILS ->
                snapshot.copy(
                    batteryDetails =
                        repository.sampleLiveBatteryDetails(
                            allowRoot
                        )
                )
        }
    }

    private suspend fun sampleCpuUsage(
        snapshot: DiagnosticSnapshot,
        allowRoot: Boolean,
        intervalMillis: Long
    ): DiagnosticSnapshot {

        val counters =
            repository.sampleLiveCpuCounters(allowRoot)

        currentCoroutineContext().ensureActive()

        val now = SystemClock.elapsedRealtime()
        val previousTime = previousCpuTimestamp

        val validBaseline =
            previousTime != null &&
            now > previousTime &&
            now - previousTime <= intervalMillis * 3L

        val usage = if (validBaseline) {
            counters.mapNotNull { (name, current) ->
                val previous = previousCpuCounters[name]
                    ?: return@mapNotNull null

                val value = CpuDiagnosticParser.utilization(
                    previous,
                    current
                ) ?: return@mapNotNull null

                name to value
            }.toMap()
        } else {
            emptyMap()
        }

        previousCpuCounters = counters
        previousCpuTimestamp = now

        val total = usage["cpu"]

        val cores = usage.mapNotNull { (name, value) ->
            val id = name.removePrefix("cpu").toIntOrNull()
                ?: return@mapNotNull null

            id to value
        }.toMap()

        history.append(
            MonitoringMetric.CPU_USAGE,
            now,
            total?.toFloat(),
            intervalMillis
        )

        return snapshot.copy(
            cpu = snapshot.cpu.copy(
                totalUsagePercent = total,
                coreUsagePercent = cores
            )
        )
    }

    private suspend fun sampleMemory(
        snapshot: DiagnosticSnapshot,
        intervalMillis: Long
    ): DiagnosticSnapshot {

        val result = repository.sampleLiveMemory()

        currentCoroutineContext().ensureActive()

        val memory =
            (result as? DiagnosticResult.Available)?.value

        val usage = memory?.let {
            if (
                it.totalBytes > 0L &&
                it.availableBytes in 0L..it.totalBytes
            ) {
                (it.totalBytes - it.availableBytes) *
                    100.0 / it.totalBytes
            } else {
                null
            }
        }

        history.append(
            MonitoringMetric.RAM_USAGE,
            SystemClock.elapsedRealtime(),
            usage?.toFloat(),
            intervalMillis
        )

        return snapshot.copy(memory = result)
    }

    private suspend fun sampleBattery(
        snapshot: DiagnosticSnapshot,
        intervalMillis: Long
    ): DiagnosticSnapshot {

        val result = repository.sampleLiveBattery()

        currentCoroutineContext().ensureActive()

        val battery =
            (result as? DiagnosticResult.Available)?.value

        history.append(
            MonitoringMetric.BATTERY_LEVEL,
            SystemClock.elapsedRealtime(),
            battery?.levelPercent?.toFloat(),
            intervalMillis
        )

        return snapshot.copy(battery = result)
    }
}
