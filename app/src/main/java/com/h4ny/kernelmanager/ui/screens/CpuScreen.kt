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
import com.h4ny.kernelmanager.data.diagnostics.CpuPolicyInformation
import com.h4ny.kernelmanager.data.diagnostics.CpuInformation
import com.h4ny.kernelmanager.ui.components.*
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.diagnostics.collectSelection
import com.h4ny.kernelmanager.ui.diagnostics.collectScreenStatus
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import java.text.NumberFormat

@Composable
fun CpuScreen(
    diagnosticViewModel: DiagnosticViewModel,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val state by diagnosticViewModel.collectScreenStatus()
    val selectedCpu by diagnosticViewModel.collectSelection(scrollState) { it.snapshot?.cpu }
    val cpu = selectedCpu
    val busy = state.isRefreshing || state.isVerifyingRoot

    val currentFrequency = cpu?.policies
        ?.mapNotNull { it.currentFrequencyKhz }
        ?.maxOrNull()
        ?.div(1000.0)

    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_cpu),
        subtitle = stringResource(R.string.cpu_subtitle),
        iconRes = R.drawable.ic_nav_cpu,
        modifier = modifier,
        scrollState = scrollState
    ) {
        androidx.compose.runtime.key("overview") {
            H4nYDiagnosticSection(
                title = stringResource(R.string.cpu_overview),
                description = stringResource(R.string.cpu_description),
                status = stringResource(
                    when {
                        busy -> R.string.cpu_refreshing
                        state.hasError -> R.string.cpu_read_error
                        cpu == null -> R.string.common_na
                        else -> R.string.cpu_snapshot_status
                    }
                ),
                emptyContent = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        H4nYCircularGauge(
                            value = cpu?.totalUsagePercent?.toFloat(),
                            label = stringResource(R.string.cpu_usage),
                            unit = "%",
                            variant = H4nYCircularGaugeVariant.LARGE
                        )
                    }

                    H4nYResponsiveMetricPair(
                        first = {
                            H4nYMetricCard(
                                label = stringResource(
                                    R.string.cpu_highest_current_frequency
                                ),
                                value = cpuMetric(currentFrequency),
                                modifier = Modifier.fillMaxWidth(),
                                unit = "MHz",
                                iconRes = R.drawable.ic_nav_cpu
                            )
                        },
                        second = {
                            H4nYMetricCard(
                                label = stringResource(R.string.cpu_temperature),
                                value = cpuMetric(cpu?.temperatureCelsius),
                                modifier = Modifier.fillMaxWidth(),
                                unit = "°C",
                                supportingText = stringResource(
                                    R.string.cpu_sensor_maximum
                                ),
                                iconRes = R.drawable.ic_metric_temperature,
                                accentColor =
                                    MaterialTheme.h4nyColors.performanceProfile
                            )
                        }
                    )
                }
            )
        }

        androidx.compose.runtime.key("status") {
            Text(
                text = stringResource(
                    when {
                        busy -> R.string.cpu_refreshing
                        state.hasError -> R.string.cpu_read_error
                        cpu == null -> R.string.common_na
                        else -> R.string.cpu_snapshot_status
                    }
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        if (busy) R.string.cpu_refreshing
                        else R.string.cpu_refresh
                    )
                )
            }
        }

        androidx.compose.runtime.key("note") {
            Text(
                text = stringResource(R.string.cpu_snapshot_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        androidx.compose.runtime.key("topology") {
            CpuSection(stringResource(R.string.cpu_clusters)) {
                CpuRow(
                    stringResource(R.string.cpu_processor),
                    cpu?.processor
                )
                CpuRow(
                    stringResource(R.string.cpu_architecture),
                    cpu?.architecture
                )
                CpuRow(
                    stringResource(R.string.cpu_online_cores),
                    cpu?.onlineCpus?.let { online ->
                        val possible = cpu.possibleCpus
                        if (possible != null) {
                            "${online.size}/${possible.size}"
                        } else {
                            online.size.toString()
                        }
                    }
                )
                CpuRow(
                    stringResource(R.string.cpu_policies),
                    cpu?.policies?.takeIf { it.isNotEmpty() }
                        ?.size?.toString()
                )
            }
        }

        if (cpu != null) {
            for ((index, policy) in cpu.policies.withIndex()) {
                androidx.compose.runtime.key("cpu-policy-${policy.id}") {
                    CpuPolicyCard(policy, cpu, index)
                }
            }

            val grouped = cpu.policies
                .flatMap { it.relatedCpus.orEmpty() }
                .toSet()

            val ungrouped = (
                cpu.possibleCpus.orEmpty() +
                cpu.onlineCpus.orEmpty() +
                cpu.coreUsagePercent.keys
            ).distinct().sorted().filterNot { it in grouped }

            if (ungrouped.isNotEmpty()) {
                androidx.compose.runtime.key("cpu-ungrouped") {
                    CpuSection(
                        stringResource(R.string.cpu_ungrouped_cores)
                    ) {
                        CpuCoreGrid(ungrouped, cpu)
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

        androidx.compose.runtime.key("usage-chart") {
            H4nYLineChart(
                title = stringResource(R.string.cpu_usage_history),
                subtitle = stringResource(R.string.cpu_utilization),
                points = monitoringChartPoints(
                    diagnosticViewModel, MonitoringMetric.CPU_USAGE, scrollState
                ),
                unit = "%",
                range = H4nYChartRange.Fixed(0f, 100f),
                variant = H4nYLineChartVariant.MEDIUM,
                lineColor = MaterialTheme.colorScheme.primary,
                emptyDescription = stringResource(R.string.cpu_history_empty)
            )
        }

        androidx.compose.runtime.key("thermal-idle") {
            CpuSection(stringResource(R.string.cpu_thermal_idle)) {
                Text(
                    stringResource(R.string.cpu_thermal_sensors),
                    style = MaterialTheme.typography.titleSmall
                )

                if (cpu?.thermalSensors.isNullOrEmpty()) {
                    Text(stringResource(R.string.common_na))
                } else {
                    cpu?.thermalSensors?.forEach { sensor ->
                        CpuRow(
                            sensor.name,
                            cpuNumber(sensor.temperatureCelsius, "°C")
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    stringResource(R.string.cpu_idle_states),
                    style = MaterialTheme.typography.titleSmall
                )

                if (cpu?.idleStates.isNullOrEmpty()) {
                    Text(stringResource(R.string.common_na))
                } else {
                    cpu?.idleStates?.groupBy { it.cpuId }
                        ?.forEach { (id, states) ->
                            var expanded by rememberSaveable(id) {
                                mutableStateOf(false)
                            }

                            OutlinedButton(
                                onClick = { expanded = !expanded },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    stringResource(
                                        if (expanded) R.string.cpu_idle_collapse
                                        else R.string.cpu_idle_expand,
                                        id
                                    )
                                )
                            }

                            if (expanded) {
                            for (idle in states) {
                                val label = listOfNotNull(
                                    idle.name ?: "state${idle.stateId}",
                                    idle.description
                                ).joinToString(" · ")

                                CpuRow(
                                    label,
                                    idle.timeMicroseconds?.let {
                                        cpuNumber(it / 1000000.0, "s")
                                    }
                                )
                                CpuRow(
                                    stringResource(R.string.cpu_idle_usage),
                                    idle.usageCount?.let {
                                        cpuInteger(it)
                                    }
                                )
                            }
                            }
                        }
                }
            }
        }

        androidx.compose.runtime.key("statistics") {
            CpuSection(stringResource(R.string.cpu_statistics)) {
                if (cpu?.policies.isNullOrEmpty()) {
                    Text(stringResource(R.string.common_na))
                } else {
                    cpu?.policies?.forEach { policy ->
                        Text(
                            "policy${policy.id}",
                            style = MaterialTheme.typography.titleSmall
                        )

                        CpuRow(
                            stringResource(R.string.cpu_total_transitions),
                            policy.totalTransitions?.let {
                                cpuInteger(it)
                            }
                        )

                        Text(
                            stringResource(R.string.cpu_time_in_state),
                            style = MaterialTheme.typography.bodySmall
                        )

                        if (policy.timeInState.isEmpty()) {
                            Text(stringResource(R.string.common_na))
                        } else {
                            policy.timeInState.toSortedMap()
                                .forEach { (frequency, ticks) ->
                                    CpuRow(
                                        cpuNumber(frequency / 1000.0, "MHz"),
                                        cpuInteger(ticks)
                                    )
                                }
                        }
                    }
                }
            }
        }

        androidx.compose.runtime.key("temperature-chart") {
            H4nYLineChart(
                title = stringResource(R.string.cpu_temperature_history),
                subtitle = stringResource(R.string.cpu_thermal_monitoring),
                points = monitoringChartPoints(
                    diagnosticViewModel, MonitoringMetric.CPU_TEMPERATURE, scrollState
                ),
                unit = "°C",
                range = H4nYChartRange.Automatic,
                variant = H4nYLineChartVariant.MEDIUM,
                lineColor = MaterialTheme.h4nyColors.performanceProfile,
                emptyDescription =
                    stringResource(R.string.cpu_temperature_empty)
            )
        }
    }
}

@Composable
private fun CpuPolicyCard(
    policy: CpuPolicyInformation,
    cpu: CpuInformation,
    clusterIndex: Int
) {
    CpuSection(
        stringResource(
            R.string.cpu_cluster_title,
            clusterIndex,
            policy.id
        )
    ) {
        Text(
            policy.currentFrequencyKhz?.let {
                cpuNumber(it / 1000.0, "MHz")
            } ?: stringResource(R.string.common_na),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        CpuCoreGrid(policy.relatedCpus.orEmpty(), cpu)

        HorizontalDivider()

        CpuRow(
            stringResource(R.string.cpu_scaling_driver),
            policy.driver
        )
        CpuRow(
            stringResource(R.string.cpu_current_governor),
            policy.governor
        )
        CpuRow(
            stringResource(R.string.cpu_min_frequency),
            policy.minimumFrequencyKhz?.let {
                cpuNumber(it / 1000.0, "MHz")
            }
        )
        CpuRow(
            stringResource(R.string.cpu_max_frequency),
            policy.maximumFrequencyKhz?.let {
                cpuNumber(it / 1000.0, "MHz")
            }
        )

        Text(
            stringResource(R.string.cpu_available_governors),
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            policy.availableGovernors
                .takeIf { it.isNotEmpty() }
                ?.joinToString(", ")
                ?: stringResource(R.string.common_na),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            stringResource(R.string.cpu_available_frequencies),
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            if (policy.availableFrequenciesKhz.isEmpty()) {
                stringResource(R.string.common_na)
            } else {
                policy.availableFrequenciesKhz
                    .map { cpuNumber(it / 1000.0, "MHz") }
                    .joinToString(", ")
            },
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun CpuCoreGrid(
    cores: List<Int>,
    cpu: CpuInformation
) {
    if (cores.isEmpty()) {
        Text(stringResource(R.string.common_na))
        return
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalConfiguration.current.fontScale
        val columns = when {
            fontScale > 1.5f -> 1
            fontScale > 1.2f -> 2
            maxWidth >= 344.dp -> 4
            maxWidth >= 172.dp -> 2
            else -> 1
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (group in cores.chunked(columns)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (id in group) {
                        val online = cpu.onlineCpus?.contains(id)

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "CPU $id",
                                style = MaterialTheme.typography.labelLarge
                            )

                            H4nYCircularGauge(
                                value = if (online == false) {
                                    null
                                } else {
                                    cpu.coreUsagePercent[id]?.toFloat()
                                },
                                unit = "%",
                                variant = H4nYCircularGaugeVariant.SMALL
                            )

                            Text(
                                stringResource(
                                    when (online) {
                                        true -> R.string.cpu_core_online
                                        false -> R.string.cpu_core_offline
                                        null -> R.string.common_na
                                    }
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = when (online) {
                                    true -> MaterialTheme.h4nyColors.success
                                    false -> MaterialTheme.h4nyColors.warning
                                    null -> MaterialTheme.h4nyColors.unknown
                                }
                            )
                        }
                    }

                    repeat(columns - group.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CpuSection(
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
private fun CpuRow(
    label: String,
    value: String?
) {
    val fontScale = LocalConfiguration.current.fontScale
    val displayed = value ?: stringResource(R.string.common_na)

    if (fontScale > 1.5f) {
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

private fun cpuMetric(value: Double?): H4nYMetricValue =
    if (value != null && value.isFinite()) {
        H4nYMetricValue.Numeric(value)
    } else {
        H4nYMetricValue.Unavailable
    }

@Composable
private fun cpuNumber(value: Double, unit: String): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 1
        }
    }
    return "${format.format(value)} $unit"
}

@Composable
private fun cpuInteger(value: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getIntegerInstance(locale)
    }
    return format.format(value)
}
