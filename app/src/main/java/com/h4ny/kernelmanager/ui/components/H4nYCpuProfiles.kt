package com.h4ny.kernelmanager.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.profiles.CpuPolicyId
import com.h4ny.kernelmanager.data.profiles.CpuProfile
import com.h4ny.kernelmanager.data.profiles.CpuProfileStatus
import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import com.h4ny.kernelmanager.ui.theme.H4nYDimensions
import com.h4ny.kernelmanager.ui.theme.H4nYTypography

@Composable
internal fun H4nYCpuProfiles(viewModel: DiagnosticViewModel, allowed: Boolean) {
    val ui by viewModel.profiles.collectAsStateWithLifecycle()
    val inspection = ui.inspection
    val current = inspection?.snapshot
    val canCheck = allowed && ui.foreground && !ui.busy
    val canApply = canCheck && current != null &&
        !inspection.recoveryRequired && !inspection.storageError
    val canRestore = canCheck && inspection?.canRestore == true
    var pending by remember { mutableStateOf<H4nYProfile?>(null) }
    var restore by remember { mutableStateOf(false) }

    // One read on entry/return or after root verification; never a polling loop.
    LaunchedEffect(allowed, ui.foreground) {
        if (allowed && ui.foreground && !ui.busy) viewModel.refreshProfiles()
        if (!allowed || !ui.foreground) {
            pending = null
            restore = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(H4nYDimensions.SpacingXSmall)
    ) {
        H4nYsectionHeader(title = stringResource(R.string.dashboard_profiles))
        H4nYProfileGroup(
            stateFor = { profile ->
                when {
                    !canApply -> H4nYProfileState.UNAVAILABLE
                    current?.matchingProfile?.name == profile.name -> H4nYProfileState.ACTIVE
                    else -> H4nYProfileState.INACTIVE
                }
            },
            onClick = { if (canApply) pending = it }
        )

        val matching = current?.matchingProfile
        val message = when {
            ui.busy -> stringResource(R.string.profile_checking)
            !allowed -> stringResource(R.string.dashboard_profiles_unavailable)
            inspection?.storageError == true -> stringResource(R.string.profile_storage_error)
            inspection?.recoveryRequired == true -> stringResource(R.string.profile_recovery_required)
            current == null -> stringResource(R.string.dashboard_profiles_unavailable)
            matching == null -> stringResource(R.string.profile_observed_custom)
            else -> stringResource(
                R.string.profile_observed,
                stringResource(H4nYProfile.valueOf(matching.name).titleRes)
            )
        }
        Text(
            text = message,
            style = H4nYTypography.Caption,
            color = if (inspection?.recoveryRequired == true || inspection?.storageError == true)
                MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (current != null) {
            for (id in CpuPolicyId.entries) {
                val s = current.settings.getValue(id)
                Text(
                    text = stringResource(R.string.profile_policy_range, id.number, s.minKhz, s.maxKhz, s.governor),
                    style = H4nYTypography.Caption
                )
            }
        }
        ui.result?.let { result ->
            Text(
                text = stringResource(result.messageRes()),
                style = H4nYTypography.Caption,
                color = if (result in setOf(CpuProfileStatus.APPLIED, CpuProfileStatus.ALREADY_MATCHES, CpuProfileStatus.RESTORED))
                    MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
            )
        }

        OutlinedButton(
            onClick = { viewModel.refreshProfiles() },
            enabled = canCheck,
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.profile_check)) }

        if (inspection?.canRestore == true || inspection?.recoveryRequired == true) {
            OutlinedButton(
                onClick = { if (canRestore) restore = true },
                enabled = canRestore,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.profile_restore)) }
        }

        Text(
            text = stringResource(R.string.profile_no_enforcement),
            style = H4nYTypography.Caption,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    pending?.let { profile ->
        val target = CpuProfile.valueOf(profile.name)
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.profile_confirm_title, stringResource(profile.titleRes))) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(H4nYDimensions.SpacingXSmall)) {
                    Text(stringResource(R.string.profile_confirm_body))
                    for (id in CpuPolicyId.entries) {
                        val s = target.settings.getValue(id)
                        Text(stringResource(R.string.profile_policy_range, id.number, s.minKhz, s.maxKhz, s.governor))
                    }
                    if (target == CpuProfile.PERFORMANCE) Text(
                        stringResource(R.string.profile_performance_warning),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = canApply, onClick = {
                    pending = null
                    if (canApply) viewModel.applyProfile(target)
                }) { Text(stringResource(R.string.profile_apply)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.profile_cancel)) }
            }
        )
    }
    if (restore) {
        AlertDialog(
            onDismissRequest = { restore = false },
            title = { Text(stringResource(R.string.profile_restore)) },
            text = { Text(stringResource(R.string.profile_restore_confirm)) },
            confirmButton = {
                TextButton(enabled = canRestore, onClick = {
                    restore = false
                    if (canRestore) viewModel.restoreProfile()
                }) { Text(stringResource(R.string.profile_restore)) }
            },
            dismissButton = {
                TextButton(onClick = { restore = false }) { Text(stringResource(R.string.profile_cancel)) }
            }
        )
    }
}

private fun CpuProfileStatus.messageRes(): Int = when (this) {
    CpuProfileStatus.APPLIED -> R.string.profile_applied
    CpuProfileStatus.ALREADY_MATCHES -> R.string.profile_already_matches
    CpuProfileStatus.RESTORED -> R.string.profile_restored
    CpuProfileStatus.UNAVAILABLE -> R.string.dashboard_profiles_unavailable
    CpuProfileStatus.INVALID_TARGET -> R.string.profile_invalid_target
    CpuProfileStatus.ROLLED_BACK -> R.string.profile_rolled_back
    CpuProfileStatus.ROLLBACK_UNCERTAIN -> R.string.profile_rollback_uncertain
    CpuProfileStatus.RECOVERY_REQUIRED -> R.string.profile_recovery_required
    CpuProfileStatus.NO_ORIGINAL -> R.string.profile_no_original
    CpuProfileStatus.STORAGE_ERROR -> R.string.profile_storage_error
}
