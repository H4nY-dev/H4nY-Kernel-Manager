package com.h4ny.kernelmanager.data.diagnostics

import android.content.Context
import android.os.BatteryManager
import android.os.PowerManager
import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class BatteryDiagnosticSource(
    context: Context,
    private val rootSource: RootDiagnosticSource
) {
    private val appContext = context.applicationContext

    suspend fun snapshot(
        allowRoot: Boolean
    ): BatteryDiagnosticInformation = withContext(Dispatchers.IO) {

        val batteryManager = appContext.getSystemService(
            BatteryManager::class.java
        )

        val powerManager = appContext.getSystemService(
            PowerManager::class.java
        )

        fun batteryProperty(property: Int): Long? =
            runCatching {
                batteryManager?.getLongProperty(property)
                    ?.takeUnless { it == Long.MIN_VALUE }
            }.getOrNull()

        val current = batteryProperty(
            BatteryManager.BATTERY_PROPERTY_CURRENT_NOW
        )?.div(1000.0)

        val chargeCounter = batteryProperty(
            BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER
        )?.takeIf { it >= 0L }?.div(1000.0)

        val awake = SystemClock.uptimeMillis()
        val elapsed = SystemClock.elapsedRealtime()

        val thermalStatus =
            if (android.os.Build.VERSION.SDK_INT >=
                android.os.Build.VERSION_CODES.Q
            ) {
                runCatching {
                    powerManager?.currentThermalStatus
                }.getOrNull()?.takeIf { it in 0..6 }
            } else {
                null
            }

        val sections = if (allowRoot) {
            val result = rootSource.readBatteryDetails()

            (result as? DiagnosticResult.Available)
                ?.value
                ?.let(BatteryDiagnosticParser::parseSections)
                .orEmpty()
        } else {
            emptyMap()
        }

        fun raw(key: String): String? =
            sections[key]?.trim()?.takeIf {
                it.isNotEmpty() &&
                    it != "N/A" &&
                    it != "Unknown"
            }

        fun nonNegative(key: String): Long? =
            raw(key)?.toLongOrNull()?.takeIf { it >= 0L }

        fun microToMilli(key: String): Double? =
            nonNegative(key)?.div(1000.0)

        fun flag(key: String): Boolean? =
            when (raw(key)) {
                "0" -> false
                "1" -> true
                else -> null
            }

        val capacity = BatteryCapacityInformation(
            technology = raw("BAT:technology"),
            batteryProfile = raw("BMS:battery_type"),
            chargeCounterMah = chargeCounter
                ?: microToMilli("BAT:charge_counter"),
            fullChargeMah = microToMilli("BAT:charge_full")
                ?.takeIf { it > 0.0 },
            stateOfHealthPercent =
                nonNegative("BMS:soh")
                    ?.takeIf { it <= 100L }
                    ?.toInt(),
            cycleCount = nonNegative("BMS:cycle_count")
        )

        val electrical = BatteryElectricalInformation(
            currentMilliamps = current,
            maximumChargeCurrentMilliamps =
                microToMilli("BAT:constant_charge_current_max"),
            maximumVoltageMillivolts =
                microToMilli("BAT:voltage_max"),
            chargingEnabled = flag("BAT:charging_enabled"),
            batteryChargingEnabled =
                flag("BAT:battery_charging_enabled"),
            chargeDone = flag("BAT:charge_done")
        )

        val usb = UsbPowerInformation(
            present = flag("USB:present"),
            online = flag("USB:online"),
            pcPortOnline = flag("PC:online"),
            sourceType = raw("USB:real_type"),
            voltageMillivolts = microToMilli("USB:voltage_now"),
            inputCurrentMilliamps =
                microToMilli("USB:input_current_now"),
            currentLimitMilliamps =
                microToMilli("USB:current_max")
        )

        BatteryDiagnosticInformation(
            capacity = capacity,
            electrical = electrical,
            usb = usb,
            sleep = BatterySleepInformation(
                elapsedMilliseconds = elapsed,
                awakeMilliseconds = awake
            ),
            suspend = raw("SUSPEND")
                ?.let(BatteryDiagnosticParser::parseSuspend),
            androidThermalStatus = thermalStatus,
            thermalSensors =
                BatteryDiagnosticParser.parseThermal(sections),
            coolingDevices =
                BatteryDiagnosticParser.parseCooling(sections),
            sampledAtElapsedMs = SystemClock.elapsedRealtime()
        )
    }
}

