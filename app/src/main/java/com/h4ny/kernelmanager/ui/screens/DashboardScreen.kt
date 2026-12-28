package com.h4ny.kernelmanager.ui.screens

import androidx.compose.ui.res.stringResource

import com.h4ny.kernelmanager.ui.components.H4nYBrandLogo

import android.os.Build
import android.system.Os
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
    modifier: Modifier = Modifier
) {
    val kernelRelease = remember {
        runCatching {
            Os.uname().release
        }.getOrNull()?.takeIf {
            it.isNotBlank()
        }
    } ?: stringResource(R.string.common_unavailable)

    val deviceName = remember {
        "${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})"
    }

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

            KernelCard(
                kernelRelease = kernelRelease,
                deviceName = deviceName
            )

            PerformanceProfilesSection()

            RootIntegrationSection()

            SystemOverviewSection()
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
    deviceName: String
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
                status = H4nYStatus.NOT_VERIFIED,
                variant = H4nYStatusVariant.CHIP,
                label = stringResource(R.string.dashboard_root_status)
            )

            H4nYStatusIndicator(
                status = H4nYStatus.NOT_VERIFIED,
                variant = H4nYStatusVariant.CHIP,
                label = stringResource(R.string.dashboard_compatibility_status)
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

@Composable
private fun RootIntegrationSection() {
    val labels = listOf(
        stringResource(R.string.dashboard_root_solution),
        stringResource(R.string.dashboard_root_access),
        stringResource(R.string.dashboard_bakasu_manager),
        stringResource(R.string.dashboard_manager_build),
        stringResource(R.string.dashboard_susfs_baseline),
        stringResource(R.string.dashboard_susfs_integration),
        stringResource(R.string.dashboard_selinux)
    )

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
            labels.forEachIndexed { index, label ->
                H4nYinfoRow(
                    label = label,
                    showDivider = index < labels.lastIndex
                ) {
                    H4nYStatusIndicator(
                        status = H4nYStatus.NOT_VERIFIED,
                        variant = H4nYStatusVariant.INDICATOR
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemOverviewSection() {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(
            title = stringResource(R.string.dashboard_system_overview)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            )
        ) {
            H4nYMetricCard(
                label = stringResource(R.string.nav_cpu),
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_nav_cpu,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = colors.primary
            )

            H4nYMetricCard(
                label = stringResource(R.string.nav_ram),
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_nav_ram,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = colors.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            )
        ) {
            H4nYMetricCard(
                label = stringResource(R.string.nav_battery),
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_nav_battery,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = semanticColors.success
            )

            H4nYMetricCard(
                label = stringResource(R.string.common_temperature),
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_metric_temperature,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = semanticColors.performanceProfile
            )
        }

        Text(
            text = stringResource(R.string.monitoring_disconnected),
            style = H4nYTypography.Caption,
            color = colors.onSurfaceVariant
        )
    }
}
