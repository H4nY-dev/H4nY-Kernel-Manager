package com.h4ny.kernelmanager.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * Shared shape tokens for the H4nY design system.
 *
 * Corner dimensions are resolved from H4nYDimensions.
 * Shapes remain consistent across all application themes.
 */
object H4nYShapes {

    // Base corner radius scale

    val Small = RoundedCornerShape(
        H4nYDimensions.RadiusSmall
    )

    val Medium = RoundedCornerShape(
        H4nYDimensions.RadiusMedium
    )

    val Large = RoundedCornerShape(
        H4nYDimensions.RadiusLarge
    )

    val ExtraLarge = RoundedCornerShape(
        H4nYDimensions.RadiusXLarge
    )

    // Cards

    val Card = Large

    val FeaturedCard = ExtraLarge

    val MetricCard = Large

    val ProfileCard = Medium

    val SelectionCard = Medium

    // Interactive components

    val Button = Medium

    val StatusChip = RoundedCornerShape(50)

    // Diagnostic gauges

    val GaugeTrack = RoundedCornerShape(50)

    // Navigation

    val NavigationIndicator = RoundedCornerShape(50)

    // Circular components

    val Circle = CircleShape
}
