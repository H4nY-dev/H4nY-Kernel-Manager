package com.h4ny.kernelmanager.data.diagnostics

import android.os.SystemClock
import com.h4ny.kernelmanager.data.profiles.CpuPolicyId
import com.h4ny.kernelmanager.data.profiles.CpuProfileShell
import com.h4ny.kernelmanager.data.profiles.CpuProfileSnapshot
import com.h4ny.kernelmanager.data.profiles.CpuSettingField
import com.h4ny.kernelmanager.data.profiles.CpuSettings
import com.h4ny.kernelmanager.data.profiles.CpuWriteResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Locale

class RootDiagnosticSource {

    private companion object {
        const val MAX_OUTPUT_BYTES = 65536
        const val POLL_INTERVAL_MS = 20L
    }

    private enum class Operation(val command: String) {
        ROOT_IDENTITY("/system/bin/id -u"),
        SELINUX_MODE("/system/bin/getenforce"),
        CPU_STAT("/system/bin/cat /proc/stat"),

        SUSFS_VERSION(
            """
            [ "${'$'}(/system/bin/id -u)" = "0" ] || {
                printf '%s\n' '@@ROOT_DENIED'
                exit 126
            }
            client=/data/adb/ksu/bin/ksu_susfs
            [ -e "${'$'}client" ] || {
                printf '%s\n' '@@CLIENT_UNAVAILABLE'
                exit 127
            }
            [ -f "${'$'}client" ] && [ -x "${'$'}client" ] || {
                printf '%s\n' '@@CLIENT_NOT_EXECUTABLE'
                exit 126
            }
            exec "${'$'}client" show version
            """.trimIndent()
        ),

        BATTERY_DETAILS(
            """
            [ "${'$'}(/system/bin/id -u)" = "0" ] || exit 1

            emit() {
                printf '@@%s\n' "${'$'}1"
                /system/bin/timeout --foreground -k 0.2 1 /system/bin/cat "${'$'}2" 2>/dev/null
                printf '\n@@END\n'
            }

            BASE=/sys/class/power_supply

            for field in technology charge_counter charge_full \
                constant_charge_current_max voltage_max \
                charging_enabled battery_charging_enabled charge_done
            do
                emit "BAT:${'$'}field" "${'$'}BASE/battery/${'$'}field"
            done

            for field in soh cycle_count battery_type; do
                emit "BMS:${'$'}field" "${'$'}BASE/bms/${'$'}field"
            done

            for field in present online real_type voltage_now \
                input_current_now current_max
            do
                emit "USB:${'$'}field" "${'$'}BASE/usb/${'$'}field"
            done

            emit PC:online "${'$'}BASE/pc_port/online"

            emit SUSPEND /sys/kernel/debug/suspend_stats

            for zone in /sys/class/thermal/thermal_zone*; do
                [ -d "${'$'}zone" ] || continue
                name="${'$'}(/system/bin/timeout --foreground -k 0.2 1 /system/bin/cat "${'$'}zone/type" 2>/dev/null)"

                case "${'$'}name" in
                    battery|bms|gpu0-usr|cpuss0-usr|pm8953_tz|pmi632_tz|backlight-therm-adc)
                        id="${'$'}{zone##*thermal_zone}"
                        printf '@@THERMAL:%s:name\n%s\n@@END\n' "${'$'}id" "${'$'}name"
                        emit "THERMAL:${'$'}id:temp" "${'$'}zone/temp"
                        emit "THERMAL:${'$'}id:mode" "${'$'}zone/mode"
                        ;;
                esac
            done

            for device in /sys/class/thermal/cooling_device*; do
                [ -d "${'$'}device" ] || continue
                id="${'$'}{device##*cooling_device}"

                emit "COOLING:${'$'}id:type" "${'$'}device/type"
                emit "COOLING:${'$'}id:cur_state" "${'$'}device/cur_state"
                emit "COOLING:${'$'}id:max_state" "${'$'}device/max_state"
            done

            printf '@@COMPLETE\n'
            """.trimIndent()
        ),

