package com.h4ny.kernelmanager.data.monitoring

enum class MonitoringTarget {
    DASHBOARD,
    CPU,
    RAM,
    BATTERY,
    SETTINGS
}

enum class SamplingGroup(
    val intervalMillis: Long
) {
    CPU_USAGE(1000L),
    CPU_FREQUENCY(1000L),
    CPU_ONLINE(2000L),
    MEMORY(2000L),
    CPU_THERMAL(3000L),
    RAM_DETAILS(5000L),
    BATTERY(5000L),
    BATTERY_DETAILS(10000L),
    CPU_STATISTICS(10000L)
}

enum class MonitoringStatus {
    STOPPED,
    RUNNING,
    PAUSED_BY_USER,
    PAUSED_IN_BACKGROUND,
    PAUSED_IN_SETTINGS
}

internal object MonitoringPolicy {

    fun groups(
        target: MonitoringTarget
    ): Set<SamplingGroup> = when (target) {

        MonitoringTarget.DASHBOARD -> setOf(
            SamplingGroup.CPU_USAGE,
            SamplingGroup.MEMORY,
            SamplingGroup.BATTERY
        )

        MonitoringTarget.CPU -> setOf(
            SamplingGroup.CPU_USAGE,
            SamplingGroup.CPU_FREQUENCY,
            SamplingGroup.CPU_ONLINE,
            SamplingGroup.CPU_THERMAL,
            SamplingGroup.CPU_STATISTICS
        )

        MonitoringTarget.RAM -> setOf(
            SamplingGroup.MEMORY,
            SamplingGroup.RAM_DETAILS
        )

        MonitoringTarget.BATTERY -> setOf(
            SamplingGroup.BATTERY,
            SamplingGroup.BATTERY_DETAILS
        )

        MonitoringTarget.SETTINGS -> emptySet()
    }
}
