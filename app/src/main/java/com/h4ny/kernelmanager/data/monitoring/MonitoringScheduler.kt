package com.h4ny.kernelmanager.data.monitoring

import android.os.SystemClock
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive

internal class MonitoringScheduler(
    private val clock: () -> Long = {
        SystemClock.elapsedRealtime()
    }
) {
    suspend fun run(
        target: MonitoringTarget,
        sample: suspend (SamplingGroup) -> Unit
    ) {
        run(
            intervals = MonitoringPolicy.groups(target)
                .associateWith { it.intervalMillis }
        ) { group, _ ->
            sample(group)
        }
    }

    suspend fun run(
        intervals: Map<SamplingGroup, Long>,
        sample: suspend (SamplingGroup, Long) -> Unit
    ) {
        require(intervals.values.all { it > 0L })

        val groups = intervals.keys

        if (groups.isEmpty()) return

        val deadlines = groups.associateWith {
            clock()
        }.toMutableMap()

        val deadlineComparator =
            compareBy<Map.Entry<SamplingGroup, Long>> {
                it.value
            }.thenBy {
                it.key.ordinal
            }

        while (true) {
            currentCoroutineContext().ensureActive()

            val next = deadlines.entries.minWithOrNull(
                deadlineComparator
            ) ?: return

            val group = next.key
            val remaining = next.value - clock()

            if (remaining > 0L) {
                delay(remaining)
            }

            currentCoroutineContext().ensureActive()

            val interval = intervals.getValue(group)

            sample(group, interval)

            // Do not replay missed sampling deadlines.
            // Schedule from completion to prevent bursts.
            deadlines[group] =
                clock() + interval
        }
    }
}
