package com.h4ny.kernelmanager.data.diagnostics

import java.util.Locale

private val susfsVersionPattern = Regex("v[0-9]{1,9}\\.[0-9]{1,9}\\.[0-9]{1,9}")

/** A successful version query proves only that the version was reported. */
internal fun parseSusfsVersionResult(
    exitCode: Int?,
    output: String,
    sampledAtElapsedMs: Long
): SusfsRuntimeInformation {
    val value = output.trim()
    val message = value.lowercase(Locale.ROOT)
    val state = when {
        exitCode == -1 || exitCode == 124 -> CapabilityState.TIMEOUT
        exitCode == -2 -> CapabilityState.INVALID_RESPONSE
        exitCode == -3 -> CapabilityState.PERMISSION_DENIED
        exitCode == null -> CapabilityState.ERROR
        exitCode == 0 -> if (susfsVersionPattern.matches(value)) {
            CapabilityState.VERIFIED
        } else {
            CapabilityState.INVALID_RESPONSE
        }
        exitCode == 127 && value == "@@CLIENT_UNAVAILABLE" ->
            CapabilityState.UNAVAILABLE
        exitCode == 126 && (
            value == "@@ROOT_DENIED" ||
                value == "@@CLIENT_NOT_EXECUTABLE"
            ) -> CapabilityState.PERMISSION_DENIED
        "permission denied" in message ||
            "access denied" in message ||
            "operation not permitted" in message ->
            CapabilityState.PERMISSION_DENIED
        else -> CapabilityState.ERROR
    }

    return SusfsRuntimeInformation(
        state = state,
        version = value.takeIf { state == CapabilityState.VERIFIED },
        sampledAtElapsedMs = sampledAtElapsedMs
    )
}
