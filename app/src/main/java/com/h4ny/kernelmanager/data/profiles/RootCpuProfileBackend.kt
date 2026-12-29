package com.h4ny.kernelmanager.data.profiles

import com.h4ny.kernelmanager.data.diagnostics.RootDiagnosticSource

internal class RootCpuProfileBackend(
    private val source: RootDiagnosticSource = RootDiagnosticSource()
) : CpuProfileBackend {
    override suspend fun read(): CpuProfileSnapshot? =
        source.readCpuProfileSnapshot()

    override suspend fun write(
        bootId: String,
        policy: CpuPolicyId,
        expected: CpuSettings,
        field: CpuSettingField,
        value: String
    ): CpuWriteResult = source.writeCpuProfileSetting(bootId, policy, expected, field, value)
}
