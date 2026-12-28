package com.h4ny.kernelmanager.data.diagnostics

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import android.system.Os
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class DeviceInformation(
    val manufacturer: String,
    val model: String,
    val device: String,
    val androidVersion: String,
    val sdkVersion: Int,
    val kernelRelease: String
)

data class MemoryInformation(
    val totalBytes: Long,
    val availableBytes: Long,
    val lowMemory: Boolean
)

data class BatteryInformation(
    val levelPercent: Double?,
    val temperatureCelsius: Double?,
    val voltageMillivolts: Int?,
    val status: Int?,
    val health: Int?,
    val plugged: Int?
)

class AndroidDiagnosticSource(context: Context) {

    private val appContext = context.applicationContext

    private suspend fun <T> read(
        block: () -> T?
    ): DiagnosticResult<T> = withContext(Dispatchers.IO) {
        try {
            val value = block()

            if (value == null) {
                DiagnosticResult.Unavailable(
                    DiagnosticFailure.NOT_AVAILABLE,
                    DiagnosticSource.ANDROID_API
                )
            } else {
                DiagnosticResult.Available(
                    value,
                    DiagnosticSource.ANDROID_API,
                    SystemClock.elapsedRealtime()
                )
            }
        } catch (error: SecurityException) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.PERMISSION_DENIED,
                DiagnosticSource.ANDROID_API
            )
        } catch (error: Exception) {
            if (error is kotlinx.coroutines.CancellationException) {
                throw error
            }

            DiagnosticResult.Unavailable(
                DiagnosticFailure.READ_ERROR,
                DiagnosticSource.ANDROID_API
            )
        }
    }

    suspend fun device() = read {
        DeviceInformation(
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            device = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE,
            sdkVersion = Build.VERSION.SDK_INT,
            kernelRelease = Os.uname().release
        )
    }

    suspend fun memory() = read {
        val manager =
            appContext.getSystemService(ActivityManager::class.java)

        manager?.let {
            val info = ActivityManager.MemoryInfo()
            it.getMemoryInfo(info)

            if (
                info.totalMem > 0 &&
                info.availMem in 0..info.totalMem
            ) {
                MemoryInformation(
                    totalBytes = info.totalMem,
                    availableBytes = info.availMem,
                    lowMemory = info.lowMemory
                )
            } else {
                null
            }
        }
    }

    suspend fun battery() = read {
        val intent = appContext.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        intent?.let {
            val level = it.getIntExtra(
                BatteryManager.EXTRA_LEVEL, -1
            )
            val scale = it.getIntExtra(
                BatteryManager.EXTRA_SCALE, -1
            )

            fun optionalInt(key: String): Int? =
                if (it.hasExtra(key)) {
                    it.getIntExtra(key, Int.MIN_VALUE)
                        .takeUnless { value -> value == Int.MIN_VALUE }
                } else {
                    null
                }

            BatteryInformation(
                levelPercent =
                    if (scale > 0 && level in 0..scale) {
                        level * 100.0 / scale
                    } else {
                        null
                    },
                temperatureCelsius =
                    optionalInt(BatteryManager.EXTRA_TEMPERATURE)
                        ?.div(10.0),
                voltageMillivolts =
                    optionalInt(BatteryManager.EXTRA_VOLTAGE)
                        ?.takeIf { value -> value > 0 },
                status = optionalInt(BatteryManager.EXTRA_STATUS),
                health = optionalInt(BatteryManager.EXTRA_HEALTH),
                plugged = optionalInt(BatteryManager.EXTRA_PLUGGED)
            )
        }
    }
}
