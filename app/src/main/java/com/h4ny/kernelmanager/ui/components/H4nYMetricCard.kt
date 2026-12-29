package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import com.h4ny.kernelmanager.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYShapes
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import java.text.NumberFormat

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Visual variants for diagnostic metric cards.
 */
enum class H4nYMetricCardVariant {
    COMPACT,
    STANDARD,
    FEATURED
}

/**
 * Read-only metric value supplied by the caller.
 */
@Immutable
sealed interface H4nYMetricValue {

    data class Numeric(
        val value: Double
    ) : H4nYMetricValue

    data class Textual(
        val value: String
    ) : H4nYMetricValue

    data object Unavailable : H4nYMetricValue
}

/**
 * Optional progress range for numeric measurements.
 */
@Immutable
data class H4nYMetricProgress(
    val minimum: Float = 0f,
    val maximum: Float = 100f,
    val animate: Boolean = false
)

/**
 * Theme-aware, reusable diagnostic metric card.
 *
 * Supports numeric and textual measurements.
 * Missing values are never represented as zero.
 *
 * No root access, monitoring or kernel operations
 * are performed by this component.
 */
@Composable
fun H4nYMetricCard(
    label: String,
    value: H4nYMetricValue,
    modifier: Modifier = Modifier,
    unit: String? = null,
    supportingText: String? = null,
    @DrawableRes iconRes: Int? = null,
    variant: H4nYMetricCardVariant =
        H4nYMetricCardVariant.STANDARD,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    progress: H4nYMetricProgress? = null
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val formattedValue = when (value) {
        is H4nYMetricValue.Numeric -> {
            if (value.value.isFinite()) {
                formatMetricNumber(value.value)
            } else {
                null
            }
        }

        is H4nYMetricValue.Textual ->
            value.value.takeIf { it.isNotBlank() }

        H4nYMetricValue.Unavailable -> null
    }

    val available = formattedValue != null

    val displayedValue = if (available) {
        listOfNotNull(
            formattedValue,
            unit?.takeIf { it.isNotBlank() }
        ).joinToString(" ")
    } else {
        stringResource(R.string.common_na)
    }

    val resolvedAccent = if (available) {
        accentColor
    } else {
        semanticColors.unknown
    }

    val metricStyle = when (variant) {
        H4nYMetricCardVariant.COMPACT ->
            H4nYTypography.MetricSmall

        H4nYMetricCardVariant.STANDARD ->
            H4nYTypography.MetricMedium

        H4nYMetricCardVariant.FEATURED ->
            H4nYTypography.MetricLarge
    }

    val cardPadding = when (variant) {
        H4nYMetricCardVariant.COMPACT ->
            H4nYDimensions.SpacingSmall

        H4nYMetricCardVariant.STANDARD ->
            H4nYDimensions.CardPadding

        H4nYMetricCardVariant.FEATURED ->
            H4nYDimensions.SpacingLarge
    }

    val iconSize = when (variant) {
        H4nYMetricCardVariant.COMPACT ->
            H4nYDimensions.IconSmall

        H4nYMetricCardVariant.STANDARD ->
            H4nYDimensions.IconMedium

        H4nYMetricCardVariant.FEATURED ->
            H4nYDimensions.IconLarge
    }

    val shape = if (
        variant == H4nYMetricCardVariant.FEATURED
    ) {
        H4nYShapes.FeaturedCard
    } else {
        H4nYShapes.MetricCard
    }

    H4nYcard(
        modifier = modifier.semantics(
            mergeDescendants = true
        ) {},
        shape = shape,
        contentPadding = cardPadding,
        contentSpacing = H4nYDimensions.SpacingXSmall
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize),
                    tint = resolvedAccent
                )
            }

            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant
            )
        }

        if (
            available &&
            value is H4nYMetricValue.Numeric
        ) {
            AdaptiveNumericMetric(
                value = requireNotNull(formattedValue),
                unit = unit?.takeIf { it.isNotBlank() },
                metricStyle = metricStyle,
                valueColor = valueColor,
                unitColor = colors.onSurfaceVariant
            )
        } else {
            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    if (available) {
                        append(requireNotNull(formattedValue))

                        if (!unit.isNullOrBlank()) {
                            append(" ")

                            pushStyle(
                                H4nYTypography.MetricUnit
                                    .toSpanStyle()
                                    .copy(
                                        color = colors.onSurfaceVariant
                                    )
                            )

                            append(unit)
                            pop()
                        }
                    } else {
                        append(displayedValue)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                style = metricStyle,
                color = if (available) {
                    valueColor
                } else {
                    semanticColors.unknown
                },
                softWrap = true
            )
        }

        if (
            progress != null &&
            value !is H4nYMetricValue.Textual
        ) {
            val numericValue =
                (value as? H4nYMetricValue.Numeric)
                    ?.value
                    ?.toFloat()
                    ?.takeIf { it.isFinite() }

            H4nYLinearGauge(
                value = numericValue,
                minimum = progress.minimum,
                maximum = progress.maximum,
                variant = if (
                    variant == H4nYMetricCardVariant.FEATURED
                ) {
                    H4nYLinearGaugeVariant.LARGE
                } else {
                    H4nYLinearGaugeVariant.STANDARD
                },
                indicatorColor = accentColor,
                animate = progress.animate,
                showValue = false
            )
        } else if (!available) {
            Text(
                text = stringResource(R.string.common_not_available),
                style = H4nYTypography.Caption,
                color = semanticColors.unknown
            )
        }

        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant
            )
        }
    }
}

