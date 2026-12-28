package com.h4ny.kernelmanager.data.diagnostics

enum class KernelCompatibility {
    COMPATIBLE,
    PARTIALLY_COMPATIBLE,
    UNVERIFIED,
    INCOMPATIBLE
}

enum class RootAccessState {
    NOT_VERIFIED,
    GRANTED,
    DENIED,
    UNAVAILABLE,
    ERROR
}

enum class SelinuxState {
    ENFORCING,
    PERMISSIVE,
    DISABLED
}

data class RootManagerInformation(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long
)

data class KernelBuildMetadata(
    val kernelRelease: String,
    val sourceRevision: String,
    val targetDevice: String,
    val rootSolution: String,
    val rootConfigured: Boolean,
    val susfsConfigured: Boolean,
    val susfsBaseline: String
)

data class KernelIntegrationInformation(
    val kernelRelease: String,
    val identity: KernelIdentity,
    val device: String,
    val compatibility: KernelCompatibility,
    val buildMetadata: KernelBuildMetadata?,
    val manager: DiagnosticResult<RootManagerInformation>,
    val rootAccess: RootAccessState,
    val selinux: DiagnosticResult<SelinuxState>,
    val runtime: RuntimeIntegrationInformation =
        RuntimeIntegrationInformation()
)
