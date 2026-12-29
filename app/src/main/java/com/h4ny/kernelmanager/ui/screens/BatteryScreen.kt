package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.components.H4nYMonitoringControls
import com.h4ny.kernelmanager.data.monitoring.MonitoringMetric
import androidx.compose.runtime.remember
import android.os.BatteryManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.diagnostics.*
import com.h4ny.kernelmanager.ui.components.*
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.diagnostics.collectSelection
import com.h4ny.kernelmanager.ui.diagnostics.collectScreenStatus
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import java.text.NumberFormat

@Composable
fun BatteryScreen(
    diagnosticViewModel: DiagnosticViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val state by diagnosticViewModel.collectScreenStatus()
    val selected by diagnosticViewModel.collectSelection(scrollState) {
        (it.snapshot?.battery as? DiagnosticResult.Available)?.value to
            it.snapshot?.batteryDetails
    }
    val (battery, details) = selected

    val capacity = details?.capacity
    val electrical = details?.electrical
    val usb = details?.usb
    val sleep = details?.sleep
    val suspendInfo = details?.suspend

    val busy = state.isRefreshing || state.isVerifyingRoot
    val green = MaterialTheme.h4nyColors.success

    val status = stringResource(
        when {
            busy -> R.string.battery_live_refreshing
            state.hasError -> R.string.battery_live_error
            !state.hasSnapshot -> R.string.common_na
            else -> R.string.battery_live_snapshot
        }
    )

    val chargingStatus = batteryStatus(battery?.status)
    val health = batteryHealth(battery?.health)

    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_battery),
        subtitle = stringResource(R.string.battery_subtitle),
        iconRes = R.drawable.ic_nav_battery,
        accentColor = green,
        modifier = modifier,
        scrollState = scrollState
    ) {
        androidx.compose.runtime.key("overview") {
            H4nYDiagnosticSection(
                title = stringResource(R.string.battery_overview),
                description = stringResource(R.string.battery_description),
                status = status,
                emptyContent = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        H4nYCircularGauge(
                            value = battery?.levelPercent?.toFloat(),
                            label = stringResource(R.string.battery_level),
                            unit = "%",
                            supportingText = chargingStatus,
                            variant = H4nYCircularGaugeVariant.LARGE,
                            indicatorColor = green
                        )
                    }

                    H4nYResponsiveMetricPair(
                        first = {
                            BatteryMetric(
                                R.string.common_temperature,
                                battery?.temperatureCelsius,
                                "°C",
                                R.drawable.ic_metric_temperature
                            )
                        },
                        second = {
                            BatteryMetric(
                                R.string.battery_voltage,
                                battery?.voltageMillivolts?.div(1000.0),
                                "V",
                                R.drawable.ic_metric_voltage
                            )
                        }
                    )

                    H4nYResponsiveMetricPair(
                        first = {
                            BatteryMetric(
                                R.string.battery_current,
                                electrical?.currentMilliamps,
                                "mA",
                                R.drawable.ic_metric_current
                            )
                        },
                        second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.battery_health),
                                value = health?.let {
                                    H4nYMetricValue.Textual(it)
                                } ?: H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                iconRes = R.drawable.ic_metric_health,
                                accentColor = green
                            )
                        }
                    )

                    Text(
                        stringResource(R.string.battery_live_current_note),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            )
        }

        androidx.compose.runtime.key("status") {
            Text(
                status,
                style = MaterialTheme.typography.labelMedium
            )
        }

        androidx.compose.runtime.key("refresh") {
            OutlinedButton(
                onClick = diagnosticViewModel::refresh,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (busy) R.string.battery_live_refreshing
                        else R.string.battery_live_refresh
                    )
                )
            }
        }

        androidx.compose.runtime.key("note") {
            Text(
                stringResource(R.string.battery_live_snapshot_note),
                style = MaterialTheme.typography.bodySmall
            )
        }

        androidx.compose.runtime.key("capacity") {
            BatterySection(
                stringResource(R.string.battery_live_capacity_health)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = capacity?.stateOfHealthPercent?.toFloat(),
                        label = stringResource(R.string.battery_live_soh),
                        unit = "%",
                        indicatorColor = green
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                        BatteryMetric(
                            R.string.battery_live_cycles,
                            capacity?.cycleCount?.toDouble(),
                            null
                        )
                    },
                    second = {
                        BatteryMetric(
                            R.string.battery_live_full_capacity,
                            capacity?.fullChargeMah,
                            "mAh"
                        )
                    }
                )

                BatteryRow(
                    R.string.battery_charge_counter,
                    batteryNumber(capacity?.chargeCounterMah, "mAh")
                )

                BatteryRow(
                    R.string.battery_live_profile,
                    capacity?.batteryProfile
                )

                BatteryRow(
                    R.string.battery_technology,
                    capacity?.technology
                )

                Text(
                    stringResource(R.string.battery_live_health_note),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        androidx.compose.runtime.key("charging") {
            BatterySection(stringResource(R.string.battery_charging)) {
                BatteryRow(
                    R.string.battery_power_source,
                    batteryPowerSource(battery?.plugged)
                )
                BatteryRow(
                    R.string.battery_charging_status,
                    chargingStatus
                )
                BatteryRow(
                    R.string.battery_live_usb_type,
                    usb?.sourceType
                )
                BatteryRow(
                    R.string.battery_live_input_voltage,
                    batteryNumber(
                        usb?.voltageMillivolts?.div(1000.0), "V"
                    )
                )
                BatteryRow(
                    R.string.battery_live_input_current,
                    batteryNumber(usb?.inputCurrentMilliamps, "mA")
                )
                BatteryRow(
                    R.string.battery_live_input_power,
                    batteryNumber(usb?.estimatedInputPowerWatts, "W")
                )

                Text(
                    stringResource(R.string.battery_live_power_note),
                    style = MaterialTheme.typography.bodySmall
                )

                BatteryExpandable {
                    BatteryRow(
                        R.string.battery_live_usb_present,
                        batteryFlag(usb?.present)
                    )
                    BatteryRow(
                        R.string.battery_live_usb_online,
                        batteryFlag(usb?.online)
                    )
                    BatteryRow(
                        R.string.battery_live_pc_online,
                        batteryFlag(usb?.pcPortOnline)
                    )
                    BatteryRow(
                        R.string.battery_live_current_limit,
                        batteryNumber(usb?.currentLimitMilliamps, "mA")
                    )
                    BatteryRow(
                        R.string.battery_live_max_charge_current,
                        batteryNumber(
                            electrical?.maximumChargeCurrentMilliamps,
                            "mA"
                        )
                    )
                    BatteryRow(
                        R.string.battery_live_max_voltage,
                        batteryNumber(
                            electrical?.maximumVoltageMillivolts?.div(1000.0),
                            "V"
                        )
                    )
                    BatteryRow(
                        R.string.battery_live_charging_enabled,
                        batteryFlag(electrical?.chargingEnabled)
                    )
                    BatteryRow(
                        R.string.battery_live_battery_charging_enabled,
                        batteryFlag(electrical?.batteryChargingEnabled)
                    )
                    BatteryRow(
                        R.string.battery_live_charge_done,
                        batteryFlag(electrical?.chargeDone)
                    )
                }
            }
        }

        androidx.compose.runtime.key("sleep") {
            BatterySection(stringResource(R.string.battery_sleep)) {
                H4nYLinearGauge(
                    value = sleep?.deepSleepPercent?.toFloat(),
                    label = stringResource(R.string.battery_live_deep_sleep_share),
                    unit = "%",
                    indicatorColor = green
                )

                BatteryRow(
                    R.string.battery_uptime,
                    batteryDuration(sleep?.elapsedMilliseconds)
                )
                BatteryRow(
                    R.string.battery_awake_time,
                    batteryDuration(sleep?.awakeMilliseconds)
                )
                BatteryRow(
                    R.string.battery_deep_sleep,
                    batteryDuration(sleep?.deepSleepMilliseconds)
                )

                HorizontalDivider()

                BatteryRow(
                    R.string.battery_live_suspend_success,
                    batteryInteger(suspendInfo?.successful)
                )
                BatteryRow(
                    R.string.battery_live_suspend_fail,
                    batteryInteger(suspendInfo?.failed)
                )

                BatteryExpandable {
                    Text(
                        stringResource(R.string.battery_live_suspend_details),
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (suspendInfo?.failureCounters.isNullOrEmpty()) {
                        Text(stringResource(R.string.common_na))
                    } else {
                        suspendInfo?.failureCounters?.forEach { (key, value) ->
                            BatteryTextRow(key, batteryInteger(value))
                        }
                    }
                }

                Text(
                    stringResource(R.string.battery_live_sleep_note),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        androidx.compose.runtime.key("thermal") {
            BatterySection(
                stringResource(R.string.battery_thermal_management)
            ) {
                BatteryRow(
                    R.string.thermal_status,
                    batteryThermalStatus(details?.androidThermalStatus)
                )
                BatteryRow(
                    R.string.battery_live_selected_sensors,
                    batteryInteger(details?.thermalSensors?.size?.toLong())
                )
                BatteryRow(
                    R.string.battery_cooling_devices,
                    batteryInteger(details?.coolingDevices?.size?.toLong())
                )

                BatteryExpandable {
                    Text(
                        stringResource(R.string.battery_live_selected_sensors),
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (details?.thermalSensors.isNullOrEmpty()) {
                        Text(stringResource(R.string.common_na))
                    } else {
                        details?.thermalSensors?.forEach { sensor ->
                            BatteryTextRow(
                                sensor.name,
                                batteryNumber(sensor.temperatureCelsius, "°C")
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        stringResource(R.string.battery_live_cooling_details),
                        style = MaterialTheme.typography.titleSmall
                    )

                    if (details?.coolingDevices.isNullOrEmpty()) {
                        Text(stringResource(R.string.common_na))
                    } else {
                        details?.coolingDevices?.forEach { device ->
                            val current = device.currentState
                            val maximum = device.maximumState

                            BatteryTextRow(
                                device.name,
                                if (current != null && maximum != null) {
                                    "$current / $maximum"
                                } else {
                                    batteryInteger(current)
                                }
                            )
                        }
                    }
                }
            }
        }

        androidx.compose.runtime.key("monitoring") {
            H4nYMonitoringControls(
                viewModel = diagnosticViewModel,
                onPauseChanged =
                    diagnosticViewModel::setMonitoringPaused
            )
        }

        androidx.compose.runtime.key("battery-chart") {
            H4nYLineChart(
                title = stringResource(R.string.battery_history),
                subtitle = stringResource(R.string.battery_monitoring),
                points = monitoringChartPoints(
                    diagnosticViewModel, MonitoringMetric.BATTERY_LEVEL, scrollState
                ),
                unit = "%",
                range = H4nYChartRange.Fixed(0f, 100f),
                variant = H4nYLineChartVariant.MEDIUM,
                lineColor = green,
                emptyTitle = stringResource(R.string.battery_no_history),
                emptyDescription = stringResource(R.string.battery_live_history_note)
            )
        }
    }
}

@Composable
private fun BatteryMetric(
    label: Int,
    value: Double?,
    unit: String?,
    icon: Int? = null
) {
    H4nYMetricCard(
        label = stringResource(label),
        value = value?.takeIf { it.isFinite() }?.let {
            H4nYMetricValue.Numeric(it)
        } ?: H4nYMetricValue.Unavailable,
        unit = unit,
        iconRes = icon,
        accentColor = MaterialTheme.h4nyColors.success,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun BatterySection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content
            )
        }
    }
}

@Composable
private fun BatteryExpandable(
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    OutlinedButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            stringResource(
                if (expanded) R.string.battery_live_hide_details
                else R.string.battery_live_show_details
            )
        )
    }

    if (expanded) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun BatteryRow(label: Int, value: String?) {
    BatteryTextRow(stringResource(label), value)
}

@Composable
private fun BatteryTextRow(label: String, value: String?) {
    val displayed = value ?: stringResource(R.string.common_na)

    if (LocalConfiguration.current.fontScale > 1.5f) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(displayed)
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                displayed,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun batteryStatus(value: Int?): String? =
    value?.let {
        stringResource(
            when (it) {
                BatteryManager.BATTERY_STATUS_CHARGING ->
                    R.string.battery_live_charging
                BatteryManager.BATTERY_STATUS_DISCHARGING ->
                    R.string.battery_live_discharging
                BatteryManager.BATTERY_STATUS_NOT_CHARGING ->
                    R.string.battery_live_not_charging
                BatteryManager.BATTERY_STATUS_FULL ->
                    R.string.battery_live_full
                else -> R.string.battery_live_unknown
            }
        )
    }

@Composable
private fun batteryHealth(value: Int?): String? =
    value?.let {
        stringResource(
            when (it) {
                BatteryManager.BATTERY_HEALTH_GOOD ->
                    R.string.battery_live_good
                BatteryManager.BATTERY_HEALTH_OVERHEAT ->
                    R.string.battery_live_overheat
                BatteryManager.BATTERY_HEALTH_DEAD ->
                    R.string.battery_live_dead
                BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ->
                    R.string.battery_live_overvoltage
                BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE ->
                    R.string.battery_live_failure
                BatteryManager.BATTERY_HEALTH_COLD ->
                    R.string.battery_live_cold
                else -> R.string.battery_live_unknown
            }
        )
    }

@Composable
private fun batteryPowerSource(value: Int?): String? =
    value?.let {
        stringResource(
            when (it) {
                0 -> R.string.battery_live_unplugged
                BatteryManager.BATTERY_PLUGGED_AC ->
                    R.string.battery_live_ac
                BatteryManager.BATTERY_PLUGGED_USB ->
                    R.string.battery_live_usb
                BatteryManager.BATTERY_PLUGGED_WIRELESS ->
                    R.string.battery_live_wireless
                BatteryManager.BATTERY_PLUGGED_DOCK ->
                    R.string.battery_live_dock
                else -> R.string.battery_live_unknown
            }
        )
    }

@Composable
private fun batteryThermalStatus(value: Int?): String? =
    value?.let {
        stringResource(
            when (it) {
                0 -> R.string.battery_live_thermal_none
                1 -> R.string.battery_live_thermal_light
                2 -> R.string.battery_live_thermal_moderate
                3 -> R.string.battery_live_thermal_severe
                4 -> R.string.battery_live_thermal_critical
                5 -> R.string.battery_live_thermal_emergency
                6 -> R.string.battery_live_thermal_shutdown
                else -> R.string.battery_live_unknown
            }
        )
    }

@Composable
private fun batteryFlag(value: Boolean?): String? =
    value?.let {
        stringResource(
            if (it) R.string.battery_live_yes
            else R.string.battery_live_no
        )
    }

@Composable
private fun batteryNumber(
    value: Double?,
    unit: String
): String? {
    if (value == null || !value.isFinite()) return null

    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 3
        }
    }

    return "${format.format(value)} $unit"
}

@Composable
private fun batteryInteger(value: Long?): String? {
    if (value == null) return null

    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getIntegerInstance(locale)
    }

    return format.format(value)
}

private fun batteryDuration(milliseconds: Long?): String? {
    if (milliseconds == null || milliseconds < 0L) return null

    val seconds = milliseconds / 1000L
    val hours = seconds / 3600L
    val minutes = (seconds % 3600L) / 60L
    val remaining = seconds % 60L

    return "${hours}h ${minutes}m ${remaining}s"
}
