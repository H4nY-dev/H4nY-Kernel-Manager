package com.h4ny.kernelmanager.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

/**
 * Shared diagnostic section for CPU, RAM and Battery.
 *
 * Developer: H4nY_dev
 *
 * Presentation only. Does not read or modify kernel state.
 */
@Composable
fun H4nYDiagnosticSection(
    title: String,
    description: String,
    status: String,
    modifier: Modifier = Modifier,
    emptyContent: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme

    H4nYcard(
        modifier = modifier
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )

        if (emptyContent != null) {
            emptyContent()
        } else {
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}
