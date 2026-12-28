package com.h4ny.kernelmanager.data.diagnostics

import android.os.SystemClock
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
        const val TIMEOUT_MS = 5000L
        const val MAX_OUTPUT_BYTES = 65536
        const val POLL_INTERVAL_MS = 20L
    }

    private enum class Operation(val command: String) {
        ROOT_IDENTITY("/system/bin/id -u"),
        SELINUX_MODE("/system/bin/getenforce"),
        CPU_STAT("/system/bin/cat /proc/stat"),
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
    ): CommandResult? = withContext(Dispatchers.IO) {

        val deadline =
            SystemClock.elapsedRealtime() + TIMEOUT_MS

        val process = try {
            ProcessBuilder(
                "/system/bin/su",
                "-c",
                operation.command
            )
                .redirectErrorStream(true)
                .start()
        } catch (error: IOException) {
            return@withContext null
        } catch (error: SecurityException) {
            return@withContext null
        }

        try {
            process.outputStream.close()

            val input = process.inputStream
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(1024)

            while (true) {
                currentCoroutineContext().ensureActive()

                if (SystemClock.elapsedRealtime() >= deadline) {
                    return@withContext null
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
                            return@withContext null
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
            null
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

    internal suspend fun readCpuStat() =
        readDiagnostic(Operation.CPU_STAT)

    internal suspend fun readCpuThermal() =
        readDiagnostic(Operation.CPU_THERMAL)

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
