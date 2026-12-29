package com.h4ny.kernelmanager.ui.components

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.h4ny.kernelmanager.H4nYApplication
import com.h4ny.kernelmanager.R
import com.h4ny.kernelmanager.data.monitoring.*
import com.h4ny.kernelmanager.data.repository.PreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged

internal fun MonitoringMode.labelRes(): Int = when (this) {
    MonitoringMode.FOREGROUND_ONLY ->
        R.string.monitoring_foreground
    MonitoringMode.BATTERY_BACKGROUND ->
        R.string.monitoring_mode_battery
    MonitoringMode.FULL_BACKGROUND ->
        R.string.monitoring_mode_full
}

private fun MonitoringPrecision.labelRes(): Int = when (this) {
    MonitoringPrecision.POWER_SAVING ->
        R.string.monitoring_precision_saving
    MonitoringPrecision.BALANCED ->
        R.string.monitoring_precision_balanced
    MonitoringPrecision.HIGH_PRECISION ->
        R.string.monitoring_precision_high
}

@Composable
internal fun H4nYMonitoringSettings() {
    val context = LocalContext.current
    val app = context.applicationContext as H4nYApplication
    val controller = app.monitoringController
    val repository = remember(app) {
        PreferencesRepository(app)
    }

    val stored by repository.monitoringConfiguration
        .collectAsStateWithLifecycle(initialValue = null)

    val settingsStateFlow = remember(controller) {
        controller.state.map {
            it.backgroundServiceActive to (it.snapshot != null)
        }.distinctUntilChanged()
    }

    val initialSettingsState = remember(settingsStateFlow) {
        val snapshot = controller.state.value
        snapshot.backgroundServiceActive to
            (snapshot.snapshot != null)
    }

    val settingsState by settingsStateFlow
        .collectAsStateWithLifecycle(
            initialValue = initialSettingsState
        )

    val serviceActive = settingsState.first
    val diagnosticsReady = settingsState.second
    val scope = rememberCoroutineScope()

    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }

    fun notificationsAllowed(): Boolean =
        app.getSystemService(NotificationManager::class.java)
            .areNotificationsEnabled()

    fun startService() {
        if (!notificationsAllowed()) {
            error = R.string.monitoring_permission_required
            return
        }

        if (!diagnosticsReady) {
            error = R.string.monitoring_initialization_required
            return
        }

        try {
            ContextCompat.startForegroundService(
                app,
                Intent(app, MonitoringService::class.java)
                    .setAction(MonitoringService.ACTION_START)
            )
        } catch (exception: RuntimeException) {
            error = R.string.monitoring_start_failed
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                startService()
            } else {
                error = R.string.monitoring_permission_required
            }
        }

    fun save(configuration: MonitoringConfiguration) {
        if (saving) return

        saving = true
        error = null

        scope.launch {
            try {
                repository.setMonitoringConfiguration(configuration)
                controller.setMonitoringConfiguration(configuration)

                if (
                    configuration.mode ==
                        MonitoringMode.FOREGROUND_ONLY
                ) {
                    app.stopService(
                        Intent(app, MonitoringService::class.java)
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                error = R.string.monitoring_settings_save_failed
            } finally {
                saving = false
            }
        }
    }

    H4nYsectionHeader(
        title = stringResource(R.string.monitoring_title)
    )

    H4nYcard(
        variant = H4nYcardVariant.OUTLINED,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        val configuration = stored

        if (configuration == null) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                stringResource(R.string.monitoring_mode),
                style = MaterialTheme.typography.titleMedium
            )

            Column(Modifier.selectableGroup()) {
                MonitoringMode.entries.forEach { mode ->
                    MonitoringOption(
                        title = stringResource(mode.labelRes()),
                        selected = configuration.mode == mode,
                        enabled = !saving,
                        onClick = {
                            save(
                                configuration.copy(
                                    mode = mode,
                                    startOnBoot =
                                        configuration.startOnBoot &&
                                            mode != MonitoringMode.FOREGROUND_ONLY
                                )
                            )
                        }
                    )
                }
            }

            HorizontalDivider()

            Text(
                stringResource(R.string.monitoring_sampling_precision),
                style = MaterialTheme.typography.titleMedium
            )

            Column(Modifier.selectableGroup()) {
                MonitoringPrecision.entries.forEach { precision ->
                    MonitoringOption(
                        title = stringResource(precision.labelRes()),
                        selected = configuration.precision == precision,
                        enabled = !saving &&
                            configuration.mode !=
                                MonitoringMode.FOREGROUND_ONLY,
                        onClick = {
                            save(
                                configuration.copy(
                                    precision = precision
                                )
                            )
                        }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        stringResource(
                            R.string.monitoring_start_on_boot
                        ),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        stringResource(
                            R.string.monitoring_start_on_boot_hint
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.width(12.dp))

                Switch(
                    checked = configuration.startOnBoot,
                    enabled = !saving &&
                        configuration.mode !=
                            MonitoringMode.FOREGROUND_ONLY,
                    onCheckedChange = { enabled ->
                        save(
                            configuration.copy(
                                startOnBoot = enabled
                            )
                        )
                    }
                )
            }

            HorizontalDivider()

            H4nYinfoRow(
                label = stringResource(
                    R.string.monitoring_service_channel
                ),
                value = stringResource(
                    if (serviceActive) {
                        R.string.monitoring_service_enabled
                    } else {
                        R.string.monitoring_service_disabled
                    }
                )
            )

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled = !saving && (
                    serviceActive ||
                    configuration.mode !=
                        MonitoringMode.FOREGROUND_ONLY
                ),
                onClick = {
                    error = null

                    if (serviceActive) {
                        app.stopService(
                            Intent(app, MonitoringService::class.java)
                        )
                    } else {
                        controller.setMonitoringConfiguration(
                            configuration
                        )

                        if (
                            Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            permissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        } else {
                            startService()
                        }
                    }
                }
            ) {
                Text(
                    stringResource(
                        if (serviceActive) {
                            R.string.monitoring_service_stop
                        } else {
                            R.string.monitoring_service_start
                        }
                    )
                )
            }

            Text(
                stringResource(R.string.monitoring_service_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (saving) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            error?.let {
                Text(
                    stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun MonitoringOption(
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (enabled) 1f else 0.38f
            )
        )
    }
}
