package com.h4ny.kernelmanager.data.monitoring

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.h4ny.kernelmanager.H4nYApplication
import com.h4ny.kernelmanager.data.repository.PreferencesRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class MonitoringBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pending = goAsync()
        val app = context.applicationContext as H4nYApplication

        CoroutineScope(Dispatchers.Main.immediate).launch {
            try {
                withTimeout(5000L) {
                    val configuration =
                        PreferencesRepository(app)
                            .monitoringConfiguration.first()

                    if (!configuration.startOnBoot ||
                        configuration.mode ==
                            MonitoringMode.FOREGROUND_ONLY
                    ) return@withTimeout

                    val manager = app.getSystemService(
                        NotificationManager::class.java
                    )

                    if (!manager.areNotificationsEnabled()) {
                        return@withTimeout
                    }

                    if (
                        manager.getNotificationChannel(
                            MonitoringService.CHANNEL_ID
                        )?.importance ==
                            NotificationManager.IMPORTANCE_NONE
                    ) return@withTimeout

                    app.monitoringController
                        .setMonitoringConfiguration(configuration)

                    ContextCompat.startForegroundService(
                        app,
                        Intent(app, MonitoringService::class.java)
                            .setAction(MonitoringService.ACTION_START)
                    )
                }
            } catch (error: TimeoutCancellationException) {
                android.util.Log.w(
                    "H4nYMonitoring",
                    "Boot configuration timed out"
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.w(
                    "H4nYMonitoring",
                    "Boot monitoring could not start",
                    error
                )
            } finally {
                pending.finish()
            }
        }
    }
}
