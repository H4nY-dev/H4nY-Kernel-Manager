package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.h4ny.kernelmanager.data.monitoring.MonitoringMetric
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.diagnostics.whileScrollIdle

@Composable
internal fun monitoringChartPoints(
    viewModel: DiagnosticViewModel,
    metric: MonitoringMetric,
    scrollState: ScrollableState
): List<H4nYChartPoint> {
    val revisionFlow = remember(viewModel, metric) {
        viewModel.historyRevision(metric)
    }
    val idleRevisions = remember(revisionFlow, scrollState) {
        revisionFlow.whileScrollIdle(scrollState)
    }
    val initialRevision = remember(idleRevisions) {
        revisionFlow.value
    }

    val revision by idleRevisions.collectAsStateWithLifecycle(
        initialValue = initialRevision
    )
    return remember(viewModel, metric, revision) {
        viewModel.history(metric).map {
            H4nYChartPoint(it.timestampMillis, it.value)
        }
    }
}
