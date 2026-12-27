package com.h4ny.kernelmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val H4nYColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = SurfaceDark,
    onSurface = PureWhite,
    onSurfaceVariant = TextSecondary
)

@Composable
fun H4nYKernelManagerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = H4nYColorScheme,
        content = content
    )
}
