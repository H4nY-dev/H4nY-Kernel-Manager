package com.h4ny.kernelmanager.data.profiles

internal const val PROFILE_KERNEL = "4.9.337-H4nY-v0.2-dev-ge9588aa25128"

internal enum class CpuPolicyId(
    val number: Int,
    val cores: List<Int>,
    val frequencies: Set<Int>
) {
    POLICY0(0, listOf(0, 1, 2, 3),
        setOf(614400, 883200, 1036800, 1363200, 1536000, 1670400, 1804800)),
    POLICY4(4, listOf(4, 5, 6, 7),
        setOf(633600, 902400, 1094400, 1401600, 1555200, 1804800))
}

internal val knownGovernors = setOf(
    "interactive", "conservative", "ondemand", "userspace",
    "powersave", "performance", "schedutil"
)

internal data class CpuSettings(
    val minKhz: Int,
    val maxKhz: Int,
    val governor: String
)

internal enum class CpuProfile(val settings: Map<CpuPolicyId, CpuSettings>) {
    BATTERY(mapOf(
        CpuPolicyId.POLICY0 to CpuSettings(614400, 1363200, "schedutil"),
        CpuPolicyId.POLICY4 to CpuSettings(633600, 1401600, "schedutil")
    )),
    BALANCED(mapOf(
        CpuPolicyId.POLICY0 to CpuSettings(614400, 1804800, "schedutil"),
        CpuPolicyId.POLICY4 to CpuSettings(633600, 1804800, "schedutil")
    )),
    PERFORMANCE(mapOf(
        CpuPolicyId.POLICY0 to CpuSettings(1036800, 1804800, "schedutil"),
        CpuPolicyId.POLICY4 to CpuSettings(1094400, 1804800, "schedutil")
    ))
}

internal data class CpuPolicyState(
    val id: CpuPolicyId,
    val relatedCpus: List<Int>,
    val driver: String,
    val frequencies: Set<Int>,
    val governors: Set<String>,
    val hardwareMin: Int,
    val hardwareMax: Int,
    val settings: CpuSettings
) {
    fun supports(value: CpuSettings): Boolean =
        value.minKhz in frequencies && value.maxKhz in frequencies &&
            value.minKhz in hardwareMin..hardwareMax &&
            value.maxKhz in hardwareMin..hardwareMax &&
            value.minKhz <= value.maxKhz &&
            value.governor in governors && value.governor in knownGovernors

    fun isReference(): Boolean =
        relatedCpus == id.cores && driver == "msm" &&
            frequencies == id.frequencies &&
            hardwareMin == id.frequencies.minOrNull() &&
            hardwareMax == id.frequencies.maxOrNull() &&
            "schedutil" in governors && supports(settings)
}

internal data class CpuProfileSnapshot(
    val bootId: String,
    val policies: Map<CpuPolicyId, CpuPolicyState>
) {
    val settings: Map<CpuPolicyId, CpuSettings>
        get() = policies.mapValues { it.value.settings }

    fun isReference(): Boolean =
        bootId.matches(Regex("[0-9a-fA-F-]{36}")) &&
            policies.keys == CpuPolicyId.entries.toSet() &&
            policies.all { (id, policy) -> id == policy.id && policy.isReference() }

    fun supports(target: Map<CpuPolicyId, CpuSettings>): Boolean =
        isReference() && target.keys == policies.keys &&
            target.all { (id, settings) -> policies[id]?.supports(settings) == true }

    val matchingProfile: CpuProfile?
        get() = if (isReference()) {
            CpuProfile.entries.singleOrNull { it.settings == settings }
        } else null
}

internal enum class CpuSettingField(val fileName: String) {
    MIN("scaling_min_freq"),
    MAX("scaling_max_freq"),
    GOVERNOR("scaling_governor")
}

internal enum class CpuWriteResult {
    VERIFIED, REJECTED, UNKNOWN
}

internal interface CpuProfileBackend {
    suspend fun read(): CpuProfileSnapshot?
    suspend fun write(
        bootId: String,
        policy: CpuPolicyId,
        expected: CpuSettings,
        field: CpuSettingField,
        value: String
    ): CpuWriteResult
}

internal enum class CpuProfileStatus {
    APPLIED, ALREADY_MATCHES, RESTORED, UNAVAILABLE, INVALID_TARGET,
    ROLLED_BACK, ROLLBACK_UNCERTAIN, RECOVERY_REQUIRED, NO_ORIGINAL, STORAGE_ERROR
}

internal data class CpuProfileResult(
    val status: CpuProfileStatus,
    val snapshot: CpuProfileSnapshot?
)

internal data class CpuProfileInspection(
    val snapshot: CpuProfileSnapshot?,
    val canRestore: Boolean,
    val recoveryRequired: Boolean,
    val storageError: Boolean = false
)
