package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.components.H4nYMonitoringControls
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.diagnostics.collectSelection
import com.h4ny.kernelmanager.ui.diagnostics.collectScreenStatus
import com.h4ny.kernelmanager.data.diagnostics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.ui.res.stringResource

import com.h4ny.kernelmanager.ui.components.H4nYBrandLogo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.ui.components.*
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors

/**
 * H4nY Kernel Manager
 *
 * Developer: H4nY_dev
 * Designed for Redmi 7.
 *
 * Dashboard presentation layer.
 * Basic device identity is read without root.
 * Advanced diagnostics and kernel controls remain
 * unavailable until KM4 and KM5.
 */
@Composable
fun DashboardScreen(
    diagnosticViewModel: DiagnosticViewModel,
    modifier: Modifier = Modifier
) {
    val state by diagnosticViewModel.collectScreenStatus()
    val identity by diagnosticViewModel.collectSelection {
        it.snapshot?.device.availableValue() to
            it.snapshot?.integration.availableValue()
    }
    val (device, integration) = identity

    val unavailable = stringResource(R.string.common_unavailable)

    val kernelRelease =
        integration?.kernelRelease
            ?: device?.kernelRelease
            ?: unavailable

    val deviceName = device?.let {
        "${it.manufacturer} ${it.model} (${it.device})"
    } ?: unavailable

    val busy = state.isRefreshing || state.isVerifyingRoot

    val root = rootPresentation(
        integration?.rootAccess,
        state.isVerifyingRoot
    )

    val compatibility = compatibilityPresentation(
        integration?.compatibility,
        busy
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = H4nYDimensions.ScreenHorizontalPadding,
                    vertical = H4nYDimensions.ScreenVerticalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.ScreenSectionSpacing
            )
        ) {
            DashboardHeader()

            H4nYMonitoringControls(
                viewModel = diagnosticViewModel,
                onPauseChanged =
                    diagnosticViewModel::setMonitoringPaused
            )

            KernelCard(
                kernelRelease = kernelRelease,
                deviceName = deviceName,
                root = root,
                compatibility = compatibility
            )

            OutlinedButton(
                onClick = diagnosticViewModel::refresh,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (state.isVerifyingRoot)
                            R.string.dashboard_verifying_root
                        else if (state.isRefreshing)
                            R.string.dashboard_refreshing
                        else R.string.dashboard_refresh
                    )
                )
            }

            if (state.hasError) {
                Text(
                    text = stringResource(R.string.dashboard_diagnostic_error),
                    color = MaterialTheme.colorScheme.error,
                    style = H4nYTypography.Caption
                )
            }

            PerformanceProfilesSection()

            RootIntegrationSection(
                integration = integration,
                root = root,
                busy = busy,
                verifying = state.isVerifyingRoot,
                onVerifyRoot = diagnosticViewModel::verifyRootAccess
            )

            SystemOverviewSection(diagnosticViewModel)
        }
    }
}

@Composable
private fun DashboardHeader() {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingSmall
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        H4nYBrandLogo()

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXXSmall
            )
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = H4nYTypography.SectionTitle.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colors.onBackground
            )

            Text(
                text = stringResource(R.string.dashboard_subtitle),
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KernelCard(
    kernelRelease: String,
    deviceName: String,
    root: DashboardStatus,
    compatibility: DashboardStatus
) {
    val colors = MaterialTheme.colorScheme

    H4nYcard(
        variant = H4nYcardVariant.OUTLINED,
        containerColor = colors.background,
        contentSpacing = H4nYDimensions.SpacingXSmall
    ) {
        Text(
            text = stringResource(R.string.common_kernel),
            style = H4nYTypography.Caption,
            color = colors.onSurfaceVariant
        )

        Text(
            text = kernelRelease,
            style = H4nYTypography.CardTitle.copy(
                fontWeight = FontWeight.Bold
            ),
            color = colors.onSurface
        )

        Text(
            text = deviceName,
            style = H4nYTypography.Body,
            color = colors.onSurfaceVariant
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            ),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            )
        ) {
            H4nYStatusIndicator(
                status = root.status,
                variant = H4nYStatusVariant.CHIP,
                label = stringResource(
                    R.string.dashboard_root_chip,
                    root.label
                )
            )

            H4nYStatusIndicator(
                status = compatibility.status,
                variant = H4nYStatusVariant.CHIP,
                label = stringResource(
                    R.string.dashboard_compatibility_chip,
                    compatibility.label
                )
            )
        }
    }
}

