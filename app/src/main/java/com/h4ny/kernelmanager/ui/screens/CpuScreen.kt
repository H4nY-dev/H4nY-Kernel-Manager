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
fun CpuScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "CPU",
        subtitle = "Processor monitoring & configuration",
        modifier = modifier
    ) {
        CpuSection(
            title = "CPU Overview",
            description = "Processor information and utilization",
            status = "Live monitoring not connected"
        )

        CpuSection(
            title = "CPU Clusters",
            description = "CPU policies and individual core frequencies",
            status = "CPU topology not detected"
        )

        CpuSection(
            title = "Frequency & Governor",
            description = "Minimum / Maximum / Governor",
            status = "Configuration controls unavailable"
        )

        CpuSection(
            title = "CPU Statistics",
            description = "Time in state / Frequency transitions",
            status = "Statistics not connected"
        )

        CpuSection(
            title = "Thermal & Idle",
            description = "CPU temperature and idle states",
            status = "Diagnostics not connected"
        )
    }
}

@Composable
private fun CpuSection(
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
