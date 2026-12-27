package com.h4ny.kernelmanager.ui.navigation

import androidx.annotation.DrawableRes
import com.h4ny.kernelmanager.R

@get:DrawableRes
val NavigationDestination.iconRes: Int
    get() = when (this) {
        NavigationDestination.DASHBOARD ->
            R.drawable.ic_nav_dashboard

        NavigationDestination.CPU ->
            R.drawable.ic_nav_cpu

        NavigationDestination.RAM ->
            R.drawable.ic_nav_ram

        NavigationDestination.BATTERY ->
            R.drawable.ic_nav_battery

        NavigationDestination.SETTINGS ->
            R.drawable.ic_nav_settings
    }
