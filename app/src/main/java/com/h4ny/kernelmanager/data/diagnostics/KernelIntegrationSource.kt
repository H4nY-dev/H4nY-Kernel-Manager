package com.h4ny.kernelmanager.data.diagnostics

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.system.Os
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KernelIntegrationSource(context: Context) {

    private val appContext = context.applicationContext

    private val knownBuild = KernelBuildMetadata(
        kernelRelease =
            "4.9.337-H4nY-v0.2-dev-ge9588aa25128",
        sourceRevision =
            "e9588aa2512897addd488606eace02af8e2d153e",
        targetDevice = "onclite",
        rootSolution = "BakaSU",
        rootConfigured = true,
        susfsConfigured = true,
        susfsBaseline = "v2.3.0"
    )

    private fun managerInformation():
        DiagnosticResult<RootManagerInformation> {

        val packageName = "com.resukisu.resukisu"

        return try {
            @Suppress("DEPRECATION")
            val info = appContext.packageManager
                .getPackageInfo(packageName, 0)

            DiagnosticResult.Available(
                value = RootManagerInformation(
                    packageName = packageName,
                    versionName = info.versionName,
                    versionCode = info.longVersionCode
                ),
                source = DiagnosticSource.ANDROID_API,
                sampledAtElapsedMs =
                    SystemClock.elapsedRealtime()
            )
        } catch (error: PackageManager.NameNotFoundException) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.NOT_AVAILABLE,
                DiagnosticSource.ANDROID_API
            )
        } catch (error: SecurityException) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.PERMISSION_DENIED,
                DiagnosticSource.ANDROID_API
            )
        } catch (error: Exception) {
            DiagnosticResult.Unavailable(
                DiagnosticFailure.READ_ERROR,
                DiagnosticSource.ANDROID_API
            )
        }
    }

    private suspend fun selinuxInformation():
        DiagnosticResult<SelinuxState> {

        return when (
            val result = KernelFileReader()
                .read(KernelNode.SELINUX_ENFORCE)
        ) {
            is DiagnosticResult.Available -> {
                val state = when (result.value.trim()) {
                    "1" -> SelinuxState.ENFORCING
                    "0" -> SelinuxState.PERMISSIVE
                    else -> null
                }

                if (state != null) {
                    DiagnosticResult.Available(
                        value = state,
                        source = result.source,
                        sampledAtElapsedMs =
                            result.sampledAtElapsedMs
                    )
                } else {
                    DiagnosticResult.Unavailable(
                        DiagnosticFailure.INVALID_DATA,
                        result.source
                    )
                }
            }

            is DiagnosticResult.Unavailable -> result
        }
    }

    suspend fun snapshot():
        DiagnosticResult<KernelIntegrationInformation> =
        withContext(Dispatchers.IO) {

            val release = try {
                Os.uname().release
            } catch (error: Exception) {
                return@withContext DiagnosticResult.Unavailable(
                    DiagnosticFailure.READ_ERROR,
                    DiagnosticSource.ANDROID_API
                )
            }

            val metadata = knownBuild.takeIf {
                it.kernelRelease == release &&
                    it.targetDevice == Build.DEVICE
            }

            DiagnosticResult.Available(
                value = KernelIntegrationInformation(
                    kernelRelease = release,
                    identity = KernelIdentityParser.parse(release),
                    device = Build.DEVICE,
                    compatibility =
                        KernelCompatibility.UNVERIFIED,
                    buildMetadata = metadata,
                    manager = managerInformation(),
                    rootAccess = RootAccessState.NOT_VERIFIED,
                    selinux = selinuxInformation()
                ),
                source = DiagnosticSource.ANDROID_API,
                sampledAtElapsedMs =
                    SystemClock.elapsedRealtime()
            )
        }
}
