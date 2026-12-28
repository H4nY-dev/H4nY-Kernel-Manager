package com.h4ny.kernelmanager.data.diagnostics

import android.os.SystemClock
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileInputStream
import java.io.IOException

enum class KernelNode(
    val path: String,
    val source: DiagnosticSource
) {
    CPU_STAT("/proc/stat", DiagnosticSource.PROCFS),
    CPU_INFO("/proc/cpuinfo", DiagnosticSource.PROCFS),
    MEM_INFO("/proc/meminfo", DiagnosticSource.PROCFS),
    UPTIME("/proc/uptime", DiagnosticSource.PROCFS),
    SWAPS("/proc/swaps", DiagnosticSource.PROCFS),
    SELINUX_ENFORCE(
        "/sys/fs/selinux/enforce",
        DiagnosticSource.SYSFS
    ),
    CPU_ONLINE(
        "/sys/devices/system/cpu/online",
        DiagnosticSource.SYSFS
    )
}

class KernelFileReader {

    suspend fun read(
        node: KernelNode
    ): DiagnosticResult<String> =
        readPath(node.path, node.source)

    internal suspend fun readPath(
        path: String,
        source: DiagnosticSource
    ): DiagnosticResult<String> = withContext(Dispatchers.IO) {
        try {
            val fd = Os.open(
                path,
                OsConstants.O_RDONLY or OsConstants.O_CLOEXEC,
                0
            )

            val text = try {
                FileInputStream(fd).use { input ->
                    val buffer = ByteArray(65537)
                    var count = 0

                    while (count < buffer.size) {
                        val read = input.read(
                            buffer,
                            count,
                            buffer.size - count
                        )
                        if (read <= 0) break
                        count += read
                    }

                    if (count > 65536) {
                        throw IOException("Diagnostic read limit exceeded")
                    }

                    String(buffer, 0, count, Charsets.UTF_8).trim()
                }
            } finally {
                Os.close(fd)
            }

            if (text.isEmpty()) {
                DiagnosticResult.Unavailable(
                    DiagnosticFailure.INVALID_DATA,
                    source
                )
            } else {
                DiagnosticResult.Available(
                    text,
                    source,
                    SystemClock.elapsedRealtime()
                )
            }
        } catch (error: ErrnoException) {
            val reason = when (error.errno) {
                OsConstants.EACCES,
                OsConstants.EPERM ->
                    DiagnosticFailure.PERMISSION_DENIED

                OsConstants.ENOENT,
                OsConstants.ENOTDIR ->
                    DiagnosticFailure.NOT_AVAILABLE

                else -> DiagnosticFailure.READ_ERROR
            }

            DiagnosticResult.Unavailable(reason, source)
        } catch (error: SecurityException) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.PERMISSION_DENIED,
                source
            )
        } catch (error: IOException) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.READ_ERROR,
                source
            )
        }
    }
}
