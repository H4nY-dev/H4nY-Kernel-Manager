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
fun BatteryScreen(
    modifier: Modifier = Modifier
) {
    H4nYScreenLayout(
        title = "Battery",
        subtitle = "Battery monitoring & power management",
        modifier = modifier
    ) {
        BatterySection(
            title = "Battery Overview",
            description = "Level / Temperature / Voltage / Current / Health",
            status = "Battery monitoring not connected"
        )

        BatterySection(
            title = "Charging Information",
            description = "Power source / Charging status / Charge counter",
            status = "Charging diagnostics not connected"
        )

        BatterySection(
            title = "Power History",
            description = "Battery level and power consumption trends",
            status = "No data collected"
        )

        BatterySection(
            title = "Sleep & Suspend",
            description = "Uptime / Deep sleep / Suspend statistics",
            status = "Sleep diagnostics not connected"
        )

        BatterySection(
            title = "Thermal Management",
            description = "Thermal zones / Cooling devices / Thermal status",
            status = "Read-only diagnostics not connected"
        )
    }
}

@Composable
private fun BatterySection(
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
