package com.h4ny.kernelmanager.data.diagnostics

internal object RootCommandTimeout {
    internal enum class Policy(
        val innerTimeoutSeconds: String,
        val outerTimeoutMs: Long
    ) {
        DEFAULT("3.5", 5000L),
        BATTERY("12", 15000L)
    }

    internal fun shellQuote(value: String): String =
        "'" + value.replace("'", "'\\''") + "'"

    fun wrap(
        command: String,
        policy: Policy = Policy.DEFAULT
    ): String =
        "exec /system/bin/timeout -k 0.5 " +
            policy.innerTimeoutSeconds +
            " /system/bin/sh -c " + shellQuote(command)
}
