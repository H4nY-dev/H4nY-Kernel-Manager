package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography
import com.h4ny.kernelmanager.ui.theme.h4nyColors
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.h4ny.kernelmanager.R
import java.text.NumberFormat
import kotlin.math.abs

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Theme-aware, read-only diagnostic history chart.
 * The caller supplies immutable measurement snapshots.
 *
 * No background monitoring, root access or kernel writes.
 */
@Composable
fun H4nYLineChart(
    title: String,
    points: List<H4nYChartPoint>,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    unit: String? = null,
    range: H4nYChartRange = H4nYChartRange.Automatic,
    variant: H4nYLineChartVariant =
        H4nYLineChartVariant.MEDIUM,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    showGrid: Boolean = true,
    showAxes: Boolean = true,
    showFill: Boolean = true,
    showStatistics: Boolean = true,
    showLatestPoint: Boolean = true,
    interactive: Boolean = true,
    emptyTitle: String = stringResource(R.string.chart_no_history),
    emptyDescription: String =
        stringResource(R.string.empty_monitoring)
) {
    val colors = MaterialTheme.colorScheme
    val semanticColors = MaterialTheme.h4nyColors

    val prepared = remember(points) {
        prepareChartPoints(points)
    }

    val statistics = remember(prepared) {
        calculateChartStatistics(prepared)
    }

    val bounds = remember(range, statistics) {
        resolveChartBounds(range, statistics)
    }

    var selectedTimestamp by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    val selectedIndex = if (interactive) {
        prepared.indexOfFirst {
            it.timestampMillis == selectedTimestamp
        }
    } else {
        -1
    }

    val activeIndex = if (selectedIndex >= 0) {
        selectedIndex
    } else {
        prepared.lastIndex
    }

    val activePoint = prepared.getOrNull(activeIndex)

    val validChart = statistics != null &&
        bounds != null &&
        bounds.isValid

    val displayedValue = formatChartValue(
        value = if (validChart) {
            activePoint?.value?.toDouble()
        } else {
            null
        },
        unit = unit
    )

    val outsideRange = activePoint?.value?.let { value ->
        bounds != null &&
            (value.toDouble() < bounds.minimum ||
                value.toDouble() > bounds.maximum)
    } ?: false

    val valueColor = when {
        !validChart || activePoint?.value == null ->
            semanticColors.unknown

        outsideRange ->
            semanticColors.warning

        else ->
            lineColor
    }

    val chartHeight = when (variant) {
        H4nYLineChartVariant.SMALL ->
            H4nYDimensions.ChartHeightSmall

        H4nYLineChartVariant.MEDIUM ->
            H4nYDimensions.ChartHeightMedium

        H4nYLineChartVariant.LARGE ->
            H4nYDimensions.ChartHeightLarge
    }

    val selectionLabel = if (selectedIndex >= 0) {
        relativeChartTime(
            timestamp = prepared[selectedIndex].timestampMillis,
            latest = prepared.last().timestampMillis
        )
    } else {
        stringResource(R.string.chart_latest_sample)
    }

    LaunchedEffect(prepared, interactive) {
        if (
            !interactive ||
            prepared.none {
                it.timestampMillis == selectedTimestamp
            }
        ) {
            selectedTimestamp = null
        }
    }

    H4nYcard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                H4nYDimensions.SpacingXSmall
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = H4nYTypography.CardTitle,
                    color = colors.onSurface
                )

                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = H4nYTypography.Caption,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Text(
                text = displayedValue,
                modifier = Modifier.weight(1f),
                style = H4nYTypography.MetricMedium,
                color = valueColor,
                textAlign = TextAlign.End
            )
        }

        if (!validChart) {
            val invalidRange =
                range is H4nYChartRange.Fixed && bounds == null

            H4nYEmptyState(
                type = if (invalidRange) {
                    H4nYEmptyStateType.ERROR
                } else {
                    H4nYEmptyStateType.NO_DATA
                },
                title = if (invalidRange) {
                    stringResource(R.string.chart_invalid_range)
                } else {
                    emptyTitle
                },
                description = if (invalidRange) {
                    stringResource(R.string.chart_invalid_range_description)
                } else {
                    emptyDescription
                }
            )
        } else {
            Text(
                text = selectionLabel,
                style = H4nYTypography.Caption,
                color = colors.onSurfaceVariant
            )

            if (outsideRange) {
                Text(
                    text = stringResource(R.string.chart_selected_outside),
                    style = H4nYTypography.Caption,
                    color = semanticColors.warning
                )
            }

            fun selectSampleAt(
                positionX: Float,
                width: Float,
                inset: Float
            ) {
                val plotWidth = width - 2f * inset

                if (plotWidth <= 0f || prepared.isEmpty()) {
                    return
                }

                val fraction = (
                    (positionX - inset) / plotWidth
                ).coerceIn(0f, 1f)

                val first = prepared.first().timestampMillis
                val last = prepared.last().timestampMillis

                val nearest = prepared.minByOrNull {
                    abs(
                        normalizeChartTime(
                            it.timestampMillis,
                            first,
                            last
                        ) - fraction
                    )
                }

                val timestamp = nearest?.timestampMillis

                if (selectedTimestamp != timestamp) {
                    selectedTimestamp = timestamp
                }
            }

            val selectionModifier = if (interactive) {
                Modifier.pointerInput(prepared) {
                    awaitEachGesture {
                        val down = awaitFirstDown(
                            requireUnconsumed = true
                        )

                        val touchSlop = viewConfiguration.touchSlop
                        val origin = down.position
                        val inset = 6.dp.toPx()
                        val width = size.width.toFloat()

                        var horizontalDrag = false

                        while (true) {
                            val event = awaitPointerEvent()

                            if (event.changes.count { it.pressed } > 1) {
                                break
                            }

                            val change = event.changes.firstOrNull {
                                it.id == down.id
                            } ?: break

                            if (change.isConsumed) {
                                break
                            }

                            val dx = change.position.x - origin.x
                            val dy = change.position.y - origin.y

                            if (!change.pressed) {
                                if (
                                    !horizontalDrag &&
                                    abs(dx) < touchSlop &&
                                    abs(dy) < touchSlop
                                ) {
                                    selectSampleAt(
                                        positionX = change.position.x,
                                        width = width,
                                        inset = inset
                                    )
                                    change.consume()
                                }

                                break
                            }

                            if (!horizontalDrag) {
                                if (
                                    abs(dx) < touchSlop &&
                                    abs(dy) < touchSlop
                                ) {
                                    continue
                                }

                                if (abs(dy) >= abs(dx)) {
                                    // Leave vertical scrolling to parent.
                                    break
                                }

                                horizontalDrag = true
                            }

                            selectSampleAt(
                                positionX = change.position.x,
                                width = width,
                                inset = inset
                            )

                            change.consume()
                        }
                    }
                }
            } else {
                Modifier
            }

            val validSamplesLabel = pluralStringResource(
                R.plurals.chart_valid_samples,
                statistics.sampleCount,
                statistics.sampleCount
            )

            val outsideRangeLabel =
                stringResource(R.string.chart_outside_range)

            val previousSampleLabel =
                stringResource(R.string.chart_previous_sample)

            val nextSampleLabel =
                stringResource(R.string.chart_next_sample)

            val latestSampleLabel =
                stringResource(R.string.chart_latest_sample)

            val accessibilityModifier = Modifier.semantics {
                stateDescription = buildString {
                    append(title)
                    append(", ")
                    append(selectionLabel)
                    append(", ")
                    append(displayedValue)
                    append(", ")
                    append(validSamplesLabel)

                    if (outsideRange) {
                        append(", ")
                        append(outsideRangeLabel)
                    }
                }

                if (interactive) {
                    customActions = buildList {
                        if (activeIndex > 0) {
                            add(
                                CustomAccessibilityAction(
                                    label = previousSampleLabel
                                ) {
                                    selectedTimestamp =
                                        prepared[activeIndex - 1]
                                            .timestampMillis
                                    true
                                }
                            )
                        }

                        if (activeIndex < prepared.lastIndex) {
                            add(
                                CustomAccessibilityAction(
                                    label = nextSampleLabel
                                ) {
                                    selectedTimestamp =
                                        prepared[activeIndex + 1]
                                            .timestampMillis
                                    true
                                }
                            )
                        }

                        if (selectedIndex >= 0) {
                            add(
                                CustomAccessibilityAction(
                                    label = latestSampleLabel
                                ) {
                                    selectedTimestamp = null
                                    true
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    H4nYDimensions.SpacingXXSmall
                )
            ) {
                if (showAxes) {
                    Layout(
                        modifier = Modifier
                            .height(chartHeight)
                            .widthIn(max = 80.dp),
                        content = {
                            for (index in 0..4) {
                                val value = bounds.maximum -
                                    (bounds.maximum - bounds.minimum) *
                                    index / 4.0

                                Text(
                                    text = formatChartValue(value, unit),
                                    style = H4nYTypography.Caption,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    ) { measurables, constraints ->
                        val labelConstraints = constraints.copy(
                            minWidth = 0,
                            minHeight = 0
                        )

                        val labels = measurables.map {
                            it.measure(labelConstraints)
                        }

                        val width = (
                            labels.maxOfOrNull { it.width } ?: 0
                        ).coerceIn(
                            constraints.minWidth,
                            constraints.maxWidth
                        )

                        val height = constraints.maxHeight
                        val inset = 6.dp.toPx()
                        val plotHeight =
                            (height - 2f * inset).coerceAtLeast(0f)

                        layout(width, height) {
                            labels.forEachIndexed { index, label ->
                                val centerY =
                                    inset + plotHeight * index / 4f

                                val y = kotlin.math.round(
                                    centerY - label.height / 2f
                                ).toInt()

                                label.placeRelative(
                                    x = width - label.width,
                                    y = y
                                )
                            }
                        }
                    }
                }

                H4nYChartCanvas(
                    points = prepared,
                    bounds = bounds,
                    modifier = Modifier
                        .weight(1f)
                        .then(selectionModifier)
                        .then(accessibilityModifier),
                    variant = variant,
                    lineColor = lineColor,
                    showGrid = showGrid,
                    showFill = showFill,
                    showLatestPoint = showLatestPoint,
                    selectedTimestampMillis =
                        prepared.getOrNull(selectedIndex)
                            ?.timestampMillis
                )
            }

            if (showAxes) {
                if (prepared.size == 1) {
                    Text(
                        text = stringResource(R.string.chart_latest),
                        modifier = Modifier.fillMaxWidth(),
                        style = H4nYTypography.Caption,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = relativeChartTime(
                                timestamp =
                                    prepared.first().timestampMillis,
                                latest =
                                    prepared.last().timestampMillis
                            ),
                            style = H4nYTypography.Caption,
                            color = colors.onSurfaceVariant
                        )

                        Text(
                            text = stringResource(R.string.chart_latest),
                            style = H4nYTypography.Caption,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }

            if (showStatistics) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        H4nYDimensions.SpacingXSmall
                    )
                ) {
                    ChartStatistic(
                        label = stringResource(R.string.chart_minimum),
                        value = statistics.minimum,
                        unit = unit,
                        modifier = Modifier.weight(1f)
                    )

                    ChartStatistic(
                        label = stringResource(R.string.chart_average),
                        value = statistics.average,
                        unit = unit,
                        modifier = Modifier.weight(1f)
                    )

                    ChartStatistic(
                        label = stringResource(R.string.chart_maximum),
                        value = statistics.maximum,
                        unit = unit,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartStatistic(
    label: String,
    value: Double,
    unit: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.semantics(
            mergeDescendants = true
        ) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = formatChartValue(value, unit),
            style = H4nYTypography.InfoValue,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun formatChartValue(
    value: Double?,
    unit: String?
): String {
    if (value == null || !value.isFinite()) {
        return stringResource(R.string.common_na)
    }

    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
    }
    val formatted = format.format(value)

    return if (unit.isNullOrBlank()) {
        formatted
    } else {
        "$formatted $unit"
    }
}

@Composable
private fun relativeChartTime(
    timestamp: Long,
    latest: Long
): String {
    val seconds = (
        (latest.toDouble() - timestamp.toDouble()) / 1000.0
    ).coerceAtLeast(0.0).toLong()

    return when {
        timestamp == latest -> stringResource(R.string.chart_latest)
        seconds == 0L -> stringResource(R.string.chart_time_subsecond)
        seconds < 60L -> stringResource(R.string.chart_time_seconds, seconds)
        seconds < 3600L ->
            stringResource(
                R.string.chart_time_minutes,
                seconds / 60,
                seconds % 60
            )
        else ->
            stringResource(
                R.string.chart_time_hours,
                seconds / 3600,
                (seconds % 3600) / 60
            )
    }
}
