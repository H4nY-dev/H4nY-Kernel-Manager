package com.h4ny.kernelmanager.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.components.H4nYScreenLayout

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
            description = "Device and kernel diagnostics",
            status = "Diagnostics not connected"
        )

        DashboardSection(
            title = "Kernel Profiles",
            description = "Battery / Balanced / Performance",
            status = "Profile controls unavailable"
        )

        DashboardSection(
            title = "Root & Kernel Integration",
            description = "BakaSU / SUSFS / SELinux",
            status = "Integration status not verified"
        )

        DashboardSection(
            title = "System Overview",
            description = "CPU / RAM / Battery / Temperature",
            status = "Live monitoring not connected"
        )
    }
}

@Composable
private fun DashboardSection(
    title: String,
    description: String,
    status: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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

            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}
