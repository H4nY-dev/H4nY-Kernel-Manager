package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticSection
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.ui.components.H4nYMetricCard
import com.h4ny.kernelmanager.ui.components.H4nYMetricValue
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions


import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.h4ny.kernelmanager.ui.components.H4nYScreenLayout
import com.h4ny.kernelmanager.ui.components.H4nYLineChart
import com.h4ny.kernelmanager.ui.components.H4nYChartRange
import com.h4ny.kernelmanager.ui.components.H4nYLineChartVariant
import com.h4ny.kernelmanager.ui.components.H4nYLinearGauge
import com.h4ny.kernelmanager.ui.components.H4nYLinearGaugeVariant
import com.h4ny.kernelmanager.ui.theme.h4nyColors

@Composable
fun BatteryScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "Battery",
        subtitle = "Battery monitoring & power management",
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = "Battery Overview",
            description = "Level / Temperature / Voltage / Current / Health",
            status = "Battery monitoring not connected",
            emptyContent = {
                H4nYLinearGauge(
                    value = null,
                    label = "Battery Level",
                    unit = "%",
                    variant = H4nYLinearGaugeVariant.LARGE,
                    indicatorColor = MaterialTheme.h4nyColors.success,
                    animate = false
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    H4nYMetricCard(
                        label = "Temperature",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "°C",
                        iconRes = R.drawable.ic_metric_temperature
                    )
                    H4nYMetricCard(
                        label = "Voltage",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "mV",
                        iconRes = R.drawable.ic_metric_voltage
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    H4nYMetricCard(
                        label = "Current",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "mA",
                        iconRes = R.drawable.ic_metric_current
                    )
                    H4nYMetricCard(
                        label = "Health",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.ic_metric_health
                    )
                }
            }
        )

        H4nYDiagnosticSection(
            title = "Charging Information",
            description = "Power source / Charging status / Charge counter",
            status = "Charging diagnostics not connected"
        )

        H4nYLineChart(
            title = "Battery Level History",
            subtitle = "Battery monitoring",
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.h4nyColors.success,
            emptyTitle = "No power history available",
            emptyDescription = "Battery history will appear here once monitoring is connected."
        )

        H4nYDiagnosticSection(
            title = "Sleep & Suspend",
            description = "Uptime / Deep sleep / Suspend statistics",
            status = "Sleep diagnostics not connected"
        )

        H4nYDiagnosticSection(
            title = "Thermal Management",
            description = "Thermal zones / Cooling devices / Thermal status",
            status = "Read-only diagnostics not connected"
        )
    }
}
