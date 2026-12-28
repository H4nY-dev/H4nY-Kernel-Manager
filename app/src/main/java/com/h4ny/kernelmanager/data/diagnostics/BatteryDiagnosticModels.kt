package com.h4ny.kernelmanager.data.diagnostics

data class BatteryCapacityInformation(
    val technology: String?,
    val batteryProfile: String?,
    val chargeCounterMah: Double?,
    val fullChargeMah: Double?,
    val stateOfHealthPercent: Int?,
    val cycleCount: Long?
)

data class BatteryElectricalInformation(
    val currentMilliamps: Double?,
    val maximumChargeCurrentMilliamps: Double?,
    val maximumVoltageMillivolts: Double?,
    val chargingEnabled: Boolean?,
    val batteryChargingEnabled: Boolean?,
    val chargeDone: Boolean?
)

data class UsbPowerInformation(
    val present: Boolean?,
    val online: Boolean?,
    val pcPortOnline: Boolean?,
    val sourceType: String?,
    val voltageMillivolts: Double?,
    val inputCurrentMilliamps: Double?,
    val currentLimitMilliamps: Double?
) {
    val estimatedInputPowerWatts: Double?
        get() {
            val voltage = voltageMillivolts ?: return null
            val current = inputCurrentMilliamps ?: return null

            if (voltage < 0 || current < 0) return null

            return voltage * current / 1000000.0
        }
}

data class BatterySleepInformation(
    val elapsedMilliseconds: Long,
    val awakeMilliseconds: Long
) {
    val deepSleepMilliseconds: Long
        get() = (elapsedMilliseconds - awakeMilliseconds)
            .coerceAtLeast(0L)

    val deepSleepPercent: Double?
        get() = if (elapsedMilliseconds > 0) {
            deepSleepMilliseconds * 100.0 /
                elapsedMilliseconds
        } else {
            null
        }
}

data class BatterySuspendInformation(
    val successful: Long?,
    val failed: Long?,
    val failureCounters: Map<String, Long>
)

data class BatteryThermalSensor(
    val zoneId: Int,
    val name: String,
    val temperatureCelsius: Double,
    val mode: String?
)

data class BatteryCoolingDevice(
    val deviceId: Int,
    val name: String,
    val currentState: Long?,
    val maximumState: Long?
)

data class BatteryDiagnosticInformation(
    val capacity: BatteryCapacityInformation,
    val electrical: BatteryElectricalInformation,
    val usb: UsbPowerInformation,
    val sleep: BatterySleepInformation,
    val suspend: BatterySuspendInformation?,
    val androidThermalStatus: Int?,
    val thermalSensors: List<BatteryThermalSensor>?,
    val coolingDevices: List<BatteryCoolingDevice>?,
    val sampledAtElapsedMs: Long
)