        RAM_DETAILS(
            """
            [ "${'$'}(/system/bin/id -u)" = "0" ] || exit 1

            emit() {
                printf '@@%s\n' "${'$'}1"
                /system/bin/cat "${'$'}2" 2>/dev/null
                printf '\n@@END\n'
            }

            emit SWAPS /proc/swaps
            emit PRESSURE /proc/pressure/memory

            for f in swappiness vfs_cache_pressure \
                dirty_ratio dirty_background_ratio \
                dirty_bytes dirty_background_bytes \
                min_free_kbytes extra_free_kbytes page-cluster
            do
                emit "VM:${'$'}f" "/proc/sys/vm/${'$'}f"
            done

            for z in /sys/block/zram[0-9]*; do
                [ -d "${'$'}z" ] || continue
                name=${'$'}{z##*/}

                case "${'$'}name" in
                    *[!a-z0-9]*) continue ;;
                esac

                for f in disksize initstate comp_algorithm \
                    mm_stat max_comp_streams
                do
                    emit "ZRAM:${'$'}name:${'$'}f" "${'$'}z/${'$'}f"
                done
            done

            printf '@@COMPLETE\n'
            """.trimIndent()
        ),

        CPU_THERMAL(
            """
            for z in /sys/class/thermal/thermal_zone*; do
                [ -r "${'$'}z/type" ] || continue
                name=${'$'}(/system/bin/cat "${'$'}z/type") || continue
                case "${'$'}name" in
                    apc1-cpu0-usr|apc1-cpu1-usr|apc1-cpu2-usr|apc1-cpu3-usr|cpuss0-usr)
                        temp=${'$'}(/system/bin/cat "${'$'}z/temp") || continue
                        printf '%s\t%s\t%s\n' "${'$'}{z##*thermal_zone}" "${'$'}name" "${'$'}temp"
                        ;;
                esac
            done
            """.trimIndent()
        )
    }

    private data class CommandResult(
        val exitCode: Int,
        val output: String
    )

    private suspend fun execute(
        operation: Operation
    ): CommandResult? = executeCommand(
        operation.command,
        if (operation == Operation.BATTERY_DETAILS)
            RootCommandTimeout.Policy.BATTERY
        else
            RootCommandTimeout.Policy.DEFAULT
    )

    // Private executor; only fixed diagnostic commands and validated CPU settings use it.
    private suspend fun executeCommand(
        command: String,
        policy: RootCommandTimeout.Policy =
            RootCommandTimeout.Policy.DEFAULT
    ): CommandResult? = withContext(Dispatchers.IO) {

        val deadline =
            SystemClock.elapsedRealtime() + policy.outerTimeoutMs

        val process = try {
            ProcessBuilder(
                "/system/bin/su",
                "-c",
                RootCommandTimeout.wrap(command, policy)
            )
                .redirectErrorStream(true)
                .start()
        } catch (error: IOException) {
            return@withContext null
        } catch (error: SecurityException) {
            return@withContext CommandResult(-3, "")
        }

        try {
            process.outputStream.close()

            val input = process.inputStream
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(1024)

            while (true) {
                currentCoroutineContext().ensureActive()

                if (SystemClock.elapsedRealtime() >= deadline) {
                    return@withContext CommandResult(-1, "")
                }

                val available = input.available()

                if (available > 0) {
                    val count = input.read(
                        buffer,
                        0,
                        minOf(available, buffer.size)
                    )

                    if (count > 0) {
                        if (output.size() + count > MAX_OUTPUT_BYTES) {
                            return@withContext CommandResult(-2, "")
                        }

                        output.write(buffer, 0, count)
                    }
                } else if (!process.isAlive) {
                    if (input.available() == 0) break
                } else {
                    delay(POLL_INTERVAL_MS)
                }
            }

            CommandResult(
                exitCode = process.exitValue(),
                output = String(
                    output.toByteArray(),
                    Charsets.UTF_8
                ).trim()
            )

        } catch (error: IOException) {
            null
        } catch (error: SecurityException) {
            CommandResult(-3, "")
        } finally {
            if (process.isAlive) {
                runCatching { process.destroyForcibly() }
            }

            runCatching { process.inputStream.close() }
            runCatching { process.errorStream.close() }
            runCatching { process.outputStream.close() }
        }
    }