@Composable
private fun PerformanceProfilesSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(
            title = stringResource(R.string.dashboard_profiles)
        )

        H4nYProfileGroup(
            stateFor = {
                H4nYProfileState.UNAVAILABLE
            }
        )

        Text(
            text = stringResource(R.string.dashboard_profiles_unavailable),
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class DashboardStatus(
    val status: H4nYStatus,
    val label: String
)

private fun <T> DiagnosticResult<T>?.availableValue(): T? =
    when (this) {
        is DiagnosticResult.Available -> value
        else -> null
    }

@Composable
private fun rootPresentation(
    state: RootAccessState?,
    verifying: Boolean
): DashboardStatus {
    if (verifying) {
        return DashboardStatus(
            H4nYStatus.NOT_VERIFIED,
            stringResource(R.string.dashboard_verifying_root)
        )
    }

    val (status, label) = when (state) {
        RootAccessState.GRANTED ->
            H4nYStatus.AVAILABLE to R.string.dashboard_root_granted
        RootAccessState.DENIED ->
            H4nYStatus.WARNING to R.string.dashboard_root_denied
        RootAccessState.UNAVAILABLE ->
            H4nYStatus.UNAVAILABLE to R.string.common_unavailable
        RootAccessState.ERROR ->
            H4nYStatus.WARNING to R.string.dashboard_root_error
        else ->
            H4nYStatus.NOT_VERIFIED to R.string.common_not_verified
    }

    return DashboardStatus(status, stringResource(label))
}

@Composable
private fun compatibilityPresentation(
    state: KernelCompatibility?,
    verifying: Boolean
): DashboardStatus {
    val (status, label) = when (
        if (verifying) null else state
    ) {
        KernelCompatibility.COMPATIBLE ->
            H4nYStatus.AVAILABLE to R.string.dashboard_compatible
        KernelCompatibility.PARTIALLY_COMPATIBLE ->
            H4nYStatus.WARNING to R.string.dashboard_partially_compatible
        KernelCompatibility.INCOMPATIBLE ->
            H4nYStatus.UNAVAILABLE to R.string.dashboard_incompatible
        else ->
            H4nYStatus.NOT_VERIFIED to R.string.common_not_verified
    }

    return DashboardStatus(status, stringResource(label))
}

@Composable
private fun failureLabel(result: DiagnosticResult<*>?): String {
    val failure = (result as? DiagnosticResult.Unavailable)?.reason
    val label = when (failure) {
        DiagnosticFailure.PERMISSION_DENIED ->
            R.string.dashboard_permission_denied
        DiagnosticFailure.UNSUPPORTED ->
            R.string.dashboard_unsupported
        DiagnosticFailure.INVALID_DATA ->
            R.string.dashboard_invalid_data
        DiagnosticFailure.READ_ERROR ->
            R.string.dashboard_read_error
        DiagnosticFailure.NOT_AVAILABLE ->
            R.string.common_unavailable
        else ->
            R.string.common_not_verified
    }
    return stringResource(label)
}

@Composable
private fun DashboardValueRow(
    label: String,
    value: String
) {
    H4nYinfoRow(label = label) {
        Text(
            text = value,
            style = H4nYTypography.Body,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RootIntegrationSection(
    integration: KernelIntegrationInformation?,
    root: DashboardStatus,
    busy: Boolean,
    verifying: Boolean,
    onVerifyRoot: () -> Unit
) {
    val context = LocalContext.current
    var managerLaunchFailed by remember { mutableStateOf(false) }

    val metadata = integration?.buildMetadata
    val managerResult = integration?.manager
    val manager = managerResult.availableValue()
    val runtime = integration?.runtime
    val susfs = runtime?.susfs
    val selinuxResult = if (verifying) null else integration?.selinux

    val unknown = stringResource(R.string.common_not_verified)

    val susfsLabel = when {
        busy -> stringResource(R.string.dashboard_refreshing)
        susfs?.state == CapabilityState.VERIFIED -> susfs.version ?: unknown
        else -> unknown
    }

    val susfsStatus = when {
        busy -> stringResource(R.string.dashboard_refreshing)
        susfs?.state == CapabilityState.VERIFIED -> when {
            metadata == null ->
                stringResource(R.string.dashboard_susfs_version_verified)
            susfs.version == metadata.susfsBaseline ->
                stringResource(R.string.dashboard_susfs_version_matches)
            else ->
                stringResource(R.string.dashboard_susfs_version_mismatch)
        }
        susfs?.state == CapabilityState.UNAVAILABLE ->
            stringResource(R.string.dashboard_susfs_client_unavailable)
        susfs?.state == CapabilityState.PERMISSION_DENIED ->
            stringResource(R.string.dashboard_permission_denied)
        susfs?.state == CapabilityState.TIMEOUT ->
            stringResource(R.string.dashboard_susfs_timeout)
        susfs?.state == CapabilityState.INVALID_RESPONSE ->
            stringResource(R.string.dashboard_susfs_invalid)
        susfs?.state == CapabilityState.ERROR ->
            stringResource(R.string.dashboard_read_error)
        else -> unknown
    }

    val selinux = selinuxResult.availableValue()

    val selinuxLabel = when (selinux) {
        SelinuxState.ENFORCING ->
            stringResource(R.string.dashboard_selinux_enforcing)
        SelinuxState.PERMISSIVE ->
            stringResource(R.string.dashboard_selinux_permissive)
        SelinuxState.DISABLED ->
            stringResource(R.string.dashboard_selinux_disabled)
        null -> failureLabel(selinuxResult)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(
            title = stringResource(R.string.dashboard_root_integration)
        )

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            DashboardValueRow(
                stringResource(R.string.dashboard_root_solution),
                metadata?.rootSolution ?: unknown
            )

            H4nYinfoRow(
                label = stringResource(R.string.dashboard_root_access)
            ) {
                H4nYStatusIndicator(
                    status = root.status,
                    label = root.label
                )
            }

            DashboardValueRow(
                stringResource(R.string.dashboard_bakasu_manager),
                manager?.versionName ?: failureLabel(managerResult)
            )

            DashboardValueRow(
                stringResource(R.string.dashboard_manager_build),
                manager?.versionCode?.toString() ?: unknown
            )

            DashboardValueRow(
                stringResource(R.string.dashboard_susfs_baseline),
                metadata?.susfsBaseline ?: unknown
            )

            DashboardValueRow(
                stringResource(R.string.dashboard_susfs_runtime),
                susfsLabel
            )

            DashboardValueRow(
                stringResource(R.string.dashboard_susfs_version_status),
                susfsStatus
            )

            H4nYinfoRow(
                label = stringResource(R.string.dashboard_selinux),
                showDivider = false
            ) {
                H4nYStatusIndicator(
                    status = when (selinux) {
                        SelinuxState.ENFORCING -> H4nYStatus.AVAILABLE
                        SelinuxState.PERMISSIVE,
                        SelinuxState.DISABLED -> H4nYStatus.WARNING
                        null -> H4nYStatus.NOT_VERIFIED
                    },
                    label = selinuxLabel
                )
            }
        }

        Text(
            text = stringResource(R.string.dashboard_susfs_query_note),
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (metadata != null) {
            Text(
                text = stringResource(R.string.dashboard_metadata_note),
                style = H4nYTypography.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(R.string.dashboard_root_help),
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = stringResource(R.string.dashboard_root_last_check),
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedButton(
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                managerLaunchFailed = false
                try {
                    val intent = context.packageManager
                        .getLaunchIntentForPackage("com.resukisu.resukisu")

                    if (intent == null) {
                        managerLaunchFailed = true
                    } else {
                        context.startActivity(
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                } catch (_: ActivityNotFoundException) {
                    managerLaunchFailed = true
                } catch (_: SecurityException) {
                    managerLaunchFailed = true
                }
            }
        ) {
            Text(stringResource(R.string.dashboard_open_bakasu))
        }

        Button(
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
            onClick = onVerifyRoot
        ) {
            Text(
                stringResource(
                    if (integration?.rootAccess == RootAccessState.GRANTED)
                        R.string.dashboard_recheck_root
                    else R.string.dashboard_verify_root
                )
            )
        }

        if (managerLaunchFailed) {
            Text(
                text = stringResource(R.string.dashboard_bakasu_launch_error),
                color = MaterialTheme.colorScheme.error,
                style = H4nYTypography.Caption
            )
        }
    }
}

private fun metricValue(value: Double?): H4nYMetricValue =
    if (value != null && value.isFinite()) {
        H4nYMetricValue.Numeric(value)
    } else {
        H4nYMetricValue.Unavailable
    }

private data class DashboardMetrics(
    val cpuUsage: Double?,
    val memory: MemoryInformation?,
    val battery: BatteryInformation?
)

@Composable
private fun SystemOverviewSection(
    diagnosticViewModel: DiagnosticViewModel
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val metrics by diagnosticViewModel.collectSelection {
        DashboardMetrics(
            it.snapshot?.cpu?.totalUsagePercent,
            it.snapshot?.memory.availableValue(),
            it.snapshot?.battery.availableValue()
        )
    }
    val memory = metrics.memory
    val battery = metrics.battery

    val ramUsage = memory
        ?.takeIf {
            it.totalBytes > 0 &&
                it.availableBytes in 0L..it.totalBytes
        }
        ?.let {
            (it.totalBytes - it.availableBytes) * 100.0 / it.totalBytes
        }

    val batteryLevel =
        battery?.levelPercent?.takeIf { it in 0.0..100.0 }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(
            title = stringResource(R.string.dashboard_system_overview)
        )

        H4nYResponsiveMetricPair(
            first = {
                H4nYMetricCard(
                    label = stringResource(R.string.nav_cpu),
                    value = metricValue(metrics.cpuUsage),
                    unit = "%",
                    modifier = Modifier.fillMaxWidth(),
                    iconRes = R.drawable.ic_nav_cpu,
                    variant = H4nYMetricCardVariant.COMPACT,
                    accentColor = colors.primary
                )
            },
            second = {
                H4nYMetricCard(
                    label = stringResource(R.string.dashboard_ram_usage),
                    value = metricValue(ramUsage),
                    unit = "%",
                    modifier = Modifier.fillMaxWidth(),
                    iconRes = R.drawable.ic_nav_ram,
                    variant = H4nYMetricCardVariant.COMPACT,
                    accentColor = colors.primary
                )
            }
        )

        H4nYResponsiveMetricPair(
            first = {
                H4nYMetricCard(
                    label = stringResource(R.string.nav_battery),
                    value = metricValue(batteryLevel),
                    unit = "%",
                    modifier = Modifier.fillMaxWidth(),
                    iconRes = R.drawable.ic_nav_battery,
                    variant = H4nYMetricCardVariant.COMPACT,
                    accentColor = semanticColors.success
                )
            },
            second = {
                H4nYMetricCard(
                    label = stringResource(R.string.dashboard_battery_temperature),
                    value = metricValue(battery?.temperatureCelsius),
                    unit = "°C",
                    modifier = Modifier.fillMaxWidth(),
                    iconRes = R.drawable.ic_metric_temperature,
                    variant = H4nYMetricCardVariant.COMPACT,
                    accentColor = semanticColors.performanceProfile
                )
            }
        )

        Text(
            text = stringResource(R.string.dashboard_snapshot_note),
            style = H4nYTypography.Caption,
            color = colors.onSurfaceVariant
        )
    }
}
