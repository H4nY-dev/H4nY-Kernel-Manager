package com.h4ny.kernelmanager.ui.theme

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.h4ny.kernelmanager.data.model.ThemeMode

@Composable
fun ApplySystemBars(
    activity: ComponentActivity,
    themeMode: ThemeMode
) {
    val systemDark = isSystemInDarkTheme()

    val darkTheme = when (themeMode) {
        ThemeMode.PURE_BLACK -> true
        ThemeMode.DARK -> true
        ThemeMode.WHITE -> false
        ThemeMode.SYSTEM -> systemDark
    }

    LaunchedEffect(activity, darkTheme) {
        val style = if (darkTheme) {
            SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        } else {
            SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.BLACK
            )
        }

        activity.enableEdgeToEdge(
            statusBarStyle = style,
            navigationBarStyle = style
        )
    }
}
