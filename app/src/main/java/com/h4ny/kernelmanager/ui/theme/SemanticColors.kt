package com.h4ny.kernelmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Theme-aware semantic colors for diagnostic states
 * and reusable H4nY UI components.
 */
@Immutable
data class H4nYSemanticColors(
    val success: Color,
    val warning: Color,
    val error: Color,
    val information: Color,
    val unknown: Color,
    val batteryProfile: Color,
    val balancedProfile: Color,
    val performanceProfile: Color,
    val gaugeTrack: Color,
    val chartGrid: Color,
    val outline: Color
)

private val DarkSemanticColors = H4nYSemanticColors(
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    information = Color(0xFF00D9FF),
    unknown = Color(0xFF9E9E9E),

    batteryProfile = Color(0xFF4ADE80),
    balancedProfile = Color(0xFF00D9FF),
    performanceProfile = Color(0xFFFB923C),

    gaugeTrack = Color(0xFF353535),
    chartGrid = Color(0xFF303030),
    outline = Color(0xFF404040)
)

private val LightSemanticColors = H4nYSemanticColors(
    success = Color(0xFF166534),
    warning = Color(0xFF92400E),
    error = Color(0xFFB91C1C),
    information = Color(0xFF00758A),
    unknown = Color(0xFF595959),

    batteryProfile = Color(0xFF166534),
    balancedProfile = Color(0xFF00758A),
    performanceProfile = Color(0xFFC2410C),

    gaugeTrack = Color(0xFFD1D5DB),
    chartGrid = Color(0xFFD1D5DB),
    outline = Color(0xFF9CA3AF)
)

/**
 * Resolves semantic colors from the active application
 * color scheme rather than the Android system theme.
 */
val MaterialTheme.h4nyColors: H4nYSemanticColors
    @Composable
    get() = if (colorScheme.background.luminance() < 0.5f) {
        DarkSemanticColors
    } else {
        LightSemanticColors
    }
