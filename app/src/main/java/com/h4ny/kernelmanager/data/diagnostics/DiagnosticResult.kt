package com.h4ny.kernelmanager.data.diagnostics

enum class DiagnosticSource {
    ANDROID_API,
    PROCFS,
    SYSFS,
    ROOT_COMMAND
}

enum class DiagnosticFailure {
    NOT_AVAILABLE,
    PERMISSION_DENIED,
    UNSUPPORTED,
    INVALID_DATA,
    READ_ERROR
}

sealed interface DiagnosticResult<out T> {

    data class Available<T>(
        val value: T,
        val source: DiagnosticSource,
        val sampledAtElapsedMs: Long
    ) : DiagnosticResult<T>

    data class Unavailable(
        val reason: DiagnosticFailure,
        val source: DiagnosticSource
    ) : DiagnosticResult<Nothing>
}
