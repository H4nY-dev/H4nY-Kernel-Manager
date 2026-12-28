package com.h4ny.kernelmanager.ui.screens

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
        title = "Battery",
        subtitle = "Battery monitoring & power management",
        iconRes = R.drawable.ic_nav_battery,
        accentColor = MaterialTheme.h4nyColors.success,
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = "Battery Overview",
            description = "Level / Temperature / Voltage / Current / Health",
            status = "Battery monitoring not connected",
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = "Battery Level",
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.h4nyColors.success
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = "Temperature",
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "°C",
                                iconRes = R.drawable.ic_metric_temperature
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = "Voltage",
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
                                label = "Current",
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "mA",
                                iconRes = R.drawable.ic_metric_current
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = "Health",
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                iconRes = R.drawable.ic_metric_health
                            )
                    }
                )
            }
        )

        H4nYDiagnosticRows(
            title = "Charging Information",
            labels = listOf(
                "Power source",
                "Charging status",
                "Charge counter",
                "Battery technology"
            ),
            note = "Charging diagnostics not connected"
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

        H4nYDiagnosticRows(
            title = "Sleep & Suspend",
            labels = listOf(
                "Uptime",
                "Awake time",
                "Deep sleep",
                "Suspend statistics"
            ),
            note = "Sleep diagnostics not connected"
        )

        H4nYDiagnosticRows(
            title = "Thermal Management",
            labels = listOf(
                "Thermal status",
                "Thermal zones",
                "Cooling devices"
            ),
            note = "Read-only diagnostics not connected"
        )
    }
}
