package com.h4ny.kernelmanager.data.monitoring

import java.util.ArrayDeque
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MonitoringSample(
    val timestampMillis: Long,
    val value: Float?
)

enum class MonitoringMetric(
    val intervalMillis: Long,
    val maximumSamples: Int
) {
    CPU_USAGE(1000L, 300),
    CPU_TEMPERATURE(3000L, 100),
    RAM_USAGE(2000L, 150),
    BATTERY_LEVEL(5000L, 60)
}

internal class MonitoringHistory {

    companion object {
        const val WINDOW_MILLIS = 300000L
    }

    private val buffers =
        MonitoringMetric.entries.associateWith {
            ArrayDeque<MonitoringSample>()
        }

    private val revisions = MonitoringMetric.entries.associateWith {
        MutableStateFlow(0L)
    }

    private val revisionFlows = revisions.mapValues { (_, revision) ->
        revision.asStateFlow()
    }

    fun revision(metric: MonitoringMetric): StateFlow<Long> =
        revisionFlows.getValue(metric)

    private fun changed(metric: MonitoringMetric) {
        val revision = revisions.getValue(metric)
        revision.value = revision.value + 1L
    }

    @Synchronized
    fun append(
        metric: MonitoringMetric,
        timestampMillis: Long,
        value: Float?,
        expectedIntervalMillis: Long = metric.intervalMillis
    ) {
        require(expectedIntervalMillis > 0L)
        if (timestampMillis < 0L) return

        val buffer = buffers.getValue(metric)
        val last = buffer.peekLast()

        if (
            last != null &&
            timestampMillis <= last.timestampMillis
        ) {
            return
        }

        // Preserve discontinuities between monitoring sessions.
        if (
            last != null &&
            timestampMillis - last.timestampMillis >
                expectedIntervalMillis * 3L &&
            last.value != null
        ) {
            buffer.addLast(
                MonitoringSample(
                    timestampMillis =
                        last.timestampMillis +
                            expectedIntervalMillis,
                    value = null
                )
            )
        }

        buffer.addLast(
            MonitoringSample(
                timestampMillis = timestampMillis,
                value = value?.takeIf { it.isFinite() }
            )
        )

        trim(metric, timestampMillis)
        changed(metric)
    }

    @Synchronized
    fun snapshot(
        metric: MonitoringMetric,
        nowMillis: Long
    ): List<MonitoringSample> {
        val cutoff = nowMillis - WINDOW_MILLIS
        return buffers.getValue(metric).filter {
            it.timestampMillis >= cutoff
        }
    }


    @Synchronized
    fun markDiscontinuity(nowMillis: Long) {
        MonitoringMetric.entries.forEach { metric ->
            val last = buffers.getValue(metric).peekLast()

            if (
                last != null &&
                last.value != null &&
                nowMillis > last.timestampMillis
            ) {
                append(metric, nowMillis, null)
            }
        }
    }

    @Synchronized
    fun prune(nowMillis: Long) {
        MonitoringMetric.entries.forEach { metric ->
            val previousSize = buffers.getValue(metric).size
            trim(metric, nowMillis)
            if (buffers.getValue(metric).size != previousSize) {
                changed(metric)
            }
        }
    }

    @Synchronized
    fun clear() {
        buffers.forEach { (metric, buffer) ->
            if (buffer.isNotEmpty()) {
                buffer.clear()
                changed(metric)
            }
        }
    }

    private fun trim(
        metric: MonitoringMetric,
        nowMillis: Long
    ) {
        val buffer = buffers.getValue(metric)
        val cutoff = nowMillis - WINDOW_MILLIS

        while (
            buffer.isNotEmpty() &&
            (
                buffer.size > metric.maximumSamples ||
                (buffer.peekFirst()?.timestampMillis ?: Long.MAX_VALUE) < cutoff
            )
        ) {
            buffer.removeFirst()
        }
    }
}
