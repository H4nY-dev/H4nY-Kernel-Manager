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
import androidx.compose.ui.Alignment
import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticLayout
import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticRows
import com.h4ny.kernelmanager.ui.components.H4nYLineChart
import com.h4ny.kernelmanager.ui.components.H4nYChartRange
import com.h4ny.kernelmanager.ui.components.H4nYLineChartVariant
import com.h4ny.kernelmanager.ui.components.H4nYCircularGauge
import com.h4ny.kernelmanager.ui.components.H4nYCircularGaugeVariant
import com.h4ny.kernelmanager.ui.components.H4nYLinearGauge
import com.h4ny.kernelmanager.ui.components.H4nYLinearGaugeVariant

@Composable
fun RamScreen(
    modifier: Modifier = Modifier
) {
    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_ram),
        subtitle = stringResource(R.string.ram_subtitle),
        iconRes = R.drawable.ic_nav_ram,
        modifier = modifier
    ) {
        H4nYDiagnosticSection(
            title = stringResource(R.string.ram_overview),
            description = stringResource(R.string.ram_description),
            status = stringResource(R.string.monitoring_disconnected),
            emptyContent = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    H4nYCircularGauge(
                        value = null,
                        label = stringResource(R.string.ram_usage),
                        unit = "%",
                        variant = H4nYCircularGaugeVariant.LARGE,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }

                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = stringResource(R.string.ram_total),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "GiB",
                                iconRes = R.drawable.ic_nav_ram
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.ram_used),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "GiB",
                                iconRes = R.drawable.ic_nav_ram
                            )
                    }
                )
                H4nYResponsiveMetricPair(
                    first = {
                            H4nYMetricCard(
                                label = stringResource(R.string.ram_available),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "GiB",
                                iconRes = R.drawable.ic_nav_ram
                            )
                    },
                    second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.ram_cached),
                                value = H4nYMetricValue.Unavailable,
                                modifier = Modifier.fillMaxWidth(),
                                unit = "GiB",
                                iconRes = R.drawable.ic_nav_ram
                            )
                    }
                )
            }
        )

        H4nYLineChart(
            title = stringResource(R.string.ram_history),
            subtitle = stringResource(R.string.ram_utilization),
            points = emptyList(),
            unit = "%",
            range = H4nYChartRange.Fixed(0f, 100f),
            variant = H4nYLineChartVariant.MEDIUM,
            lineColor = MaterialTheme.colorScheme.primary,
            emptyDescription = stringResource(R.string.ram_history_empty)
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.ram_zram),
            labels = listOf(
                stringResource(R.string.ram_compression_algorithm),
                stringResource(R.string.ram_disk_size),
                stringResource(R.string.ram_original_size),
                stringResource(R.string.ram_compressed_size),
                stringResource(R.string.ram_memory_consumption),
                stringResource(R.string.ram_compression_ratio)
            ),
            note = stringResource(R.string.ram_zram_disconnected)
        )

        H4nYDiagnosticSection(
            title = stringResource(R.string.ram_swap),
            description = stringResource(R.string.ram_swap_description),
            status = stringResource(R.string.ram_swap_disconnected),
            emptyContent = {
                H4nYLinearGauge(
                    value = null,
                    label = stringResource(R.string.ram_swap_usage),
                    unit = "%",
                    variant = H4nYLinearGaugeVariant.STANDARD,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    animate = false
                )
            }
        )

        H4nYDiagnosticRows(
            title = stringResource(R.string.ram_parameters),
            labels = listOf(
                stringResource(R.string.ram_swappiness),
                stringResource(R.string.ram_vfs_pressure),
                stringResource(R.string.ram_dirty_ratio),
                stringResource(R.string.ram_dirty_background_ratio)
            ),
            note = stringResource(R.string.configuration_unavailable)
        )
    }
}
