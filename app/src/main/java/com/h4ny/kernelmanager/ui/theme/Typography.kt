package com.h4ny.kernelmanager.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Shared typography tokens for the H4nY design system.
 *
 * Uses the Android system font and scalable pixels.
 * Text colors are resolved by individual components.
 */
object H4nYTypography {

    private val BaseStyle = TextStyle(
        fontFamily = FontFamily.Default
    )

    private val NumericStyle = BaseStyle.copy(
        fontFeatureSettings = "tnum"
    )

    // Screen and section headings

    val ScreenTitle = BaseStyle.copy(
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold
    )

    val SectionTitle = BaseStyle.copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    )

    val CardTitle = BaseStyle.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    )

    // Diagnostic metrics

    val MetricLarge = NumericStyle.copy(
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold
    )

    val MetricMedium = NumericStyle.copy(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold
    )

    val MetricSmall = NumericStyle.copy(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium
    )

    val MetricUnit = BaseStyle.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )

    // Information and descriptions

    val Body = BaseStyle.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    )

    val InfoLabel = Body

    val InfoValue = NumericStyle.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    )

    val Status = BaseStyle.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )

    val Caption = BaseStyle.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    )

    // Bottom navigation

    val NavigationLabel = BaseStyle.copy(
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    )

    val NavigationLabelSelected = NavigationLabel.copy(
        fontWeight = FontWeight.SemiBold
    )
}
