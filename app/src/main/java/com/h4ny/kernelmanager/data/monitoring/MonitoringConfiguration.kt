package com.h4ny.kernelmanager.data.monitoring

enum class MonitoringMode(val storageKey: String) {
    FOREGROUND_ONLY("foreground_only"),
    BATTERY_BACKGROUND("battery_background"),
    FULL_BACKGROUND("full_background");

    companion object {
        fun fromStorageKey(key: String?): MonitoringMode =
            entries.firstOrNull {
                it.storageKey == key
            } ?: FOREGROUND_ONLY
    }
}

enum class MonitoringPrecision(val storageKey: String) {
    POWER_SAVING("power_saving"),
    BALANCED("balanced"),
    HIGH_PRECISION("high_precision");

    companion object {
        fun fromStorageKey(key: String?): MonitoringPrecision =
            entries.firstOrNull {
                it.storageKey == key
            } ?: BALANCED
    }
}

data class MonitoringConfiguration(
    val mode: MonitoringMode =
        MonitoringMode.FOREGROUND_ONLY,
    val precision: MonitoringPrecision =
        MonitoringPrecision.BALANCED,
    val startOnBoot: Boolean = false
)

internal object BackgroundMonitoringPolicy {

    fun intervals(
        configuration: MonitoringConfiguration
    ): Map<SamplingGroup, Long> {

        if (
            configuration.mode ==
                MonitoringMode.FOREGROUND_ONLY
        ) {
            return emptyMap()
        }

        val cpu: Long
        val memory: Long
        val thermal: Long
        val battery: Long
        val ramDetails: Long

        when (configuration.precision) {
            MonitoringPrecision.POWER_SAVING -> {
                cpu = 30000L
                memory = 60000L
                thermal = 60000L
                battery = 60000L
                ramDetails = 120000L
            }

            MonitoringPrecision.BALANCED -> {
                cpu = 10000L
                memory = 15000L
                thermal = 15000L
                battery = 15000L
                ramDetails = 60000L
            }

            MonitoringPrecision.HIGH_PRECISION -> {
                cpu = 2000L
                memory = 5000L
                thermal = 5000L
                battery = 5000L
                ramDetails = 15000L
            }
        }

        val batteryGroups = mapOf(
            SamplingGroup.BATTERY to battery,
            SamplingGroup.BATTERY_DETAILS to battery
        )

        return when (configuration.mode) {
            MonitoringMode.FOREGROUND_ONLY ->
                emptyMap()

            MonitoringMode.BATTERY_BACKGROUND ->
                batteryGroups

            MonitoringMode.FULL_BACKGROUND ->
                batteryGroups + mapOf(
                    SamplingGroup.CPU_USAGE to cpu,
                    SamplingGroup.MEMORY to memory,
                    SamplingGroup.CPU_THERMAL to thermal,
                    SamplingGroup.RAM_DETAILS to ramDetails
                )
        }
    }
}
