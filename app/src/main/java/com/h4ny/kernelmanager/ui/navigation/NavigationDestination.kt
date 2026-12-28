package com.h4ny.kernelmanager.ui.navigation

import com.h4ny.kernelmanager.R

enum class NavigationDestination(
    val route: String,
    val titleRes: Int
) {
    DASHBOARD(
        route = "dashboard",
        titleRes = R.string.nav_dashboard
    ),
    CPU(
        route = "cpu",
        titleRes = R.string.nav_cpu
    ),
    RAM(
        route = "ram",
        titleRes = R.string.nav_ram
    ),
    BATTERY(
        route = "battery",
        titleRes = R.string.nav_battery
    ),
    SETTINGS(
        route = "settings",
        titleRes = R.string.nav_settings
    );

    companion object {
        val DEFAULT = DASHBOARD

        val bottomBarDestinations = listOf(
            DASHBOARD,
            CPU,
            RAM,
            BATTERY,
            SETTINGS
        )

        fun fromRoute(
            route: String?
        ): NavigationDestination? {
            return entries.firstOrNull {
                it.route == route
            }
        }
    }
}
