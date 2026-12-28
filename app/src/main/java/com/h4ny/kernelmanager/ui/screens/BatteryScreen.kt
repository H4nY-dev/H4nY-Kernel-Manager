package com.h4ny.kernelmanager.ui.screens

import androidx.compose.ui.res.stringResource

import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticSection
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.ui.components.H4nYMetricCard
import com.h4ny.kernelmanager.ui.components.H4nYResponsiveMetricPair
import com.h4ny.kernelmanager.ui.components.H4nYMetricValue


import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticLayout
import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticRows
import com.h4ny.kernelmanager.ui.components.H4nYLineChart
import com.h4ny.kernelmanager.ui.components.H4nYChartRange
import com.h4ny.kernelmanager.ui.components.H4nYLineChartVariant
import com.h4ny.kernelmanager.ui.components.H4nYCircularGauge
import com.h4ny.kernelmanager.ui.components.H4nYCircularGaugeVariant
import androidx.compose.ui.Alignment
import com.h4ny.kernelmanager.ui.theme.h4nyColors

@Composable
fun BatteryScreen(
    modifier: Modifier = Modifier
) {
    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_battery),
        subtitle = stringResource(R.string.battery_subtitle),
        iconRes = R.drawable.ic_nav_battery,
        accentColor = MaterialTheme.h4nyColors.success,
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = stringResource(R.string.battery_overview),
            description = stringResource(R.string.battery_description),
            status = stringResource(R.string.battery_disconnected),
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = stringResource(R.string.battery_level),
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.h4nyColors.success
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = stringResource(R.string.common_temperature),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "°C",
                                iconRes = R.drawable.ic_metric_temperature
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.battery_voltage),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "mV",
                                iconRes = R.drawable.ic_metric_voltage
                            )
                    }
                )
                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = stringResource(R.string.battery_current),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "mA",
                                iconRes = R.drawable.ic_metric_current
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.battery_health),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                iconRes = R.drawable.ic_metric_health
                            )
                    }
                )
            }
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.battery_charging),
            labels = listOf(
                stringResource(R.string.battery_power_source),
                stringResource(R.string.battery_charging_status),
                stringResource(R.string.battery_charge_counter),
                stringResource(R.string.battery_technology)
            ),
            note = stringResource(R.string.battery_charging_disconnected)
        )

        H4nYLineChart(
            title = stringResource(R.string.battery_history),
            subtitle = stringResource(R.string.battery_monitoring),
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.h4nyColors.success,
            emptyTitle = stringResource(R.string.battery_no_history),
            emptyDescription = stringResource(R.string.battery_history_empty)
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.battery_sleep),
            labels = listOf(
                stringResource(R.string.battery_uptime),
                stringResource(R.string.battery_awake_time),
                stringResource(R.string.battery_deep_sleep),
                stringResource(R.string.battery_suspend_statistics)
            ),
            note = stringResource(R.string.battery_sleep_disconnected)
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.battery_thermal_management),
            labels = listOf(
                stringResource(R.string.thermal_status),
                stringResource(R.string.battery_thermal_zones),
                stringResource(R.string.battery_cooling_devices)
            ),
            note = stringResource(R.string.diagnostics_disconnected)
        )
    }
}
