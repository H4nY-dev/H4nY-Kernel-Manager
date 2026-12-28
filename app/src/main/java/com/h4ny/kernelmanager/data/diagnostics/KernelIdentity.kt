package com.h4ny.kernelmanager.data.diagnostics

enum class KernelFamily {
    H4NY,
    OTHER
}

data class KernelIdentity(
    val rawRelease: String,
    val linuxVersion: String?,
    val family: KernelFamily,
    val projectVersion: String?,
    val releaseChannel: String?,
    val sourceRevision: String?
)

object KernelIdentityParser {

    private val linuxPattern =
        Regex("""^(\d+\.\d+(?:\.\d+)?)""")

    private val h4nyPattern =
        Regex(
            """(?:^|-)H4nY-v(\d+(?:\.\d+)+)(?:-([A-Za-z][A-Za-z0-9]*))?(?=-|$)""",
            RegexOption.IGNORE_CASE
        )

    private val revisionPattern =
        Regex("""(?:^|-)g([0-9a-fA-F]{7,40})(?=-|$)""")

    fun parse(release: String): KernelIdentity {

        val project = h4nyPattern.find(release)

        return KernelIdentity(
            rawRelease = release,
            linuxVersion = linuxPattern
                .find(release)
                ?.groupValues
                ?.get(1),
            family = if (project != null) {
                KernelFamily.H4NY
            } else {
                KernelFamily.OTHER
            },
            projectVersion = project
                ?.groupValues
                ?.get(1),
            releaseChannel = project
                ?.groupValues
                ?.get(2)
                ?.takeIf { it.isNotBlank() },
            sourceRevision = revisionPattern
                .find(release)
                ?.groupValues
                ?.get(1)
        )
    }
}
