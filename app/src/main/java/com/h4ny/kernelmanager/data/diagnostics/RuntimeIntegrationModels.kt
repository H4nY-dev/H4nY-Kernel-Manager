package com.h4ny.kernelmanager.data.diagnostics

enum class CapabilityState {
    VERIFIED,
    NOT_VERIFIED,
    UNAVAILABLE,
    PERMISSION_DENIED,
    TIMEOUT,
    INVALID_RESPONSE,
    ERROR
}

data class SusfsRuntimeInformation(
    val state: CapabilityState =
        CapabilityState.NOT_VERIFIED,
    val version: String? = null,
    val sampledAtElapsedMs: Long? = null
)

data class RuntimeIntegrationInformation(
    val rootAccess: RootAccessState =
        RootAccessState.NOT_VERIFIED,
    val susfs: SusfsRuntimeInformation =
        SusfsRuntimeInformation(),
    val selinux: DiagnosticResult<SelinuxState>? =
        null
)

object KernelCompatibilityEvaluator {

    fun evaluate(
        identity: KernelIdentity,
        device: String,
        runtime: RuntimeIntegrationInformation,
        metadata: KernelBuildMetadata?
    ): KernelCompatibility {

        if (device != "onclite" && device != "onc") {
            return KernelCompatibility.UNVERIFIED
        }

        if (identity.family != KernelFamily.H4NY) {
            return KernelCompatibility.UNVERIFIED
        }

        val rootVerified =
            runtime.rootAccess == RootAccessState.GRANTED

        val susfsVerified =
            runtime.susfs.state == CapabilityState.VERIFIED &&
                !runtime.susfs.version.isNullOrBlank()

        val referenceMatches =
            metadata?.rootConfigured == true &&
                metadata.susfsConfigured &&
                runtime.susfs.version == metadata.susfsBaseline

        return when {
            rootVerified && susfsVerified && referenceMatches ->
                KernelCompatibility.COMPATIBLE

            rootVerified || susfsVerified ->
                KernelCompatibility.PARTIALLY_COMPATIBLE

            else ->
                KernelCompatibility.UNVERIFIED
        }
    }
}
