package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import com.h4ny.kernelmanager.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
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
 * Visual sizes for linear diagnostic gauges.
 */
enum class H4nYLinearGaugeVariant {
    STANDARD,
    LARGE
}

/**
 * Normalized measurement states.
 */
internal enum class H4nYGaugeState {
    VALID,
    BELOW_MINIMUM,
    ABOVE_MAXIMUM,
    UNAVAILABLE
}

internal data class H4nYGaugeReading(
    val fraction: Float,
    val state: H4nYGaugeState
)

/**
 * Normalizes a measurement without hiding its original value.
 *
 * Double arithmetic avoids overflow when subtracting
 * finite Float endpoints.
 */
internal fun normalizeGaugeValue(
    value: Float?,
    minimum: Float,
    maximum: Float
): H4nYGaugeReading {
    if (
        value == null ||
        !value.isFinite() ||
        !minimum.isFinite() ||
        !maximum.isFinite() ||
        maximum <= minimum
    ) {
        return H4nYGaugeReading(
            fraction = 0f,
            state = H4nYGaugeState.UNAVAILABLE
        )
    }

    val state = when {
        value < minimum ->
            H4nYGaugeState.BELOW_MINIMUM

        value > maximum ->
            H4nYGaugeState.ABOVE_MAXIMUM

        else ->
            H4nYGaugeState.VALID
    }

    val fraction = (
        (value.toDouble() - minimum.toDouble()) /
            (maximum.toDouble() - minimum.toDouble())
        ).coerceIn(0.0, 1.0).toFloat()

    return H4nYGaugeReading(
        fraction = fraction,
        state = state
    )
}

/**
 * Theme-aware, read-only linear diagnostic gauge.
 *
 * Values and ranges are supplied by the caller.
 * Missing measurements are never presented as zero.
 *
 * Animation is disabled by default.
 * No root access or kernel operations are performed.
 */
@Composable
fun H4nYLinearGauge(
    value: Float?,
    modifier: Modifier = Modifier,
    minimum: Float = 0f,
    maximum: Float = 100f,
    label: String? = null,
    unit: String? = null,
    valueText: String? = null,
    supportingText: String? = null,
    variant: H4nYLinearGaugeVariant =
        H4nYLinearGaugeVariant.STANDARD,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.h4nyColors.gaugeTrack,
    animate: Boolean = false,
    showValue: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val reading = normalizeGaugeValue(
        value = value,
        minimum = minimum,
        maximum = maximum
    )

    val available =
        reading.state != H4nYGaugeState.UNAVAILABLE

    val resolvedColor = when (reading.state) {
        H4nYGaugeState.VALID ->
            indicatorColor

        H4nYGaugeState.BELOW_MINIMUM,
        H4nYGaugeState.ABOVE_MAXIMUM ->
            semanticColors.warning

        H4nYGaugeState.UNAVAILABLE ->
            semanticColors.unknown
    }

    val height = when (variant) {
        H4nYLinearGaugeVariant.STANDARD ->
            H4nYDimensions.LinearGaugeHeight

        H4nYLinearGaugeVariant.LARGE ->
            H4nYDimensions.LinearGaugeLargeHeight
    }

    val displayedValue = if (!available) {
        stringResource(R.string.common_na)
    } else {
        valueText?.takeIf { it.isNotBlank() }
            ?: formatGaugeValue(
                value = requireNotNull(value),
                unit = unit
            )
    }

    val statusText = when (reading.state) {
        H4nYGaugeState.VALID -> null

        H4nYGaugeState.BELOW_MINIMUM ->
            stringResource(R.string.gauge_below_minimum)

        H4nYGaugeState.ABOVE_MAXIMUM ->
            stringResource(R.string.gauge_above_maximum)

        H4nYGaugeState.UNAVAILABLE ->
            stringResource(R.string.gauge_measurement_missing)
    }

    val fraction = if (animate && available) {
        val animatedFraction by animateFloatAsState(
            targetValue = reading.fraction,
            animationSpec = tween(durationMillis = 200),
            label = "H4nYLinearGauge"
        )

        animatedFraction.coerceIn(0f, 1f)
    } else {
        reading.fraction
    }

    val accessibilityState = listOfNotNull(
        label?.takeIf { it.isNotBlank() },
        displayedValue,
        statusText
    ).joinToString(", ")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                stateDescription = accessibilityState

                if (available) {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = reading.fraction,
                        range = 0f..1f
                    )
                }
            },
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        if (!label.isNullOrBlank() || showValue) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingSmall
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!label.isNullOrBlank()) {
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        style = H4nYTypography.InfoLabel,
                        color = colors.onSurface
                    )
                }

                if (showValue) {
                    Text(
                        text = displayedValue,
                        modifier = if (label.isNullOrBlank()) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier.weight(1f)
                        },
                        style = H4nYTypography.InfoValue,
                        color = resolvedColor,
                        textAlign = TextAlign.End
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(H4nYShapes.GaugeTrack)
                .background(trackColor)
        ) {
            if (available && fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(
                            color = resolvedColor,
                            shape = H4nYShapes.GaugeTrack
                        )
                )
            }
        }

        if (statusText != null) {
            Text(
                text = statusText,
                style = H4nYTypography.Caption,
                color = resolvedColor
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

@Composable
private fun formatGaugeValue(
    value: Float,
    unit: String?
): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
    }
    val formatted = format.format(value.toDouble())

    return if (unit.isNullOrBlank()) {
        formatted
    } else {
        "$formatted $unit"
    }
}
