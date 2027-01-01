package com.h4ny.kernelmanager.ui.navigation

import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import com.h4ny.kernelmanager.ui.screens.LegalInformationScreen

internal const val LEGAL_ROUTE = "legal_information"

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
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None }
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

        composable(route = LEGAL_ROUTE) {
            LegalInformationScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = NavigationDestination.SETTINGS.route
        ) {
            SettingsScreen(
                themeMode = themeMode,
                isSaving = isSaving,
                error = error,
                onThemeSelected = onThemeSelected,
                onDismissError = onDismissError,
                onOpenLegalInformation = {
                    navController.navigate(LEGAL_ROUTE) {
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
