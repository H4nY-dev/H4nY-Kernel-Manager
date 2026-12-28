package com.h4ny.kernelmanager.data.diagnostics

data class CpuTimes(
    val counters: List<Long>
)

data class CpuPolicyInformation(
    val id: Int,
    val relatedCpus: List<Int>?,
    val currentFrequencyKhz: Long?,
    val minimumFrequencyKhz: Long?,
    val maximumFrequencyKhz: Long?,
    val hardwareMinimumKhz: Long?,
    val hardwareMaximumKhz: Long?,
    val driver: String?,
    val governor: String?,
    val availableGovernors: List<String>,
    val availableFrequenciesKhz: List<Long>,
    val totalTransitions: Long?,
    val timeInState: Map<Long, Long>
)

data class CpuThermalSensor(
    val zoneId: Int,
    val name: String,
    val temperatureCelsius: Double
)

data class CpuIdleState(
    val cpuId: Int,
    val stateId: Int,
    val name: String?,
    val description: String?,
    val latencyMicroseconds: Long?,
    val residencyMicroseconds: Long?,
    val usageCount: Long?,
    val timeMicroseconds: Long?
)

data class CpuInformation(
    val processor: String?,
    val architecture: String?,
    val onlineCpus: List<Int>?,
    val possibleCpus: List<Int>?,
    val totalUsagePercent: Double?,
    val coreUsagePercent: Map<Int, Double>,
    val policies: List<CpuPolicyInformation>,
    val thermalSensors: List<CpuThermalSensor>,
    val idleStates: List<CpuIdleState>
) {
    val temperatureCelsius: Double?
        get() = thermalSensors
            .maxOfOrNull { it.temperatureCelsius }
}

object CpuDiagnosticParser {

    fun parseCpuList(text: String): List<Int>? {
        if (text.isBlank()) return emptyList()

        val result = sortedSetOf<Int>()

        for (token in text.trim().split(Regex("[,\\s]+"))) {
            val parts = token.split("-")

            if (parts.size !in 1..2) return null

            val first = parts.first().toIntOrNull()
                ?: return null

            val last = parts.last().toIntOrNull()
                ?: return null

            if (first !in 0..255 ||
                last !in first..255
            ) return null

            result.addAll(first..last)
        }

        return result.toList()
    }

    fun parseCpuStat(text: String): Map<String, CpuTimes> {
        val result = mutableMapOf<String, CpuTimes>()

        for (line in text.lineSequence()) {
            val fields = line.trim().split(Regex("\\s+"))
            val name = fields.firstOrNull() ?: continue

            if (!name.matches(Regex("cpu[0-9]*"))) continue
            if (fields.size < 9) continue

            // Exclude guest and guest_nice:
            // already included in user and nice.
            val counters = fields.drop(1).take(8)
                .mapNotNull { it.toLongOrNull() }

            if (counters.size != 8 ||
                counters.any { it < 0L }
            ) continue

            result[name] = CpuTimes(counters)
        }

        return result
    }

    fun utilization(
        previous: CpuTimes,
        current: CpuTimes
    ): Double? {
        if (previous.counters.size != 8 ||
            current.counters.size != 8
        ) return null

        val delta = current.counters.zip(previous.counters)
            .map { (now, before) -> now - before }

        if (delta.any { it < 0L }) return null

        val total = delta.sumOf { it.toDouble() }
        val idle = delta[3].toDouble() + delta[4]

        if (total <= 0.0) return null

        return ((total - idle) / total * 100.0)
            .coerceIn(0.0, 100.0)
    }

    fun parseTimeInState(text: String): Map<Long, Long> =
        text.lineSequence().mapNotNull { line ->
            val fields = line.trim().split(Regex("\\s+"))

            if (fields.size != 2) {
                return@mapNotNull null
            }

            val frequency = fields[0].toLongOrNull()
                ?: return@mapNotNull null

            val ticks = fields[1].toLongOrNull()
                ?: return@mapNotNull null

            if (frequency <= 0L || ticks < 0L) {
                return@mapNotNull null
            }

            frequency to ticks
        }.toMap()
}
