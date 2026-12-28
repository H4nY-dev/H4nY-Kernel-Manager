package com.h4ny.kernelmanager.ui.components

import androidx.compose.runtime.Immutable
import kotlin.math.abs

/**
 * H4nY Design System
 *
 * Developer: H4nY_dev
 *
 * Read-only data model for historical diagnostic charts.
 * No monitoring, root access or kernel operations.
 */

enum class H4nYLineChartVariant {
    SMALL,
    MEDIUM,
    LARGE
}

/**
 * Timestamp in milliseconds.
 *
 * Null and non-finite values represent missing measurements.
 * Missing measurements must not be interpreted as zero.
 */
@Immutable
data class H4nYChartPoint(
    val timestampMillis: Long,
    val value: Float?
)

@Immutable
sealed interface H4nYChartRange {

    data object Automatic : H4nYChartRange

    @Immutable
    data class Fixed(
        val minimum: Float,
        val maximum: Float
    ) : H4nYChartRange
}

@Immutable
data class H4nYChartBounds(
    val minimum: Double,
    val maximum: Double
) {
    val isValid: Boolean
        get() = minimum.isFinite() &&
            maximum.isFinite() &&
            maximum > minimum
}

@Immutable
data class H4nYChartStatistics(
    val minimum: Double,
    val average: Double,
    val maximum: Double,
    val sampleCount: Int
)

/**
 * Limits the number of samples rendered by one chart.
 *
 * This is a presentation limit, not a monitoring
 * or persistent history storage policy.
 */
internal const val H4NY_CHART_MAX_POINTS = 600

/**
 * Sorts samples chronologically.
 *
 * Duplicate timestamps retain the last supplied sample.
 * Invalid measurements remain explicit gaps.
 */
internal fun prepareChartPoints(
    points: List<H4nYChartPoint>
): List<H4nYChartPoint> {
    return points
        .associateBy { it.timestampMillis }
        .values
        .sortedBy { it.timestampMillis }
        .takeLast(H4NY_CHART_MAX_POINTS)
        .map { point ->
            point.copy(
                value = point.value?.takeIf {
                    it.isFinite()
                }
            )
        }
}

/**
 * Statistics exclude unavailable measurements.
 *
 * Average represents the arithmetic mean of valid samples,
 * not a time-weighted average.
 */
internal fun calculateChartStatistics(
    points: List<H4nYChartPoint>
): H4nYChartStatistics? {

    var minimum = Double.POSITIVE_INFINITY
    var maximum = Double.NEGATIVE_INFINITY
    var sum = 0.0
    var count = 0

    for (point in points) {
        val value = point.value
            ?.takeIf { it.isFinite() }
            ?.toDouble()
            ?: continue

        minimum = minOf(minimum, value)
        maximum = maxOf(maximum, value)

        sum += value
        count++
    }

    if (count == 0) return null

    return H4nYChartStatistics(
        minimum = minimum,
        average = sum / count,
        maximum = maximum,
        sampleCount = count
    )
}

/**
 * Resolves the vertical chart range.
 *
 * Automatic ranges include padding and support
 * negative, positive and constant measurements.
 */
internal fun resolveChartBounds(
    range: H4nYChartRange,
    statistics: H4nYChartStatistics?
): H4nYChartBounds? {

    return when (range) {

        is H4nYChartRange.Fixed -> {
            H4nYChartBounds(
                minimum = range.minimum.toDouble(),
                maximum = range.maximum.toDouble()
            ).takeIf { it.isValid }
        }

        H4nYChartRange.Automatic -> {
            val stats = statistics ?: return null

            val span = stats.maximum - stats.minimum

            val padding = if (span > 0.0) {
                span * 0.10
            } else {
                maxOf(abs(stats.minimum) * 0.10, 0.01)
            }

            H4nYChartBounds(
                minimum = stats.minimum - padding,
                maximum = stats.maximum + padding
            ).takeIf { it.isValid }
        }
    }
}

/**
 * Converts a measurement to a normalized vertical position.
 *
 * Original values remain unchanged for labels and statistics.
 * Values outside a fixed range are clipped visually.
 */
internal fun normalizeChartValue(
    value: Float?,
    bounds: H4nYChartBounds
): Float? {

    if (
        value == null ||
        !value.isFinite() ||
        !bounds.isValid
    ) {
        return null
    }

    return (
        (value.toDouble() - bounds.minimum) /
            (bounds.maximum - bounds.minimum)
        ).coerceIn(0.0, 1.0).toFloat()
}

/**
 * Converts a timestamp to a normalized horizontal position.
 *
 * Double arithmetic avoids Long subtraction overflow.
 * A single timestamp is centered horizontally.
 */
internal fun normalizeChartTime(
    timestampMillis: Long,
    firstTimestampMillis: Long,
    lastTimestampMillis: Long
): Float {

    val start = firstTimestampMillis.toDouble()
    val end = lastTimestampMillis.toDouble()

    if (end <= start) return 0.5f

    return (
        (timestampMillis.toDouble() - start) /
            (end - start)
        ).coerceIn(0.0, 1.0).toFloat()
}
