package com.h4ny.kernelmanager.ui.navigation

import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.h4ny.kernelmanager.data.monitoring.MonitoringTarget
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.ui.components.H4nYBottomNavigationBar

@Composable
fun H4nYAppScaffold(
    diagnosticViewModel: DiagnosticViewModel,
    themeMode: ThemeMode,
    isSaving: Boolean,
    error: String?,
    onThemeSelected: (ThemeMode) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val backStackEntry by
        navController.currentBackStackEntryAsState()

    val isLegalScreen =
        backStackEntry?.destination?.route == LEGAL_ROUTE

    val selectedDestination =
        if (isLegalScreen) {
            NavigationDestination.SETTINGS
        } else {
            NavigationDestination.fromRoute(
                backStackEntry?.destination?.route
            ) ?: NavigationDestination.DEFAULT
        }

    LaunchedEffect(selectedDestination) {
        diagnosticViewModel.setMonitoringTarget(
            when (selectedDestination) {
                NavigationDestination.DASHBOARD ->
                    MonitoringTarget.DASHBOARD

                NavigationDestination.CPU ->
                    MonitoringTarget.CPU

                NavigationDestination.RAM ->
                    MonitoringTarget.RAM

                NavigationDestination.BATTERY ->
                    MonitoringTarget.BATTERY

                NavigationDestination.SETTINGS ->
                    MonitoringTarget.SETTINGS
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!isLegalScreen) {
                H4nYBottomNavigationBar(
                    selectedDestination = selectedDestination,
                    onDestinationSelected = { destination ->
                        if (destination != selectedDestination) {
                            navController.navigate(destination.route) {
                                popUpTo(
                                    navController.graph
                                        .findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        H4nYNavHost(
            diagnosticViewModel = diagnosticViewModel,
            navController = navController,
            themeMode = themeMode,
            isSaving = isSaving,
            error = error,
            onThemeSelected = onThemeSelected,
            onDismissError = onDismissError,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}
