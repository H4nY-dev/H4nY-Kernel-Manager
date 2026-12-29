package com.h4ny.kernelmanager.ui.components

import com.h4ny.kernelmanager.ui.components.H4nYcard
import com.h4ny.kernelmanager.ui.components.H4nYinfoRow
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.monitoring.MonitoringStatus
import androidx.compose.runtime.getValue
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.diagnostics.collectSelection
import com.h4ny.kernelmanager.ui.theme.h4nyColors

private data class MonitoringControlsState(
    val busy: Boolean,
    val hasError: Boolean,
    val status: MonitoringStatus,
    val paused: Boolean,
    val hasSnapshot: Boolean,
    val modeLabelRes: Int
)

@Composable
fun H4nYMonitoringControls(
    viewModel: DiagnosticViewModel,
    onPauseChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.collectSelection {
        MonitoringControlsState(
            busy = it.isRefreshing || it.isVerifyingRoot,
            hasError = it.hasError,
            status = it.monitoringStatus,
            paused = it.monitoringPausedByUser,
            hasSnapshot = it.snapshot != null,
            modeLabelRes = if (it.backgroundServiceActive) {
                it.monitoringConfiguration.mode.labelRes()
            } else {
                R.string.monitoring_foreground
            }
        )
    }
    val busy = state.busy

    val status = when {
        busy -> R.string.monitoring_preparing
        state.hasError -> R.string.monitoring_error
        else -> when (state.status) {
            MonitoringStatus.RUNNING ->
                R.string.monitoring_running

            MonitoringStatus.PAUSED_BY_USER ->
                R.string.monitoring_paused

            MonitoringStatus.PAUSED_IN_BACKGROUND ->
                R.string.monitoring_background_paused

            MonitoringStatus.PAUSED_IN_SETTINGS ->
                R.string.monitoring_settings_paused

            MonitoringStatus.STOPPED ->
                R.string.monitoring_stopped
        }
    }

    val running =
        state.status == MonitoringStatus.RUNNING &&
            !busy &&
            !state.hasError

    H4nYcard(modifier = modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.monitoring_title),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                stringResource(status),
                color = if (running) {
                    MaterialTheme.h4nyColors.success
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                style = MaterialTheme.typography.bodyMedium
            )

            H4nYinfoRow(
                label = stringResource(R.string.monitoring_window),
                value = stringResource(R.string.monitoring_five_minutes)
            )

            H4nYinfoRow(
                label = stringResource(R.string.monitoring_mode),
                value = stringResource(state.modeLabelRes)
            )

            OutlinedButton(
                onClick = {
                    onPauseChanged(!state.paused)
                },
                enabled = !busy && state.hasSnapshot,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(
                        if (state.paused) {
                            R.string.monitoring_resume
                        } else {
                            R.string.monitoring_pause
                        }
                    )
                )
            }
        }
    }
}
