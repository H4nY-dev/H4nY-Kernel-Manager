package com.h4ny.kernelmanager.data.diagnostics

import android.content.Context

data class DiagnosticSnapshot(
    val device: DiagnosticResult<DeviceInformation>,
    val memory: DiagnosticResult<MemoryInformation>,
    val battery: DiagnosticResult<BatteryInformation>,
    val cpuOnline: DiagnosticResult<String>,
    val cpu: CpuInformation,
    val ram: RamInformation,
    val batteryDetails: BatteryDiagnosticInformation,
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

    private val rootSource =
        RootDiagnosticSource()

    private val cpuSource =
        CpuDiagnosticSource(kernelReader, rootSource)

    private val batterySource = BatteryDiagnosticSource(context, rootSource)
    private val ramSource =
        RamDiagnosticSource(kernelReader, rootSource)

    suspend fun snapshot(
        runtime: RuntimeIntegrationInformation =
            RuntimeIntegrationInformation()
    ): DiagnosticSnapshot {

        val integration = when (
            val result = integrationSource.snapshot()
        ) {
            is DiagnosticResult.Available -> {
                val info = result.value

                result.copy(
                    value = info.copy(
                        rootAccess = runtime.rootAccess,
                        selinux = runtime.selinux ?: info.selinux,
                        runtime = runtime,
                        compatibility =
                            KernelCompatibilityEvaluator.evaluate(
                                identity = info.identity,
                                device = info.device,
                                runtime = runtime
                            )
                    )
                )
            }

            is DiagnosticResult.Unavailable -> result
        }

        return DiagnosticSnapshot(
            device = androidSource.device(),
            memory = androidSource.memory(),
            battery = androidSource.battery(),
            cpuOnline = kernelReader.read(KernelNode.CPU_ONLINE),
            cpu = cpuSource.snapshot(
                allowRoot = runtime.rootAccess == RootAccessState.GRANTED
            ),
            ram = ramSource.snapshot(
                allowRoot = runtime.rootAccess == RootAccessState.GRANTED
            ),
            batteryDetails = batterySource.snapshot(
                allowRoot = runtime.rootAccess == RootAccessState.GRANTED
            ),
            integration = integration
        )
    }

    // Startup verification or explicit user recheck.
    suspend fun verifyRuntimeIntegration():
        RuntimeIntegrationInformation {

        val rootAccess = rootSource.verifyRootAccess()

        return RuntimeIntegrationInformation(
            rootAccess = rootAccess,
            selinux = if (rootAccess == RootAccessState.GRANTED) {
                rootSource.readSelinux()
            } else {
                null
            }
        )
    }

    suspend fun readKernelNode(
        node: KernelNode
    ): DiagnosticResult<String> =
        kernelReader.read(node)
}
