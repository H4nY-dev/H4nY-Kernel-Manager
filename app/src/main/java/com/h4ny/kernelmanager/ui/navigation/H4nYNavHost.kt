package com.h4ny.kernelmanager.ui.navigation

import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.ui.screens.DashboardScreen
import com.h4ny.kernelmanager.ui.screens.CpuScreen
import com.h4ny.kernelmanager.ui.screens.RamScreen
import com.h4ny.kernelmanager.ui.screens.BatteryScreen
import com.h4ny.kernelmanager.ui.screens.SettingsScreen

@Composable
fun H4nYNavHost(
    diagnosticViewModel: DiagnosticViewModel,
    navController: NavHostController,
    themeMode: ThemeMode,
    isSaving: Boolean,
    error: String?,
    onThemeSelected: (ThemeMode) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavigationDestination.DEFAULT.route,
        modifier = modifier
    ) {
        composable(
            route = NavigationDestination.DASHBOARD.route
        ) {
            DashboardScreen(diagnosticViewModel = diagnosticViewModel)
        }

        composable(
            route = NavigationDestination.CPU.route
        ) {
            CpuScreen(diagnosticViewModel = diagnosticViewModel)
        }

        composable(
            route = NavigationDestination.RAM.route
        ) {
            RamScreen(diagnosticViewModel = diagnosticViewModel)
        }

        composable(
            route = NavigationDestination.BATTERY.route
        ) {
            BatteryScreen(diagnosticViewModel = diagnosticViewModel)
        }

        composable(
            route = NavigationDestination.SETTINGS.route
        ) {
            SettingsScreen(
                themeMode = themeMode,
                isSaving = isSaving,
                error = error,
                onThemeSelected = onThemeSelected,
                onDismissError = onDismissError
            )
        }
    }
}
