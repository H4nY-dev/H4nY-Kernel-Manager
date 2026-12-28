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
import androidx.compose.ui.Alignment
import com.h4ny.kernelmanager.ui.components.H4nYScreenLayout
import com.h4ny.kernelmanager.ui.components.H4nYLineChart
import com.h4ny.kernelmanager.ui.components.H4nYChartRange
import com.h4ny.kernelmanager.ui.components.H4nYLineChartVariant
import com.h4ny.kernelmanager.ui.components.H4nYCircularGauge
import com.h4ny.kernelmanager.ui.components.H4nYCircularGaugeVariant
import com.h4ny.kernelmanager.ui.components.H4nYLinearGauge
import com.h4ny.kernelmanager.ui.components.H4nYLinearGaugeVariant
import com.h4ny.kernelmanager.ui.components.H4nYEmptyState
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateType
import com.h4ny.kernelmanager.ui.components.H4nYEmptyStateVariant

@Composable
fun RamScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "RAM",
        subtitle = "Memory monitoring & management",
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = "Memory Overview",
            description = "Total / Used / Available / Cached memory",
            status = "Live monitoring not connected",
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = "RAM Usage",
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    H4nYMetricCard(
                        label = "Total RAM",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "GB",
                        iconRes = R.drawable.ic_nav_ram
                    )
                    H4nYMetricCard(
                        label = "Used RAM",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "GB",
                        iconRes = R.drawable.ic_nav_ram
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    H4nYMetricCard(
                        label = "Available RAM",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "GB",
                        iconRes = R.drawable.ic_nav_ram
                    )
                    H4nYMetricCard(
                        label = "Cached RAM",
                        value = H4nYMetricValue.Unavailable,
                        modifier = Modifier.weight(1f),
                        unit = "GB",
                        iconRes = R.drawable.ic_nav_ram
                    )
                }
            }
        )

        H4nYLineChart(
            title = "Memory Usage History",
            subtitle = "RAM utilization",
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.colorScheme.primary,
            emptyDescription = "Memory history will appear once monitoring is connected."
        )

        H4nYDiagnosticSection(
            title = "ZRAM",
            description = "Compression / Disk size / Memory consumption",
            status = "ZRAM diagnostics not connected",
            emptyContent = {
                H4nYEmptyState(
                    type = H4nYEmptyStateType.NO_DATA,
                    variant = H4nYEmptyStateVariant.COMPACT,
                    title = "No ZRAM data available",
                    description = "ZRAM diagnostics are not connected yet."
                )
            }
        )

        H4nYDiagnosticSection(
            title = "Swap",
            description = "Total / Used / Free swap",
            status = "Swap diagnostics not connected",
            emptyContent = {
                H4nYLinearGauge(
                    value = null,
                    label = "Swap Usage",
                    unit = "%",
                    variant = H4nYLinearGaugeVariant.STANDARD,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    animate = false
                )
            }
        )

        H4nYDiagnosticSection(
            title = "Memory Parameters",
            description = "Swappiness / VFS cache pressure / Dirty ratios",
            status = "Configuration controls unavailable"
        )
    }
}
