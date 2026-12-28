package com.h4ny.kernelmanager.data.diagnostics

import android.content.Context

data class DiagnosticSnapshot(
    val device: DiagnosticResult<DeviceInformation>,
    val memory: DiagnosticResult<MemoryInformation>,
    val battery: DiagnosticResult<BatteryInformation>,
    val cpuOnline: DiagnosticResult<String>,
    val integration:
        DiagnosticResult<KernelIntegrationInformation>
)

class DiagnosticRepository(context: Context) {

    private val androidSource =
        AndroidDiagnosticSource(context)

    private val integrationSource =
        KernelIntegrationSource(context)

    private val kernelReader =
        KernelFileReader()

    suspend fun snapshot(): DiagnosticSnapshot =
        DiagnosticSnapshot(
            device = androidSource.device(),
            memory = androidSource.memory(),
            battery = androidSource.battery(),
            cpuOnline = kernelReader.read(KernelNode.CPU_ONLINE),
            integration = integrationSource.snapshot()
        )

    suspend fun readKernelNode(
        node: KernelNode
    ): DiagnosticResult<String> =
        kernelReader.read(node)
}
