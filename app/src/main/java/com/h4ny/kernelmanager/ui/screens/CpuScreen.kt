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
        title = stringResource(R.string.nav_cpu),
        subtitle = stringResource(R.string.cpu_subtitle),
        iconRes = R.drawable.ic_nav_cpu,
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = stringResource(R.string.cpu_overview),
            description = stringResource(R.string.cpu_description),
            status = stringResource(R.string.monitoring_disconnected),
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = stringResource(R.string.cpu_usage),
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = stringResource(R.string.cpu_frequency),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "MHz",
                                iconRes = R.drawable.ic_nav_cpu
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.cpu_temperature),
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
            title = stringResource(R.string.cpu_usage_history),
            subtitle = stringResource(R.string.cpu_utilization),
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.colorScheme.primary,
            emptyDescription = stringResource(R.string.cpu_history_empty)
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.cpu_clusters),
            labels = listOf(
                stringResource(R.string.cpu_processor),
                stringResource(R.string.cpu_architecture),
                stringResource(R.string.cpu_online_cores),
                stringResource(R.string.cpu_policies),
                stringResource(R.string.cpu_cluster_frequencies)
            ),
            note = stringResource(R.string.cpu_topology_missing)
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.cpu_frequency_governor),
            labels = listOf(
                stringResource(R.string.cpu_scaling_driver),
                stringResource(R.string.cpu_current_governor),
                stringResource(R.string.cpu_min_frequency),
                stringResource(R.string.cpu_max_frequency),
                stringResource(R.string.cpu_available_governors)
            ),
            note = stringResource(R.string.configuration_unavailable)
        )

        H4nYDiagnosticSection(
            title = stringResource(R.string.cpu_statistics),
            description = stringResource(R.string.cpu_statistics_description),
            status = stringResource(R.string.cpu_statistics_disconnected),
            emptyContent = {
                H4nYEmptyState(
                    type = H4nYEmptyStateType.NO_DATA,
                    variant = H4nYEmptyStateVariant.COMPACT,
                    title = stringResource(R.string.cpu_no_statistics),
                    description = stringResource(R.string.cpu_statistics_empty)
                )
            }
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.cpu_thermal_idle),
            labels = listOf(
                stringResource(R.string.cpu_temperature_row),
                stringResource(R.string.thermal_status),
                stringResource(R.string.cpu_idle_states),
                stringResource(R.string.cpu_idle_residency)
            ),
            note = stringResource(R.string.diagnostics_disconnected)
        )

        H4nYLineChart(
            title = stringResource(R.string.cpu_temperature_history),
            subtitle = stringResource(R.string.cpu_thermal_monitoring),
            points = emptyList(),
            unit = "\u00b0C",
            range = H4nYChartRange.Automatic,
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.h4nyColors.performanceProfile,
            emptyDescription = stringResource(R.string.cpu_temperature_empty)
        )
    }
}
