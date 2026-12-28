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
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import com.h4ny.kernelmanager.ui.components.H4nYCircularGauge
import com.h4ny.kernelmanager.ui.components.H4nYCircularGaugeVariant
import androidx.compose.ui.Alignment
import com.h4ny.kernelmanager.ui.components.H4nYEmptyState
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateType
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateVariant

@Composable
fun CpuScreen(
    modifier: Modifier = Modifier
) {
    H4nYDiagnosticLayout(
        title = "CPU",
        subtitle = "Processor monitoring & configuration",
        iconRes = R.drawable.ic_nav_cpu,
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = "CPU Overview",
            description = "Processor information and utilization",
            status = "Live monitoring not connected",
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = "CPU Usage",
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = "CPU Frequency",
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "MHz",
                                iconRes = R.drawable.ic_nav_cpu
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = "CPU Temperature",
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "°C",
                                iconRes = R.drawable.ic_metric_temperature
                            )
                    }
                )
            }
        )

        H4nYLineChart(
            title = "CPU Usage History",
            subtitle = "Processor utilization",
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.colorScheme.primary,
            emptyDescription = "CPU usage history will appear once monitoring is connected."
        )

        H4nYDiagnosticRows(
            title = "CPU Clusters",
            labels = listOf(
                "Processor",
                "Architecture",
                "Online cores",
                "CPU policies",
                "Cluster frequencies"
            ),
            note = "CPU topology not detected"
        )

        H4nYDiagnosticRows(
            title = "Frequency & Governor",
            labels = listOf(
                "Scaling driver",
                "Current governor",
                "Minimum frequency",
                "Maximum frequency",
                "Available governors"
            ),
            note = "Configuration controls unavailable"
        )

        H4nYDiagnosticSection(
            title = "CPU Statistics",
            description = "Time in state / Frequency transitions",
            status = "Statistics not connected",
            emptyContent = {
                H4nYEmptyState(
                    type = H4nYEmptyStateType.NO_DATA,
                    variant = H4nYEmptyStateVariant.COMPACT,
                    title = "No statistics available",
                    description = "CPU statistics are not connected yet."
                )
            }
        )

        H4nYDiagnosticRows(
            title = "Thermal & Idle",
            labels = listOf(
                "CPU temperature",
                "Thermal status",
                "Idle states",
                "Idle residency"
            ),
            note = "Read-only diagnostics not connected"
        )

        H4nYLineChart(
            title = "Temperature History",
            subtitle = "CPU thermal monitoring",
            points = emptyList(),
            unit = "\u00b0C",
            range = H4nYChartRange.Automatic,
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.h4nyColors.performanceProfile,
            emptyDescription = "Temperature history will appear once monitoring is connected."
        )
    }
}
