package com.h4ny.kernelmanager.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.ui.components.H4nYScreenLayout
import com.h4ny.kernelmanager.ui.components.H4nYCircularGauge
import com.h4ny.kernelmanager.ui.components.H4nYCircularGaugeVariant
import com.h4ny.kernelmanager.ui.components.H4nYcard
import com.h4ny.kernelmanager.ui.components.H4nYProfileState
import com.h4ny.kernelmanager.ui.components.H4nYProfileGroup
import com.h4ny.kernelmanager.ui.components.H4nYsectionHeader
import com.h4ny.kernelmanager.ui.components.H4nYinfoRow
import com.h4ny.kernelmanager.ui.components.H4nYStatus
import com.h4ny.kernelmanager.ui.components.H4nYStatusIndicator
import com.h4ny.kernelmanager.ui.components.H4nYStatusVariant
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.h4nyColors

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "H4nY Kernel Manager",
        subtitle = "v0.1-alpha",
        modifier = modifier
    ) {
        DashboardSection(
            title = "Device Information",
            iconRes = R.drawable.ic_section_device,
            description = "Device and kernel diagnostics",
            status = "Diagnostics not connected"
        )

        PerformanceProfilesSection()

        RootIntegrationSection()

        SystemOverviewSection()
    }
}

@Composable
private fun DashboardSection(
    title: String,
    description: String,
    status: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    H4nYcard(
        modifier = modifier
    ) {
        H4nYsectionHeader(
            title = title,
            subtitle = description,
            iconRes = iconRes
        )

        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}

/**
 * Read-only performance profile presentation.
 *
 * Profile availability and verified applied state
 * will be connected to the kernel control layer in KM5.
 */
@Composable
private fun PerformanceProfilesSection(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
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
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}

/**
 * Integration status presentation.
 * Actual diagnostic detection will be connected in KM4.
 */
@Composable
private fun RootIntegrationSection(
    modifier: Modifier = Modifier
) {
    val semanticColors = MaterialTheme.h4nyColors

    H4nYcard(
        modifier = modifier
    ) {
        H4nYsectionHeader(
            title = "Root & Kernel Integration",
            subtitle = "BakaSU / SUSFS / SELinux",
            iconRes = R.drawable.ic_section_integration
        )

        HorizontalDivider(
            thickness = H4nYDimensions.DividerThickness,
            color = semanticColors.outline
        )

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            val labels = listOf(
                "BakaSU",
                "SUSFS",
                "SELinux",
                "Root access"
            )

            labels.forEachIndexed { index, label ->
                H4nYinfoRow(
                    label = label,
                    showDivider = index < labels.lastIndex
                ) {
                    H4nYStatusIndicator(
                        status = H4nYStatus.NOT_VERIFIED,
                        variant = H4nYStatusVariant.CHIP
                    )
                }
            }
        }
    }
}


/**
 * Temporary read-only monitoring presentation.
 * Live measurements will be connected in KM4.
 */
@Composable
private fun SystemOverviewSection(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    H4nYcard(
        modifier = modifier
    ) {
        H4nYsectionHeader(
            title = "System Overview",
            iconRes = R.drawable.ic_section_overview
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingSmall
            )
        ) {
            H4nYCircularGauge(
                value = null,
                modifier = Modifier.weight(1f),
                label = "CPU",
                unit = "%",
                variant = H4nYCircularGaugeVariant.MEDIUM,
                indicatorColor = colors.primary
            )

            H4nYCircularGauge(
                value = null,
                modifier = Modifier.weight(1f),
                label = "RAM",
                unit = "%",
                variant = H4nYCircularGaugeVariant.MEDIUM,
                indicatorColor = colors.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingSmall
            )
        ) {
            H4nYCircularGauge(
                value = null,
                modifier = Modifier.weight(1f),
                label = "Battery",
                unit = "%",
                variant = H4nYCircularGaugeVariant.MEDIUM,
                indicatorColor = semanticColors.success
            )

            H4nYCircularGauge(
                value = null,
                modifier = Modifier.weight(1f),
                label = "Temperature",
                unit = "\u00B0C",
                variant = H4nYCircularGaugeVariant.MEDIUM,
                indicatorColor = semanticColors.performanceProfile
            )
        }

        Text(
            text = "Live monitoring not connected",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )
    }
}
