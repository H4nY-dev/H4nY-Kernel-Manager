package com.h4ny.kernelmanager.ui.components

import androidx.compose.ui.res.stringResource
import com.h4ny.kernelmanager.R
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import java.text.NumberFormat

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Visual sizes for circular diagnostic gauges.
 */
enum class H4nYCircularGaugeVariant {
    SMALL,
    MEDIUM,
    LARGE
}

/**
 * Theme-aware, read-only circular diagnostic gauge.
 *
 * Shares measurement normalization with H4nYLinearGauge.
 *
 * Missing measurements are never presented as zero.
 * Animation is disabled by default.
 *
 * No root access or kernel operations are performed.
 */
@Composable
fun H4nYCircularGauge(
    value: Float?,
    modifier: Modifier = Modifier,
    minimum: Float = 0f,
    maximum: Float = 100f,
    label: String? = null,
    unit: String? = null,
    valueText: String? = null,
    supportingText: String? = null,
    variant: H4nYCircularGaugeVariant =
        H4nYCircularGaugeVariant.MEDIUM,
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

    val diameter = when (variant) {
        H4nYCircularGaugeVariant.SMALL ->
            H4nYDimensions.CircularGaugeSmall

        H4nYCircularGaugeVariant.MEDIUM ->
            H4nYDimensions.CircularGaugeMedium

        H4nYCircularGaugeVariant.LARGE ->
            H4nYDimensions.CircularGaugeLarge
    }

    val strokeWidth = when (variant) {
        H4nYCircularGaugeVariant.SMALL ->
            H4nYDimensions.CircularGaugeStrokeSmall

        H4nYCircularGaugeVariant.MEDIUM ->
            H4nYDimensions.CircularGaugeStrokeMedium

        H4nYCircularGaugeVariant.LARGE ->
            H4nYDimensions.CircularGaugeStrokeLarge
    }

    val metricStyle = when (variant) {
        H4nYCircularGaugeVariant.SMALL ->
            H4nYTypography.MetricSmall

        H4nYCircularGaugeVariant.MEDIUM ->
            H4nYTypography.MetricMedium

        H4nYCircularGaugeVariant.LARGE ->
            H4nYTypography.MetricLarge
    }

    val customValue = valueText?.takeIf {
        it.isNotBlank()
    }

    val displayedValue = when {
        !available -> stringResource(R.string.common_na)

        customValue != null -> customValue

        else -> {
            val locale = LocalConfiguration.current.locales[0]
            val format = remember(locale) {
                NumberFormat.getNumberInstance(locale).apply {
                    maximumFractionDigits = 2
                    minimumFractionDigits = 0
                }
            }
            format.format(requireNotNull(value).toDouble())
        }
    }

    val displayedUnit = unit?.takeIf {
        available && customValue == null && it.isNotBlank()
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
            label = "H4nYCircularGauge"
        )

        animatedFraction.coerceIn(0f, 1f)
    } else {
        reading.fraction
    }

    val accessibilityValue = listOfNotNull(
        displayedValue,
        displayedUnit
    ).joinToString(" ")

    val accessibilityState = listOfNotNull(
        label?.takeIf { it.isNotBlank() },
        accessibilityValue,
        statusText
    ).joinToString(", ")

    Column(
        modifier = modifier.semantics(
            mergeDescendants = true
        ) {
            stateDescription = accessibilityState

            if (available) {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = reading.fraction,
                    range = 0f..1f
                )
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            H4nYDimensions.SpacingXSmall
        )
    ) {
        BoxWithConstraints(
            contentAlignment = Alignment.Center
        ) {
            val actualDiameter = minOf(
                diameter,
                maxWidth,
                maxHeight
            )

            val layoutScale =
                (actualDiameter / diameter)
                    .coerceIn(0f, 1f)

            val actualStroke =
                strokeWidth * layoutScale

            val adaptiveMetricStyle = metricStyle.copy(
                fontSize = metricStyle.fontSize * layoutScale,
                lineHeight = metricStyle.lineHeight * layoutScale
            )

            val adaptiveUnitStyle =
                H4nYTypography.MetricUnit.copy(
                    fontSize =
                        H4nYTypography.MetricUnit.fontSize *
                            layoutScale,
                    lineHeight =
                        H4nYTypography.MetricUnit.lineHeight *
                            layoutScale
                )

            val innerPadding =
                H4nYDimensions.SpacingXXSmall * layoutScale

            val density = LocalDensity.current
            val textMeasurer = rememberTextMeasurer()

            val innerDiameterPx = with(density) {
                (
                    actualDiameter -
                        actualStroke * 2f -
                        innerPadding * 2f
                    ).coerceAtLeast(0.dp).toPx()
            }

            val valueColor = if (
                reading.state == H4nYGaugeState.VALID
            ) {
                colors.onSurface
            } else {
                resolvedColor
            }

            fun fitsInside(
                valueStyle: TextStyle,
                unitStyle: TextStyle
            ): Boolean {
                val valueSize = textMeasurer.measure(
                    text = displayedValue,
                    style = valueStyle,
                    softWrap = false,
                    maxLines = 1
                ).size

                val unitSize = displayedUnit?.let {
                    textMeasurer.measure(
                        text = it,
                        style = unitStyle,
                        softWrap = false,
                        maxLines = 1
                    ).size
                }

                val width = maxOf(
                    valueSize.width,
                    unitSize?.width ?: 0
                ).toDouble()

                val height = (
                    valueSize.height +
                        (unitSize?.height ?: 0)
                    ).toDouble()

                val diagonal = kotlin.math.sqrt(
                    width * width + height * height
                )

                return diagonal <= innerDiameterPx
            }

            // Prefer the largest readable typography
            // that fits inside the available circle.
            val minimumMetricSize = 12.sp
            val minimumUnitSize = 8.sp

            val (resolvedMetricStyle, resolvedUnitStyle, showInside) =
                remember(
                    displayedValue, displayedUnit, adaptiveMetricStyle,
                    adaptiveUnitStyle, metricStyle, innerDiameterPx,
                    density, textMeasurer, showValue
                ) {
                    var resolvedMetricStyle = adaptiveMetricStyle
                    var resolvedUnitStyle = adaptiveUnitStyle
                    var showInside = false

                    if (showValue && innerDiameterPx > 0f) {
                        val metricBase = maxOf(
                            adaptiveMetricStyle.fontSize.value,
                            minimumMetricSize.value
                        )

                        val unitBase = maxOf(
                            adaptiveUnitStyle.fontSize.value,
                            minimumUnitSize.value
                        )

                        // Preserve larger system text preferences.
                        // Use the external layout if text cannot fit.
                        val minimumStep = if (
                            density.fontScale > 1.3f
                        ) {
                            100
                        } else {
                            0
                        }

                        for (step in 100 downTo minimumStep) {
                            val scale = step / 100f

                            val metricSize = maxOf(
                                metricBase * scale,
                                minimumMetricSize.value
                            ).sp

                            val unitSize = maxOf(
                                unitBase * scale,
                                minimumUnitSize.value
                            ).sp

                            val candidateMetricStyle =
                                metricStyle.copy(
                                    fontSize = metricSize,
                                    lineHeight = metricSize * (
                                        metricStyle.lineHeight.value /
                                            metricStyle.fontSize.value
                                        )
                                )

                            val candidateUnitStyle =
                                H4nYTypography.MetricUnit.copy(
                                    fontSize = unitSize,
                                    lineHeight = unitSize * (
                                        H4nYTypography.MetricUnit
                                            .lineHeight.value /
                                            H4nYTypography.MetricUnit
                                                .fontSize.value
                                        )
                                )

                            if (
                                fitsInside(
                                    candidateMetricStyle,
                                    candidateUnitStyle
                                )
                            ) {
                                resolvedMetricStyle =
                                    candidateMetricStyle

                                resolvedUnitStyle =
                                    candidateUnitStyle

                                showInside = true
                                break
                            }

                            if (
                                metricSize == minimumMetricSize &&
                                (
                                    displayedUnit == null ||
                                        unitSize == minimumUnitSize
                                    )
                            ) {
                                break
                            }
                        }
                    }
                    Triple(resolvedMetricStyle, resolvedUnitStyle, showInside)
                }

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                Box(
                    modifier = Modifier.size(actualDiameter),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val stroke = actualStroke.toPx()
                        val radius =
                            (size.minDimension - stroke) / 2f

                        if (radius > 0f && stroke > 0f) {
                            drawCircle(
                                color = trackColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = stroke)
                            )

                            if (available && fraction > 0f) {
                                if (fraction >= 1f) {
                                    drawCircle(
                                        color = resolvedColor,
                                        radius = radius,
                                        center = center,
                                        style = Stroke(width = stroke)
                                    )
                                } else {
                                    val arcSize = radius * 2f

                                    drawArc(
                                        color = resolvedColor,
                                        startAngle = -90f,
                                        sweepAngle = fraction * 360f,
                                        useCenter = false,
                                        topLeft = Offset(
                                            x = center.x - radius,
                                            y = center.y - radius
                                        ),
                                        size = Size(
                                            width = arcSize,
                                            height = arcSize
                                        ),
                                        style = Stroke(
                                            width = stroke,
                                            cap = StrokeCap.Round
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (showInside) {
                        Column(
                            modifier = Modifier
                                .widthIn(
                                    max = (
                                        actualDiameter -
                                            actualStroke * 2f
                                        ).coerceAtLeast(0.dp)
                                )
                                .padding(
                                    horizontal = innerPadding
                                ),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = displayedValue,
                                style = resolvedMetricStyle,
                                color = valueColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false
                            )

                            if (displayedUnit != null) {
                                Text(
                                    text = displayedUnit,
                                    style = resolvedUnitStyle,
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                if (showValue && !showInside) {
                    Text(
                        text = displayedValue,
                        style = H4nYTypography.MetricSmall,
                        color = valueColor,
                        textAlign = TextAlign.Center
                    )

                    if (displayedUnit != null) {
                        Text(
                            text = displayedUnit,
                            style = H4nYTypography.MetricUnit,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = H4nYTypography.CardTitle,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            )
        }

        if (statusText != null) {
            Text(
                text = statusText,
                style = H4nYTypography.Caption,
                color = resolvedColor,
                textAlign = TextAlign.Center
            )
        }

        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
