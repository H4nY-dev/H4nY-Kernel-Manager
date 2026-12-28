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
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import com.h4ny.kernelmanager.ui.components.H4nYLinearGauge
import com.h4ny.kernelmanager.ui.components.H4nYLinearGaugeVariant
import com.h4ny.kernelmanager.ui.components.H4nYEmptyState
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateType
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateVariant

@Composable
fun CpuScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "CPU",
        subtitle = "Processor monitoring & configuration",
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = "CPU Overview",
            description = "Processor information and utilization",
            status = "Live monitoring not connected",
            emptyContent = {
                H4nYLinearGauge(
                    value = null,
                    label = "CPU Usage",
                    unit = "%",
                    variant = H4nYLinearGaugeVariant.STANDARD,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    animate = false
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    H4nYMetricCard(
                        label = "CPU Frequency",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "MHz",
                        iconRes = R.drawable.ic_nav_cpu
                    )
                    H4nYMetricCard(
                        label = "CPU Temperature",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "°C",
                        iconRes = R.drawable.ic_metric_temperature
                    )
                }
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

        H4nYDiagnosticSection(
            title = "CPU Clusters",
            description = "CPU policies and individual core frequencies",
            status = "CPU topology not detected"
        )

        H4nYDiagnosticSection(
            title = "Frequency & Governor",
            description = "Minimum / Maximum / Governor",
            status = "Configuration controls unavailable"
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

        H4nYDiagnosticSection(
            title = "Thermal & Idle",
            description = "CPU temperature and idle states",
            status = "Diagnostics not connected"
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
