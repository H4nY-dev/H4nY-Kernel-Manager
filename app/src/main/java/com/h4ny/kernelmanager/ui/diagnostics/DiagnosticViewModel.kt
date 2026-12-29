package com.h4ny.kernelmanager.ui.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.h4ny.kernelmanager.H4nYApplication
import com.h4ny.kernelmanager.data.monitoring.MonitoringMetric
import com.h4ny.kernelmanager.data.monitoring.MonitoringSample
import com.h4ny.kernelmanager.data.monitoring.MonitoringTarget
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle

typealias DiagnosticUiState =
    com.h4ny.kernelmanager.data.monitoring.DiagnosticUiState

class DiagnosticViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val controller =
        (application as H4nYApplication).monitoringController

    private val foregroundOwner = Any()

    val state: StateFlow<DiagnosticUiState> =
        controller.state

    fun setMonitoringForeground(active: Boolean) {
        controller.setForegroundOwner(
            foregroundOwner,
            active
        )
    }

    fun setMonitoringTarget(target: MonitoringTarget) {
        controller.setMonitoringTarget(target)
    }

    fun setMonitoringPaused(paused: Boolean) {
        controller.setMonitoringPaused(paused)
    }

    fun isMonitoringPausedByUser(): Boolean =
        controller.isMonitoringPausedByUser()

    fun history(
        metric: MonitoringMetric
    ): List<MonitoringSample> =
        controller.history(metric)

    fun historyRevision(metric: MonitoringMetric): StateFlow<Long> =
        controller.historyRevision(metric)

    fun refresh() {
        controller.refresh()
    }

    fun verifyRootAccess() {
        controller.verifyRootAccess()
    }

    override fun onCleared() {
        controller.setForegroundOwner(
            foregroundOwner,
            false
        )

        super.onCleared()
    }
}

/**
 * Only expose the values a given screen/section actually consumes.
 * DiagnosticResult timestamps and unrelated sampling groups must not
 * invalidate an otherwise unchanged screen.
 */
@Composable
internal fun <T> DiagnosticViewModel.collectSelection(
    scrollState: ScrollState? = null,
    select: (DiagnosticUiState) -> T
): State<T> {
    val selectedFlow = remember(this, scrollState, select) {
        val updates = if (scrollState == null) {
            state
        } else {
            state.whileScrollIdle(scrollState)
        }
        updates.map(select).distinctUntilChanged()
    }
    val initialSelection = remember(selectedFlow) {
        select(state.value)
    }

    return selectedFlow.collectAsStateWithLifecycle(
        initialValue = initialSelection
    )
}

internal data class DiagnosticScreenStatus(
    val isRefreshing: Boolean,
    val isVerifyingRoot: Boolean,
    val hasError: Boolean,
    val hasSnapshot: Boolean
)

@Composable
internal fun DiagnosticViewModel.collectScreenStatus() =
    collectSelection {
        DiagnosticScreenStatus(
            it.isRefreshing, it.isVerifyingRoot,
            it.hasError, it.snapshot != null
        )
    }