internal object BatteryDiagnosticParser {

    private val thermalKey =
        Regex("""THERMAL:([0-9]+):name""")

    private val coolingKey =
        Regex("""COOLING:([0-9]+):type""")

    private val allowedThermalNames = setOf(
        "battery",
        "bms",
        "gpu0-usr",
        "cpuss0-usr",
        "pm8953_tz",
        "pmi632_tz",
        "backlight-therm-adc"
    )

    fun parseSections(
        text: String
    ): Map<String, String> {
        val sections = linkedMapOf<String, String>()
        var key: String? = null
        val content = StringBuilder()
        var complete = false

        for (line in text.lineSequence()) {
            when {
                line == "@@COMPLETE" -> {
                    if (key != null) return emptyMap()
                    complete = true
                    break
                }

                line == "@@END" -> {
                    val current = key ?: return emptyMap()

                    if (current in sections) return emptyMap()

                    sections[current] = content.toString().trim()
                    key = null
                    content.clear()
                }

                line.startsWith("@@") -> {
                    if (key != null) return emptyMap()
                    key = line.removePrefix("@@")
                    content.clear()
                }

                key != null -> content.appendLine(line)
            }
        }

        return if (complete) sections else emptyMap()
    }

    fun parseSuspend(
        text: String
    ): BatterySuspendInformation? {
        val counters = linkedMapOf<String, Long>()

        for (line in text.lineSequence()) {
            val key = line.substringBefore(':').trim()

            if (
                key != "success" &&
                key != "fail" &&
                !key.matches(Regex("failed_[a-z_]+"))
            ) {
                continue
            }

            val value = line.substringAfter(':', "")
                .trim()
                .toLongOrNull()
                ?.takeIf { it >= 0L }
                ?: continue

            counters[key] = value
        }

        if (counters.isEmpty()) return null

        return BatterySuspendInformation(
            successful = counters["success"],
            failed = counters["fail"],
            failureCounters = counters.filterKeys {
                it.startsWith("failed_")
            }
        )
    }

    fun parseThermal(
        sections: Map<String, String>
    ): List<BatteryThermalSensor>? =
        sections.mapNotNull { (key, name) ->
            val id = thermalKey.matchEntire(key)
                ?.groupValues?.get(1)
                ?.toIntOrNull()
                ?: return@mapNotNull null

            if (name !in allowedThermalNames) {
                return@mapNotNull null
            }

            val temperature = sections["THERMAL:$id:temp"]
                ?.toLongOrNull()
                ?.div(1000.0)
                ?.takeIf { it in -40.0..150.0 }
                ?: return@mapNotNull null

            BatteryThermalSensor(
                zoneId = id,
                name = name,
                temperatureCelsius = temperature,
                mode = sections["THERMAL:$id:mode"]
                    ?.takeIf { it == "enabled" || it == "disabled" }
            )
        }.sortedBy { it.zoneId }
            .takeIf { it.isNotEmpty() }

    fun parseCooling(
        sections: Map<String, String>
    ): List<BatteryCoolingDevice>? =
        sections.mapNotNull { (key, name) ->
            val id = coolingKey.matchEntire(key)
                ?.groupValues?.get(1)
                ?.toIntOrNull()
                ?: return@mapNotNull null

            if (name.isBlank()) return@mapNotNull null

            val maximum = sections["COOLING:$id:max_state"]
                ?.toLongOrNull()
                ?.takeIf { it >= 0L }

            val current = sections["COOLING:$id:cur_state"]
                ?.toLongOrNull()
                ?.takeIf {
                    it >= 0L &&
                        (maximum == null || it <= maximum)
                }

            BatteryCoolingDevice(
                deviceId = id,
                name = name,
                currentState = current,
                maximumState = maximum
            )
        }.sortedBy { it.deviceId }
            .takeIf { it.isNotEmpty() }
}
