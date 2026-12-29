package com.h4ny.kernelmanager.data.diagnostics

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class CpuDiagnosticSource(
    private val reader: KernelFileReader,
    private val rootSource: RootDiagnosticSource
) {
    private companion object {
        const val CPU_ROOT = "/sys/devices/system/cpu"
        const val POLICY_ROOT = "$CPU_ROOT/cpufreq"
        const val SAMPLE_INTERVAL_MS = 1000L
    }

    private fun <T> DiagnosticResult<T>.valueOrNull(): T? =
        when (this) {
            is DiagnosticResult.Available -> value
            is DiagnosticResult.Unavailable -> null
        }

    private suspend fun readSysfs(path: String): String? =
        reader.readPath(path, DiagnosticSource.SYSFS)
            .valueOrNull()

    private suspend fun readNumber(path: String): Long? =
        readSysfs(path)?.toLongOrNull()
            ?.takeIf { it >= 0L }

    private suspend fun readPolicy(
        id: Int
    ): CpuPolicyInformation {
        val path = "$POLICY_ROOT/policy$id"

        return CpuPolicyInformation(
            id = id,
            relatedCpus = readSysfs("$path/related_cpus")
                ?.let(CpuDiagnosticParser::parseCpuList),
            currentFrequencyKhz =
                readNumber("$path/scaling_cur_freq"),
            minimumFrequencyKhz =
                readNumber("$path/scaling_min_freq"),
            maximumFrequencyKhz =
                readNumber("$path/scaling_max_freq"),
            hardwareMinimumKhz =
                readNumber("$path/cpuinfo_min_freq"),
            hardwareMaximumKhz =
                readNumber("$path/cpuinfo_max_freq"),
            driver = readSysfs("$path/scaling_driver"),
            governor = readSysfs("$path/scaling_governor"),
            availableGovernors =
                readSysfs("$path/scaling_available_governors")
                    ?.split(Regex("\\s+"))
                    .orEmpty(),
            availableFrequenciesKhz =
                readSysfs("$path/scaling_available_frequencies")
                    ?.split(Regex("\\s+"))
                    ?.mapNotNull { it.toLongOrNull() }
                    ?.filter { it > 0L }
                    .orEmpty(),
            totalTransitions =
                readNumber("$path/stats/total_trans"),
            timeInState =
                readSysfs("$path/stats/time_in_state")
                    ?.let(CpuDiagnosticParser::parseTimeInState)
                    .orEmpty()
        )
    }

    private suspend fun readThermalSensors(
        allowRoot: Boolean
    ):
        List<CpuThermalSensor> {

        val root = "/sys/class/thermal"

        val acceptedNames = setOf(
            "apc1-cpu0-usr",
            "apc1-cpu1-usr",
            "apc1-cpu2-usr",
            "apc1-cpu3-usr",
            "cpuss0-usr"
        )

        val sensors = mutableListOf<CpuThermalSensor>()

        val discoveredIds = File(root).list()
            .orEmpty()
            .mapNotNull { name ->
                Regex("thermal_zone([0-9]+)")
                    .matchEntire(name)
                    ?.groupValues
                    ?.get(1)
                    ?.toIntOrNull()
                    ?.takeIf { it in 0..1023 }
            }
            .distinct()
            .sorted()

        // Known Onclite zones are additional discovery hints.
        // Sensor identity is always validated by its type.
        val zoneIds = (
            discoveredIds + listOf(5, 6, 7, 8, 28)
        ).distinct().sorted()

        for (id in zoneIds) {
            val path = "$root/thermal_zone$id"

            val name = readSysfs("$path/type")
                ?: continue

            if (name !in acceptedNames) continue

            val raw = readSysfs("$path/temp")
                ?.toLongOrNull()
                ?: continue

            val celsius = raw / 1000.0

            if (celsius !in -40.0..150.0) continue

            sensors.add(
                CpuThermalSensor(
                    zoneId = id,
                    name = name,
                    temperatureCelsius = celsius
                )
            )
        }

        if (
            allowRoot &&
            !sensors.map { it.name }.containsAll(acceptedNames)
        ) {
            val rootData = rootSource.readCpuThermal()
                .valueOrNull()

            rootData?.lineSequence()?.forEach { line ->
                val fields = line.split('\t')

                if (fields.size != 3) return@forEach

                val id = fields[0].toIntOrNull()
                    ?: return@forEach

                val name = fields[1]
                val raw = fields[2].toLongOrNull()
                    ?: return@forEach

                val celsius = raw / 1000.0

                if (
                    id in 0..1023 &&
                    name in acceptedNames &&
                    celsius in -40.0..150.0 &&
                    sensors.none { it.zoneId == id }
                ) {
                    sensors.add(
                        CpuThermalSensor(id, name, celsius)
                    )
                }
            }
        }

        return sensors.sortedBy { it.zoneId }
    }

    private suspend fun readIdleStates(
        cpus: List<Int>
    ): List<CpuIdleState> {

        val states = mutableListOf<CpuIdleState>()

        for (cpu in cpus) {
            val root = "$CPU_ROOT/cpu$cpu/cpuidle"

            val ids = File(root).list()
                .orEmpty()
                .mapNotNull { name ->
                    Regex("state([0-9]+)")
                        .matchEntire(name)
                        ?.groupValues
                        ?.get(1)
                        ?.toIntOrNull()
                        ?.takeIf { it in 0..63 }
                }
                .distinct()
                .sorted()

            for (id in ids) {
                val path = "$root/state$id"

                states.add(
                    CpuIdleState(
                        cpuId = cpu,
                        stateId = id,
                        name = readSysfs("$path/name"),
                        description = readSysfs("$path/desc"),
                        latencyMicroseconds =
                            readNumber("$path/latency"),
                        residencyMicroseconds =
                            readNumber("$path/residency"),
                        usageCount =
                            readNumber("$path/usage"),
                        timeMicroseconds =
                            readNumber("$path/time")
                    )
                )
            }
        }

        return states
    }

    suspend fun snapshot(
        allowRoot: Boolean = false
    ): CpuInformation =
        withContext(Dispatchers.IO) {

            val direct = reader.read(KernelNode.CPU_STAT)

            val useRoot = allowRoot &&
                direct is DiagnosticResult.Unavailable

            val firstResult = if (useRoot) {
                rootSource.readCpuStat()
            } else {
                direct
            }

            val first = firstResult.valueOrNull()
                ?.let(CpuDiagnosticParser::parseCpuStat)
                .orEmpty()

            val online = reader.read(KernelNode.CPU_ONLINE)
                .valueOrNull()
                ?.let(CpuDiagnosticParser::parseCpuList)

            val possible = readSysfs("$CPU_ROOT/possible")
                ?.let(CpuDiagnosticParser::parseCpuList)

            val processor = reader.read(KernelNode.CPU_INFO)
                .valueOrNull()
                ?.lineSequence()
                ?.firstOrNull {
                    it.substringBefore(":").trim() == "Hardware"
                }
                ?.substringAfter(":")
                ?.trim()
                ?.takeIf { it.isNotEmpty() }

            val policyIds = File(POLICY_ROOT).list()
                .orEmpty()
                .mapNotNull { name ->
                    Regex("policy([0-9]+)")
                        .matchEntire(name)
                        ?.groupValues
                        ?.get(1)
                        ?.toIntOrNull()
                        ?.takeIf { it in 0..255 }
                }
                .distinct()
                .sorted()

            val policies = policyIds.map { readPolicy(it) }

            if (first.isNotEmpty()) {
                delay(SAMPLE_INTERVAL_MS)
            }

            val secondResult = if (first.isEmpty()) {
                null
            } else if (useRoot) {
                rootSource.readCpuStat()
            } else {
                reader.read(KernelNode.CPU_STAT)
            }

            val second = secondResult?.valueOrNull()
                ?.let(CpuDiagnosticParser::parseCpuStat)
                .orEmpty()

            val usage = second.mapNotNull { (name, current) ->
                val previous = first[name]
                    ?: return@mapNotNull null

                val percent = CpuDiagnosticParser.utilization(
                    previous, current
                ) ?: return@mapNotNull null

                name to percent
            }.toMap()

            val coreUsage = usage.mapNotNull { (name, value) ->
                val id = name.removePrefix("cpu").toIntOrNull()
                    ?: return@mapNotNull null

                id to value
            }.toMap()

            CpuInformation(
                processor = processor,
                architecture = Build.SUPPORTED_ABIS.firstOrNull(),
                onlineCpus = online,
                possibleCpus = possible,
                totalUsagePercent = usage["cpu"],
                coreUsagePercent = coreUsage,
                policies = policies,
                thermalSensors = readThermalSensors(allowRoot),
                idleStates = readIdleStates(online.orEmpty())
            )
        }

    internal suspend fun sampleFrequencies(
        policies: List<CpuPolicyInformation>
    ): List<CpuPolicyInformation> =
        withContext(Dispatchers.IO) {
            policies.map { policy ->
                policy.copy(
                    currentFrequencyKhz = readNumber(
                        "$POLICY_ROOT/policy${policy.id}/scaling_cur_freq"
                    )?.takeIf { it > 0L }
                )
            }
        }

    internal suspend fun sampleThermal(
        allowRoot: Boolean
    ): List<CpuThermalSensor> =
        withContext(Dispatchers.IO) {
            readThermalSensors(allowRoot)
        }

    internal suspend fun sampleStatistics(
        cpu: CpuInformation
    ): CpuInformation =
        withContext(Dispatchers.IO) {
            cpu.copy(
                policies = cpu.policies.map { policy ->
                    val path = "$POLICY_ROOT/policy${policy.id}"

                    policy.copy(
                        totalTransitions =
                            readNumber("$path/stats/total_trans"),
                        timeInState =
                            readSysfs("$path/stats/time_in_state")
                                ?.let(CpuDiagnosticParser::parseTimeInState)
                                .orEmpty()
                    )
                },
                idleStates = readIdleStates(
                    cpu.onlineCpus.orEmpty()
                )
            )
        }

}
