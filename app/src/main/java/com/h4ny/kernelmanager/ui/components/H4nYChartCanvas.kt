package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.h4nyColors

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Native Compose Canvas renderer for diagnostic history.
 *
 * No data collection, background tasks or root operations.
 */
@Composable
internal fun H4nYChartCanvas(
    points: List<H4nYChartPoint>,
    bounds: H4nYChartBounds,
    modifier: Modifier = Modifier,
    variant: H4nYLineChartVariant =
        H4nYLineChartVariant.MEDIUM,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    gridColor: Color = MaterialTheme.h4nyColors.chartGrid,
    showGrid: Boolean = true,
    showFill: Boolean = true,
    showLatestPoint: Boolean = true,
    selectedTimestampMillis: Long? = null
) {
    val selectionColor =
        MaterialTheme.colorScheme.onSurfaceVariant

    val surfaceColor =
        MaterialTheme.colorScheme.surface

    val chartHeight = when (variant) {
        H4nYLineChartVariant.SMALL ->
            H4nYDimensions.ChartHeightSmall

        H4nYLineChartVariant.MEDIUM ->
            H4nYDimensions.ChartHeightMedium

        H4nYLineChartVariant.LARGE ->
            H4nYDimensions.ChartHeightLarge
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight)
            .drawWithCache {
                if (
                    points.isEmpty() ||
                    !bounds.isValid ||
                    size.width <= 0f ||
                    size.height <= 0f
                ) {
                    return@drawWithCache onDrawBehind {}
                }

                val strokeWidth =
                    H4nYDimensions.ChartStrokeWidth.toPx()

                val inset = 6.dp.toPx()
                val left = inset
                val top = inset
                val right = size.width - inset
                val bottom = size.height - inset

                val plotWidth = right - left
                val plotHeight = bottom - top

                if (plotWidth <= 0f || plotHeight <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }

                val firstTime = points.first().timestampMillis
                val lastTime = points.last().timestampMillis

                fun pointOffset(point: H4nYChartPoint): Offset? {
                    val fraction = normalizeChartValue(
                        value = point.value,
                        bounds = bounds
                    ) ?: return null

                    val timeFraction = normalizeChartTime(
                        timestampMillis = point.timestampMillis,
                        firstTimestampMillis = firstTime,
                        lastTimestampMillis = lastTime
                    )

                    return Offset(
                        x = left + timeFraction * plotWidth,
                        y = bottom - fraction * plotHeight
                    )
                }

                val dashEffect = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(
                        3.dp.toPx(),
                        4.dp.toPx()
                    )
                )

                val lineStroke = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )

                val selectionStroke = Stroke(
                    width = strokeWidth
                )

                val gridStrokeWidth = 1.dp.toPx()
                val pointRadius = 3.dp.toPx()
                val selectionRadius = 5.dp.toPx()

                val fillBrush = if (showFill) {
                    Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.24f),
                            lineColor.copy(alpha = 0.02f)
                        ),
                        startY = top,
                        endY = bottom
                    )
                } else {
                    null
                }

                val segments = mutableListOf<List<Offset>>()
                var segment = mutableListOf<Offset>()

                for (point in points) {
                    val offset = pointOffset(point)

                    if (offset == null) {
                        if (segment.isNotEmpty()) {
                            segments.add(segment)
                            segment = mutableListOf()
                        }
                    } else {
                        segment.add(offset)
                    }
                }

                if (segment.isNotEmpty()) {
                    segments.add(segment)
                }

                val geometry = segments.map { line ->
                    if (line.size == 1) {
                        CachedChartSegment(
                            point = line.first()
                        )
                    } else {
                        val linePath = Path().apply {
                            moveTo(
                                line.first().x,
                                line.first().y
                            )

                            for (index in 1 until line.size) {
                                lineTo(
                                    line[index].x,
                                    line[index].y
                                )
                            }
                        }

                        val fillPath = if (showFill) {
                            Path().apply {
                                moveTo(line.first().x, bottom)
                                lineTo(
                                    line.first().x,
                                    line.first().y
                                )

                                for (index in 1 until line.size) {
                                    lineTo(
                                        line[index].x,
                                        line[index].y
                                    )
                                }

                                lineTo(line.last().x, bottom)
                                close()
                            }
                        } else {
                            null
                        }

                        CachedChartSegment(
                            linePath = linePath,
                            fillPath = fillPath
                        )
                    }
                }

                val latestOffset = if (showLatestPoint) {
                    pointOffset(points.last())
                } else {
                    null
                }

                val selected = points.firstOrNull {
                    it.timestampMillis == selectedTimestampMillis
                }

                val selectedOffset = selected?.let {
                    pointOffset(it)
                }

                val selectedX = selected?.let {
                    left + normalizeChartTime(
                        timestampMillis = it.timestampMillis,
                        firstTimestampMillis = firstTime,
                        lastTimestampMillis = lastTime
                    ) * plotWidth
                }

                onDrawBehind {
                    if (showGrid) {
                        for (index in 0..4) {
                            val y =
                                top + plotHeight * index / 4f

                            drawLine(
                                color = gridColor,
                                start = Offset(left, y),
                                end = Offset(right, y),
                                strokeWidth = gridStrokeWidth,
                                pathEffect = dashEffect
                            )
                        }
                    }

                    clipRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height
                    ) {
                        for (item in geometry) {
                            item.point?.let { point ->
                                drawCircle(
                                    color = lineColor,
                                    radius = pointRadius,
                                    center = point
                                )
                            }

                            if (
                                item.fillPath != null &&
                                fillBrush != null
                            ) {
                                drawPath(
                                    path = item.fillPath,
                                    brush = fillBrush
                                )
                            }

                            item.linePath?.let { path ->
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = lineStroke
                                )
                            }
                        }

                        latestOffset?.let { offset ->
                            drawCircle(
                                color = lineColor,
                                radius = pointRadius,
                                center = offset
                            )
                        }

                        selectedX?.let { x ->
                            drawLine(
                                color = selectionColor,
                                start = Offset(x, top),
                                end = Offset(x, bottom),
                                strokeWidth = gridStrokeWidth,
                                pathEffect = dashEffect
                            )
                        }

                        selectedOffset?.let { offset ->
                            drawCircle(
                                color = surfaceColor,
                                radius = selectionRadius,
                                center = offset
                            )

                            drawCircle(
                                color = lineColor,
                                radius = selectionRadius,
                                center = offset,
                                style = selectionStroke
                            )
                        }
                    }
                }
            }
    )
}

private data class CachedChartSegment(
    val point: Offset? = null,
    val linePath: Path? = null,
    val fillPath: Path? = null
)
