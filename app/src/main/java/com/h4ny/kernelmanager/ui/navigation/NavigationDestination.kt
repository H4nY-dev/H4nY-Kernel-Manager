package com.h4ny.kernelmanager.ui.navigation

enum class NavigationDestination(
    val route: String,
    val title: String
) {
    DASHBOARD(
        route = "dashboard",
        title = "Dashboard"
    ),
    CPU(
        route = "cpu",
        title = "CPU"
    ),
    RAM(
        route = "ram",
        title = "RAM"
    ),
    BATTERY(
        route = "battery",
        title = "Battery"
    ),
    SETTINGS(
        route = "settings",
        title = "Settings"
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
