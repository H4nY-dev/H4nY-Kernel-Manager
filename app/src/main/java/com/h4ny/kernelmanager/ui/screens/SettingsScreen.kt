package com.h4ny.kernelmanager.ui.screens

import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.components.H4nYcard
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.ui.components.H4nYScreenLayout
import com.h4ny.kernelmanager.ui.components.H4nYinfoRow
import com.h4ny.kernelmanager.ui.components.ThemeSelector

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

    H4nYScreenLayout(
        title = "Settings",
        subtitle = "Application preferences & information",
        modifier = modifier
    ) {
        SettingsSection(title = "Appearance") {
            Text(
                text = "Application theme",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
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

        SettingsSection(title = "Application Preferences") {
            Text(
                text = "Additional preferences planned",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        SettingsSection(title = "Safety & Diagnostics") {
            Text(
                text = "Kernel controls unavailable",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        SettingsSection(title = "About") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "H4nY",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )

                Text(
                    text = "Kernel Manager",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )

                Text(
                    text = "v0.1-alpha",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }

            HorizontalDivider(
                color = colors.onSurface.copy(alpha = 0.12f)
            )

            H4nYinfoRow(
                label = "Developer",
                value = "H4nY_dev",
                showDivider = true
            )
            H4nYinfoRow(
                label = "Target device",
                value = "Onclite",
                showDivider = true
            )
            H4nYinfoRow(
                label = "Release channel",
                value = "Alpha",
                showDivider = true
            )
            H4nYinfoRow(
                label = "Project type",
                value = "Open-source project",
                showDivider = false
            )
        }
    }

    if (error != null) {
        AlertDialog(
            onDismissRequest = onDismissError,
            title = {
                Text("Settings error")
            },
            text = {
                Text(error)
            },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme

    H4nYcard(
        modifier = modifier,
        contentSpacing = H4nYDimensions.CardSectionSpacing
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )

        content()
    }
}
