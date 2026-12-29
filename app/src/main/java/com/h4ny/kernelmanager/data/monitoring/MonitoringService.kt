package com.h4ny.kernelmanager.data.monitoring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.h4ny.kernelmanager.H4nYApplication
import com.h4ny.kernelmanager.MainActivity
import com.h4ny.kernelmanager.R
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

internal class MonitoringService : Service() {

    companion object {
        const val CHANNEL_ID = "h4ny_monitoring"
        const val NOTIFICATION_ID = 4107

        const val ACTION_START =
            "com.h4ny.kernelmanager.monitoring.START"
        const val ACTION_PAUSE =
            "com.h4ny.kernelmanager.monitoring.PAUSE"
        const val ACTION_RESUME =
            "com.h4ny.kernelmanager.monitoring.RESUME"
        const val ACTION_STOP =
            "com.h4ny.kernelmanager.monitoring.STOP"
    }

    private val controller
        get() = (application as H4nYApplication)
            .monitoringController

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var notificationJob: Job? = null
    private var active = false

    private val preferences by lazy {
        com.h4ny.kernelmanager.data.repository.PreferencesRepository(
            applicationContext
        )
    }

    private var languageTag = "en"

    private fun localizedString(resource: Int): String {
        val configuration =
            android.content.res.Configuration(
                resources.configuration
            )

        configuration.setLocale(
            java.util.Locale.forLanguageTag(languageTag)
        )

        return createConfigurationContext(configuration)
            .getString(resource)
    }


    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {
            ACTION_START -> {
                if (
                    controller.state.value
                        .monitoringConfiguration.mode ==
                        MonitoringMode.FOREGROUND_ONLY
                ) {
                    stopMonitoringService()
                    return START_NOT_STICKY
                }

                if (!active) {
                    try {
                        enterForeground()
                        active = true
                        controller.setBackgroundServiceActive(true)
                        observeNotification()
                    } catch (error: RuntimeException) {
                        stopMonitoringService()
                    }
                }
            }

            ACTION_PAUSE -> {
                if (active) {
                    controller.setMonitoringPaused(true)
                } else {
                    stopSelf(startId)
                }
            }

            ACTION_RESUME -> {
                if (active) {
                    controller.setMonitoringPaused(false)
                } else {
                    stopSelf(startId)
                }
            }

            ACTION_STOP -> stopMonitoringService()

            else -> {
                if (!active) stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private fun stopMonitoringService() {
        notificationJob?.cancel()
        notificationJob = null

        controller.setBackgroundServiceActive(false)

        active = false

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        controller.setBackgroundServiceActive(false)
        active = false
        super.onDestroy()
    }

    private fun createChannel() {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    localizedString(R.string.monitoring_service_channel),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = localizedString(
                        R.string.monitoring_service_channel_description
                    )
                    setShowBadge(false)
                }
            )
    }

    private fun actionIntent(
        action: String,
        requestCode: Int
    ): PendingIntent =
        PendingIntent.getService(
            this,
            requestCode,
            Intent(this, MonitoringService::class.java)
                .setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

    private fun buildNotification(
        state: DiagnosticUiState
    ): Notification {

        val paused = state.monitoringPausedByUser

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val status = when {
            paused -> R.string.monitoring_service_paused
            state.hasError -> R.string.monitoring_error
            state.monitoringStatus == MonitoringStatus.RUNNING ->
                R.string.monitoring_service_active
            else -> R.string.monitoring_service_preparing
        }

        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(localizedString(R.string.app_name))
            .setContentText(localizedString(status))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(Notification.CATEGORY_SERVICE)
            .addAction(
                Notification.Action.Builder(
                    null,
                    localizedString(
                        if (paused) R.string.monitoring_resume
                        else R.string.monitoring_pause
                    ),
                    actionIntent(
                        if (paused) ACTION_RESUME else ACTION_PAUSE,
                        if (paused) 2 else 1
                    )
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    null,
                    localizedString(R.string.monitoring_service_open),
                    openIntent
                ).build()
            )
            .addAction(
                Notification.Action.Builder(
                    null,
                    localizedString(R.string.monitoring_service_stop),
                    actionIntent(ACTION_STOP, 3)
                ).build()
            )
            .build()
    }

    private fun enterForeground() {
        createChannel()

        val notification =
            buildNotification(controller.state.value)

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun observeNotification() {
        notificationJob?.cancel()

        notificationJob = scope.launch {
            combine(
                controller.state.map {
                    Triple(
                        it.monitoringPausedByUser,
                        it.monitoringStatus,
                        it.hasError
                    )
                }.distinctUntilChanged(),
                preferences.languageMode
            ) { status, language ->
                status to language
            }
                .distinctUntilChanged()
                .collect { (_, language) ->
                    val changed =
                        languageTag != language.localeTag

                    languageTag = language.localeTag

                    if (
                        active &&
                        controller.state.value.monitoringConfiguration.mode ==
                            MonitoringMode.FOREGROUND_ONLY
                    ) {
                        stopMonitoringService()
                        return@collect
                    }

                    if (active) {
                        if (changed) createChannel()
                        getSystemService(
                            NotificationManager::class.java
                        ).notify(
                            NOTIFICATION_ID,
                            buildNotification(controller.state.value)
                        )
                    }
                }
        }
    }
}
