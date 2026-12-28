package com.h4ny.kernelmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.ui.components.H4nYDiagnosticLayout
import com.h4ny.kernelmanager.ui.components.H4nYcard
import com.h4ny.kernelmanager.ui.components.H4nYcardVariant
import com.h4ny.kernelmanager.ui.components.H4nYinfoRow
import com.h4ny.kernelmanager.ui.components.H4nYsectionHeader
import com.h4ny.kernelmanager.ui.components.ThemeSelector
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    isSaving: Boolean,
    error: String?,
    onThemeSelected: (ThemeMode) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    val versionName = remember(context) {
        @Suppress("DEPRECATION")
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "Unknown"
    }

    val releaseChannel = when {
        versionName.contains("alpha", true) -> "Alpha"
        versionName.contains("beta", true) -> "Beta"
        versionName.contains("-rc", true) -> "Release Candidate"
        versionName.contains("stable", true) -> "Stable"
        else -> "Unknown"
    }

    H4nYDiagnosticLayout(
        title = "Settings",
        subtitle = "Application preferences & information",
        iconRes = R.drawable.ic_nav_settings,
        modifier = modifier
    ) {
        H4nYsectionHeader(title = "Appearance")

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = colors.background
        ) {
            Text(
                text = "Application theme",
                style = H4nYTypography.CardTitle,
                color = colors.onSurface
            )

            ThemeSelector(
                selectedMode = themeMode,
                onModeSelected = onThemeSelected,
                enabled = !isSaving
            )

            if (isSaving) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        H4nYsectionHeader(title = "About")

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = colors.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = H4nYDimensions.SpacingSmall
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nav_cpu),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(
                        H4nYDimensions.IconXXLarge
                    )
                )

                Text(
                    text = "H4nY",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )

                Text(
                    text = "Kernel Manager",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = colors.onSurface
                )

                Text(
                    text = "v$versionName \u00B7 H4nY_dev",
                    style = H4nYTypography.Caption,
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant
                )

                Spacer(
                    Modifier.height(H4nYDimensions.SpacingSmall)
                )

                Text(
                    text = "Designed for Redmi 7.",
                    style = H4nYTypography.Caption,
                    textAlign = TextAlign.Center,
                    color = colors.onSurface
                )
            }

            HorizontalDivider(
                color = colors.outline.copy(alpha = 0.4f)
            )

            H4nYinfoRow(
                label = "Developer",
                value = "H4nY_dev",
                showDivider = true
            )

            H4nYinfoRow(
                label = "Version",
                value = "v$versionName",
                showDivider = true
            )

            H4nYinfoRow(
                label = "Release channel",
                value = releaseChannel,
                showDivider = true
            )

            H4nYinfoRow(
                label = "Target device",
                value = "Redmi 7",
                showDivider = true
            )

            H4nYinfoRow(
                label = "Project type",
                value = "Open-source (planned)",
                showDivider = false
            )

            HorizontalDivider(
                color = colors.outline.copy(alpha = 0.4f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = H4nYDimensions.SpacingSmall
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                Text(
                    text = "Built with precision.",
                    style = H4nYTypography.Caption,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Developed with passion.",
                    style = H4nYTypography.Caption,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = { Text("Settings error") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text("OK")
                }
            }
        )
    }
}