/**
 * Preserves numeric measurements as a single readable line.
 *
 * Layout priority:
 * 1. Original value and unit on one line.
 * 2. Original value with a separate unit.
 * 3. Reduced numeric typography within readable limits.
 * 4. Horizontal scrolling for exceptionally long values.
 *
 * Android font scaling remains active.
 */
@Composable
private fun AdaptiveNumericMetric(
    value: String,
    unit: String?,
    metricStyle: TextStyle,
    valueColor: Color,
    unitColor: Color
) {
    val textMeasurer = rememberTextMeasurer()
    val fontScale = LocalDensity.current.fontScale

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val availableWidth = constraints.maxWidth

        val unitStyle = H4nYTypography.MetricUnit

        val inlineText = buildAnnotatedString {
            append(value)

            if (unit != null) {
                append(" ")

                pushStyle(
                    unitStyle.toSpanStyle().copy(
                        color = unitColor
                    )
                )

                append(unit)
                pop()
            }
        }

        fun fits(
            text: AnnotatedString,
            style: TextStyle
        ): Boolean {
            val result = textMeasurer.measure(
                text = text,
                style = style,
                softWrap = false,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                constraints = Constraints(
                    maxWidth = availableWidth
                )
            )

            return !result.hasVisualOverflow
        }

        val inlineFits = fits(
            inlineText,
            metricStyle
        )

        if (inlineFits) {
            Text(
                text = inlineText,
                modifier = Modifier.fillMaxWidth(),
                style = metricStyle,
                color = valueColor,
                softWrap = false,
                maxLines = 1
            )
        } else {
            val numericText = AnnotatedString(value)

            val originalSize = metricStyle.fontSize.value
            val minimumSize = if (fontScale > 1.3f) {
                originalSize
            } else {
                minOf(originalSize, 12f)
            }

            var selectedStyle = metricStyle

            var valueFits = fits(
                numericText,
                selectedStyle
            )

            var candidateSize = originalSize

            while (
                !valueFits &&
                candidateSize > minimumSize
            ) {
                candidateSize = (
                    candidateSize - 0.5f
                ).coerceAtLeast(minimumSize)

                val ratio = candidateSize / originalSize

                selectedStyle = metricStyle.copy(
                    fontSize = candidateSize.sp,
                    lineHeight = (
                        metricStyle.lineHeight.value * ratio
                    ).sp
                )

                valueFits = fits(
                    numericText,
                    selectedStyle
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                val valueModifier = if (valueFits) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(
                            rememberScrollState()
                        )
                }

                Text(
                    text = value,
                    modifier = valueModifier,
                    style = selectedStyle,
                    color = valueColor,
                    softWrap = false,
                    maxLines = 1
                )

                if (unit != null) {
                    Text(
                        text = unit,
                        style = unitStyle,
                        color = unitColor
                    )
                }
            }
        }
    }
}

@Composable
private fun formatMetricNumber(
    value: Double
): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
    }
    return format.format(value)
}
