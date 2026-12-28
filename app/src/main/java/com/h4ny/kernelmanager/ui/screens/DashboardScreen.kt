package com.h4ny.kernelmanager.ui.screens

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
        } ?: "Unavailable"
    }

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
        Icon(
            painter = painterResource(
                R.drawable.ic_nav_cpu
            ),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(
                H4nYDimensions.IconXXLarge
            )
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXXSmall
            )
        ) {
            Text(
                text = "H4nY Kernel Manager",
                style = H4nYTypography.SectionTitle.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = colors.onBackground
            )

            Text(
                text = "v0.1-alpha \u00B7 Dashboard",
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
            text = "Kernel",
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
                label = "ROOT NOT VERIFIED"
            )

            H4nYStatusIndicator(
                status = H4nYStatus.NOT_VERIFIED,
                variant = H4nYStatusVariant.CHIP,
                label = "COMPATIBILITY NOT VERIFIED"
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
            title = "Performance Profiles"
        )

        H4nYProfileGroup(
            stateFor = {
                H4nYProfileState.UNAVAILABLE
            }
        )

        Text(
            text = "Profile controls unavailable",
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RootIntegrationSection() {
    val labels = listOf(
        "Root solution",
        "Root access",
        "BakaSU Manager",
        "Manager build",
        "SUSFS baseline",
        "SUSFS integration",
        "SELinux"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        H4nYsectionHeader(
            title = "Root & Kernel Integration"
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
            title = "System Overview"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            )
        ) {
            H4nYMetricCard(
                label = "CPU",
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_nav_cpu,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = colors.primary
            )

            H4nYMetricCard(
                label = "RAM",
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
                label = "Battery",
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_nav_battery,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = semanticColors.success
            )

            H4nYMetricCard(
                label = "Temperature",
                value = H4nYMetricValue.Unavailable,
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_metric_temperature,
                variant = H4nYMetricCardVariant.COMPACT,
                accentColor = semanticColors.performanceProfile
            )
        }

        Text(
            text = "Live monitoring not connected",
            style = H4nYTypography.Caption,
            color = colors.onSurfaceVariant
        )
    }
}