    private suspend fun readDiagnostic(
        operation: Operation
    ): DiagnosticResult<String> {
        val result = execute(operation)

        return if (
            result != null &&
            result.exitCode == 0 &&
            result.output.isNotBlank()
        ) {
            DiagnosticResult.Available(
                value = result.output,
                source = DiagnosticSource.ROOT_COMMAND,
                sampledAtElapsedMs = SystemClock.elapsedRealtime()
            )
        } else {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.READ_ERROR,
                DiagnosticSource.ROOT_COMMAND
            )
        }
    }

    internal suspend fun readBatteryDetails() =
        readDiagnostic(Operation.BATTERY_DETAILS)

    internal suspend fun readRamDetails() =
        readDiagnostic(Operation.RAM_DETAILS)

    internal suspend fun readCpuStat() =
        readDiagnostic(Operation.CPU_STAT)

    internal suspend fun readCpuThermal() =
        readDiagnostic(Operation.CPU_THERMAL)

    // Read-only, fixed command; never called by the live sampling scheduler.
    internal suspend fun readSusfsVersion(): SusfsRuntimeInformation {
        val result = execute(Operation.SUSFS_VERSION)
        return parseSusfsVersionResult(
            exitCode = result?.exitCode,
            output = result?.output.orEmpty(),
            sampledAtElapsedMs = SystemClock.elapsedRealtime()
        )
    }

    internal suspend fun readCpuProfileSnapshot(): CpuProfileSnapshot? {
        val result = executeCommand(CpuProfileShell.readCommand) ?: return null
        return if (result.exitCode == 0) CpuProfileShell.parse(result.output) else null
    }

    internal suspend fun writeCpuProfileSetting(
        bootId: String,
        policy: CpuPolicyId,
        expected: CpuSettings,
        field: CpuSettingField,
        value: String
    ): CpuWriteResult {
        val command = CpuProfileShell.writeCommand(bootId, policy, expected, field, value)
            ?: return CpuWriteResult.REJECTED
        val result = executeCommand(command) ?: return CpuWriteResult.UNKNOWN
        return when {
            result.exitCode == 0 && result.output == "VERIFIED" -> CpuWriteResult.VERIFIED
            result.exitCode == 20 -> CpuWriteResult.REJECTED
            else -> CpuWriteResult.UNKNOWN
        }
    }

    // Startup verification or explicit user recheck.
    suspend fun verifyRootAccess(): RootAccessState {

        val result = execute(Operation.ROOT_IDENTITY)
            ?: return RootAccessState.ERROR

        if (result.exitCode == 0) {
            val uid = result.output.toIntOrNull()
                ?: return RootAccessState.ERROR

            return if (uid == 0) {
                RootAccessState.GRANTED
            } else {
                RootAccessState.DENIED
            }
        }

        val message = result.output.lowercase(Locale.ROOT)

        return when {
            message == "permission denied" ||
                message == "access denied" ||
                message == "root access denied" ->
                RootAccessState.DENIED

            else ->
                RootAccessState.ERROR
        }
    }

    // Invoke only within an authorized diagnostic action.
    suspend fun readSelinux():
        DiagnosticResult<SelinuxState> {

        val result = execute(Operation.SELINUX_MODE)

        if (result == null || result.exitCode != 0) {
            return DiagnosticResult.Unavailable(
                DiagnosticFailure.READ_ERROR,
                DiagnosticSource.ROOT_COMMAND
            )
        }

        val state = when (
            result.output.lowercase(Locale.ROOT)
        ) {
            "enforcing" -> SelinuxState.ENFORCING
            "permissive" -> SelinuxState.PERMISSIVE
            "disabled" -> SelinuxState.DISABLED
            else -> null
        }

        return if (state != null) {
            DiagnosticResult.Available(
                value = state,
                source = DiagnosticSource.ROOT_COMMAND,
                sampledAtElapsedMs =
                    SystemClock.elapsedRealtime()
            )
        } else {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.INVALID_DATA,
                DiagnosticSource.ROOT_COMMAND
            )
        }
    }
}
