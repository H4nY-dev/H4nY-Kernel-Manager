package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.components.LanguageSelector
import com.h4ny.kernelmanager.ui.components.H4nYMonitoringSettings

import androidx.compose.ui.res.stringResource


import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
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
    onOpenLegalInformation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current

    val versionName = remember(context) {
        @Suppress("DEPRECATION")
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
    } ?: stringResource(R.string.common_unknown)

    val releaseChannel = when {
        versionName.contains("alpha", true) -> stringResource(R.string.settings_alpha)
        versionName.contains("beta", true) -> stringResource(R.string.settings_beta)
        versionName.contains("-rc", true) -> stringResource(R.string.settings_rc)
        versionName.contains("stable", true) -> stringResource(R.string.settings_stable)
        else -> stringResource(R.string.common_unknown)
    }

    H4nYDiagnosticLayout(
        title = stringResource(R.string.nav_settings),
        subtitle = stringResource(R.string.settings_subtitle),
        iconRes = R.drawable.ic_nav_settings,
        modifier = modifier
    ) {
        H4nYsectionHeader(title = stringResource(R.string.settings_appearance))

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = colors.background
        ) {
            Text(
                text = stringResource(R.string.settings_theme),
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

        H4nYsectionHeader(
            title = stringResource(R.string.settings_language)
        )

        H4nYcard(
            variant = H4nYcardVariant.OUTLINED,
            containerColor = colors.background
        ) {
            LanguageSelector(
                enabled = !isSaving
            )
        }

        H4nYMonitoringSettings()

        H4nYsectionHeader(title = stringResource(R.string.settings_about))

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
                Image(
                    painter = painterResource(
                        R.drawable.h4ny_brand_presentation
                    ),
                    contentDescription = stringResource(
                        R.string.app_name
                    ),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(200.dp)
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
                    text = stringResource(R.string.settings_designed_for),
                    style = H4nYTypography.Caption,
                    textAlign = TextAlign.Center,
                    color = colors.onSurface
                )
            }

            HorizontalDivider(
                color = colors.outline.copy(alpha = 0.4f)
            )

            H4nYinfoRow(
                label = stringResource(R.string.settings_developer),
                value = stringResource(R.string.developer_name),
                showDivider = true
            )

            H4nYinfoRow(
                label = stringResource(R.string.settings_version),
                value = "v$versionName",
                showDivider = true
            )

            H4nYinfoRow(
                label = stringResource(R.string.settings_release_channel),
                value = releaseChannel,
                showDivider = true
            )

            H4nYinfoRow(
                label = stringResource(R.string.settings_target_device),
                value = stringResource(R.string.brand_target),
                showDivider = true
            )

            H4nYinfoRow(
                label = stringResource(R.string.settings_project_type),
                value = stringResource(R.string.settings_source_available),
                showDivider = false
            )

            OutlinedButton(
                onClick = onOpenLegalInformation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.legal_title))
            }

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
                    text = stringResource(R.string.settings_precision),
                    style = H4nYTypography.Caption,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(R.string.settings_passion),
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
            title = { Text(stringResource(R.string.settings_error)) },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text(stringResource(R.string.common_ok))
                }
            }
        )
    }
}
