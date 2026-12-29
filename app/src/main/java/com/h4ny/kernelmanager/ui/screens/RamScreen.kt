package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.components.H4nYMonitoringControls
import com.h4ny.kernelmanager.data.monitoring.MonitoringMetric
import androidx.compose.runtime.remember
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
import java.text.NumberFormat

@Composable
fun RamScreen(
    diagnosticViewModel: DiagnosticViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val state by diagnosticViewModel.collectScreenStatus()
    val selected by diagnosticViewModel.collectSelection(scrollState) {
        it.snapshot?.ram to
            (it.snapshot?.memory as? DiagnosticResult.Available)?.value
    }
    val (ram, memory) = selected
    val details = ram?.memory

    val total = memory?.totalBytes
    val available = memory?.availableBytes

    val used = if (
        total != null &&
        available != null &&
        total > 0 &&
        available in 0L..total
    ) {
        total - available
    } else {
        null
    }

    val usage = if (used != null && total != null && total > 0) {
        used * 100.0 / total
    } else {
        null
    }

    val busy = state.isRefreshing || state.isVerifyingRoot

    val status = stringResource(
        when {
            busy -> R.string.ram_refreshing
            state.hasError -> R.string.ram_read_error
            !state.hasSnapshot -> R.string.common_na
            else -> R.string.ram_snapshot_status
        }
    )

    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_ram),
        subtitle = stringResource(R.string.ram_subtitle),
        iconRes = R.drawable.ic_nav_ram,
        modifier = modifier,
        scrollState = scrollState
    ) {
        androidx.compose.runtime.key("overview") {
            H4nYDiagnosticSection(
                title = stringResource(R.string.ram_overview),
                description = stringResource(R.string.ram_description),
                status = status,
                emptyContent = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        H4nYCircularGauge(
                            value = usage?.toFloat(),
                            label = stringResource(R.string.ram_usage),
                            unit = "%",
                            variant = H4nYCircularGaugeVariant.LARGE
                        )
                    }

                    H4nYResponsiveMetricPair(
                        first = {
                            RamMetric(R.string.ram_total, total)
                        },
                        second = {
                            RamMetric(R.string.ram_used, used)
                        }
                    )

                    H4nYResponsiveMetricPair(
                        first = {
                            RamMetric(R.string.ram_available, available)
                        },
                        second = {
                            RamMetric(
                                R.string.ram_cached,
                                details?.cachedBytes
                            )
                        }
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
                        if (busy) R.string.ram_refreshing
                        else R.string.ram_refresh
                    )
                )
            }
        }

        androidx.compose.runtime.key("note") {
            Text(
                stringResource(R.string.ram_snapshot_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        androidx.compose.runtime.key("zram") {
            RamSection(stringResource(R.string.ram_zram)) {
                if (ram?.zram.isNullOrEmpty()) {
                    Text(stringResource(R.string.common_na))
                    Text(
                        stringResource(R.string.ram_root_note),
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    ram?.zram?.forEach { zram ->
                        key(zram.deviceName) {
                            ZramCard(zram, ram.swapDevices)
                        }
                    }
                }
            }
        }

        androidx.compose.runtime.key("swap") {
            RamSection(stringResource(R.string.ram_swap)) {
                H4nYLinearGauge(
                    value = details?.swapUsagePercent?.toFloat(),
                    label = stringResource(R.string.ram_swap_usage),
                    unit = "%",
                    animate = false
                )

                RamRow(
                    R.string.ram_swap_total,
                    ramBytes(details?.swapTotalBytes)
                )
                RamRow(
                    R.string.ram_swap_used,
                    ramBytes(details?.swapUsedBytes)
                )
                RamRow(
                    R.string.ram_swap_free,
                    ramBytes(details?.swapFreeBytes)
                )

                HorizontalDivider()

                Text(
                    stringResource(R.string.ram_swap_devices),
                    style = MaterialTheme.typography.titleSmall
                )

                val devices = ram?.swapDevices

                when {
                    devices == null ->
                        Text(stringResource(R.string.common_na))

                    devices.isEmpty() ->
                        Text(stringResource(R.string.ram_no_swap))

                    else -> devices.forEach { device ->
                        Text(
                            device.path,
                            style = MaterialTheme.typography.titleSmall
                        )

                        RamRow(
                            R.string.ram_swap_type,
                            device.type
                        )
                        RamRow(
                            R.string.ram_swap_priority,
                            device.priority.toString()
                        )
                        RamRow(
                            R.string.ram_swap_total,
                            ramBytes(device.totalBytes)
                        )
                        RamRow(
                            R.string.ram_swap_used,
                            ramBytes(device.usedBytes)
                        )
                    }
                }
            }
        }

        androidx.compose.runtime.key("pressure") {
            RamSection(stringResource(R.string.ram_pressure)) {
                H4nYResponsiveMetricPair(
                    first = {
                        PressureMetric(
                            R.string.ram_pressure_some,
                            ram?.pressure?.some?.average10
                        )
                    },
                    second = {
                        PressureMetric(
                            R.string.ram_pressure_full,
                            ram?.pressure?.full?.average10
                        )
                    }
                )

                PressureRows(
                    R.string.ram_pressure_some,
                    ram?.pressure?.some
                )

                HorizontalDivider()

                PressureRows(
                    R.string.ram_pressure_full,
                    ram?.pressure?.full
                )

                Text(
                    stringResource(R.string.ram_pressure_note),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        androidx.compose.runtime.key("details") {
            RamExpandableSection(
                title = R.string.ram_details,
                expandLabel = R.string.ram_expand_details,
                collapseLabel = R.string.ram_collapse_details
            ) {
                RamRow(R.string.ram_free, ramBytes(details?.freeBytes))
                RamRow(R.string.ram_buffers, ramBytes(details?.buffersBytes))
                RamRow(R.string.ram_cached, ramBytes(details?.cachedBytes))
                RamRow(R.string.ram_anonymous, ramBytes(details?.anonymousBytes))
                RamRow(R.string.ram_shared, ramBytes(details?.sharedBytes))
                RamRow(R.string.ram_slab, ramBytes(details?.slabBytes))
                RamRow(R.string.ram_reclaimable, ramBytes(details?.reclaimableBytes))
                RamRow(R.string.ram_unreclaimable, ramBytes(details?.unreclaimableBytes))
                RamRow(R.string.ram_swap_cached, ramBytes(details?.swapCachedBytes))
                RamRow(R.string.ram_kernel_stack, ramBytes(details?.kernelStackBytes))
                RamRow(R.string.ram_page_tables, ramBytes(details?.pageTablesBytes))
            }
        }

        androidx.compose.runtime.key("parameters") {
            RamExpandableSection(
                title = R.string.ram_parameters,
                expandLabel = R.string.ram_expand_parameters,
                collapseLabel = R.string.ram_collapse_parameters
            ) {
                val vm = ram?.vmParameters

                RamRow(
                    R.string.ram_swappiness,
                    ramInteger(vm?.get("swappiness"))
                )
                RamRow(
                    R.string.ram_vfs_pressure,
                    ramInteger(vm?.get("vfs_cache_pressure"))
                )
                RamRow(
                    R.string.ram_dirty_ratio,
                    ramNumber(vm?.get("dirty_ratio")?.toDouble(), "%")
                )
                RamRow(
                    R.string.ram_dirty_background_ratio,
                    ramNumber(vm?.get("dirty_background_ratio")?.toDouble(), "%")
                )
                RamRow(
                    R.string.ram_dirty_bytes,
                    ramInteger(vm?.get("dirty_bytes"), "B")
                )
                RamRow(
                    R.string.ram_dirty_background_bytes,
                    ramInteger(vm?.get("dirty_background_bytes"), "B")
                )
                RamRow(
                    R.string.ram_min_free,
                    ramInteger(vm?.get("min_free_kbytes"), "KiB")
                )
                RamRow(
                    R.string.ram_extra_free,
                    ramInteger(vm?.get("extra_free_kbytes"), "KiB")
                )
                RamRow(
                    R.string.ram_page_cluster,
                    ramInteger(vm?.get("page-cluster"))
                )
            }
        }

        androidx.compose.runtime.key("monitoring") {
            H4nYMonitoringControls(
                viewModel = diagnosticViewModel,
                onPauseChanged =
                    diagnosticViewModel::setMonitoringPaused
            )
        }

        androidx.compose.runtime.key("usage-chart") {
            H4nYLineChart(
                title = stringResource(R.string.ram_history),
                subtitle = stringResource(R.string.ram_utilization),
                points = monitoringChartPoints(
                    diagnosticViewModel, MonitoringMetric.RAM_USAGE, scrollState
                ),
                unit = "%",
                range = H4nYChartRange.Fixed(0f, 100f),
                variant = H4nYLineChartVariant.MEDIUM,
                lineColor = MaterialTheme.colorScheme.primary,
                emptyDescription = stringResource(R.string.ram_history_empty)
            )
        }

        androidx.compose.runtime.key("source") {
            Text(
                stringResource(R.string.ram_source_android),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ZramCard(
    zram: ZramInformation,
    swaps: List<RamSwapDevice>?
) {
    val stats = zram.statistics
    val swap = swaps?.firstOrNull {
        it.path.substringAfterLast('/') == zram.deviceName
    }

    Text(
        zram.deviceName,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary
    )

    H4nYLinearGauge(
        value = swap?.usagePercent?.toFloat(),
        label = stringResource(R.string.ram_swap_usage),
        unit = "%",
        animate = false
    )

    RamRow(
        R.string.ram_initialized,
        zram.initialized?.let {
            stringResource(
                if (it) R.string.ram_yes else R.string.ram_no
            )
        }
    )

    RamRow(
        R.string.ram_disk_size,
        ramBytes(zram.diskSizeBytes)
    )

    RamRow(
        R.string.ram_compression_algorithm,
        zram.algorithms?.active
    )

    RamRow(
        R.string.ram_compression_ratio,
        ramNumber(stats?.compressionRatio, ": 1")
    )

    RamRow(
        R.string.ram_original_size,
        ramBytes(stats?.originalBytes)
    )

    RamRow(
        R.string.ram_compressed_size,
        ramBytes(stats?.compressedBytes)
    )

    RamRow(
        R.string.ram_memory_consumption,
        ramBytes(stats?.memoryUsedBytes)
    )

    RamRow(
        R.string.ram_memory_savings,
        ramBytes(stats?.memorySavingsBytes)
    )

    RamRow(
        R.string.ram_memory_efficiency,
        ramNumber(stats?.memorySavingsPercent, "%")
    )

    var expanded by rememberSaveable(zram.deviceName) {
        mutableStateOf(false)
    }

    OutlinedButton(
        onClick = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            stringResource(
                if (expanded) R.string.ram_collapse_zram
                else R.string.ram_expand_zram
            )
        )
    }

    if (expanded) {
        RamRow(
            R.string.ram_available_algorithms,
            zram.algorithms?.available?.joinToString(", ")
        )

        RamRow(
            R.string.ram_memory_limit,
            if (stats?.memoryLimitBytes == 0L) {
                stringResource(R.string.ram_unlimited)
            } else {
                ramBytes(stats?.memoryLimitBytes)
            }
        )

        RamRow(
            R.string.ram_peak_memory,
            ramBytes(stats?.maximumMemoryUsedBytes)
        )

        RamRow(
            R.string.ram_same_pages,
            ramInteger(stats?.samePages)
        )

        RamRow(
            R.string.ram_compacted_pages,
            ramInteger(stats?.compactedPages)
        )

        RamRow(
            R.string.ram_huge_pages,
            ramInteger(stats?.hugePages)
        )

        RamRow(
            R.string.ram_compression_streams,
            ramInteger(zram.maxCompressionStreams?.toLong())
        )
    }
}

@Composable
private fun RamMetric(
    label: Int,
    bytes: Long?
) {
    H4nYMetricCard(
        label = stringResource(label),
        value = bytes?.let {
            H4nYMetricValue.Numeric(it / 1073741824.0)
        } ?: H4nYMetricValue.Unavailable,
        unit = "GiB",
        iconRes = R.drawable.ic_nav_ram,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PressureMetric(
    label: Int,
    value: Double?
) {
    H4nYMetricCard(
        label = stringResource(label),
        value = value?.let {
            H4nYMetricValue.Numeric(it)
        } ?: H4nYMetricValue.Unavailable,
        unit = "%",
        supportingText = "avg10",
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PressureRows(
    label: Int,
    sample: MemoryPressureSample?
) {
    Text(
        stringResource(label),
        style = MaterialTheme.typography.titleSmall
    )

    RamTextRow("avg10", ramNumber(sample?.average10, "%"))
    RamTextRow("avg60", ramNumber(sample?.average60, "%"))
    RamTextRow("avg300", ramNumber(sample?.average300, "%"))

    RamRow(
        R.string.ram_pressure_total,
        ramNumber(
            sample?.totalMicroseconds?.div(1000000.0),
            "s"
        )
    )
}

@Composable
private fun RamSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium
        )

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
private fun RamExpandableSection(
    title: Int,
    expandLabel: Int,
    collapseLabel: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    RamSection(stringResource(title)) {
        OutlinedButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(
                    if (expanded) collapseLabel else expandLabel
                )
            )
        }

        if (expanded) {
            content()
        }
    }
}

@Composable
private fun RamRow(
    label: Int,
    value: String?
) {
    RamTextRow(stringResource(label), value)
}

@Composable
private fun RamTextRow(
    label: String,
    value: String?
) {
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
private fun ramNumber(
    value: Double?,
    unit: String
): String? {
    if (value == null || !value.isFinite()) return null

    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 2
        }
    }

    return "${format.format(value)} $unit"
}

@Composable
private fun ramBytes(bytes: Long?): String? =
    ramNumber(bytes?.div(1048576.0), "MiB")

@Composable
private fun ramInteger(
    value: Long?,
    unit: String? = null
): String? {
    if (value == null) return null

    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getIntegerInstance(locale)
    }

    return if (unit == null) {
        format.format(value)
    } else {
        "${format.format(value)} $unit"
    }
}
