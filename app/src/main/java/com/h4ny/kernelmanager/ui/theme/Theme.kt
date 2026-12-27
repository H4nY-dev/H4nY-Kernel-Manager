package com.h4ny.kernelmanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.h4ny.kernelmanager.data.model.ThemeMode

private val PureBlackColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = SurfaceDark,
    onSurface = PureWhite,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = PureBlack,
    background = DarkBackground,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary
)

private val WhiteColorScheme = lightColorScheme(
    primary = WhiteAccentCyan,
    onPrimary = PureWhite,
    background = WhiteBackground,
    onBackground = WhiteText,
    surface = WhiteSurface,
    onSurface = WhiteText,
    surfaceVariant = WhiteSurface,
    onSurfaceVariant = WhiteTextSecondary
)

@Composable
fun H4nYKernelManagerTheme(
    themeMode: ThemeMode = ThemeMode.DEFAULT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()

    val colorScheme = when (themeMode) {
        ThemeMode.PURE_BLACK -> PureBlackColorScheme
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.WHITE -> WhiteColorScheme
        ThemeMode.SYSTEM -> {
            if (systemDark) DarkColorScheme
            else WhiteColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
