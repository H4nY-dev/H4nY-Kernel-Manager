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
fun RamScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "RAM",
        subtitle = "Memory monitoring & management",
        modifier = modifier
    ) {
        RamSection(
            title = "Memory Overview",
            description = "Total / Used / Available / Cached memory",
            status = "Live monitoring not connected"
        )

        RamSection(
            title = "ZRAM",
            description = "Compression / Disk size / Memory consumption",
            status = "ZRAM diagnostics not connected"
        )

        RamSection(
            title = "Swap",
            description = "Total / Used / Free swap",
            status = "Swap diagnostics not connected"
        )

        RamSection(
            title = "Memory Parameters",
            description = "Swappiness / VFS cache pressure / Dirty ratios",
            status = "Configuration controls unavailable"
        )
    }
}

@Composable
private fun RamSection(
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
