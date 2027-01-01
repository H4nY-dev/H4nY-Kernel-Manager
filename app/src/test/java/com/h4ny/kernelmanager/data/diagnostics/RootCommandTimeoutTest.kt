package com.h4ny.kernelmanager.data.diagnostics

import org.junit.Assert.assertEquals
import org.junit.Test

class RootCommandTimeoutTest {
    @Test
    fun quotesSimpleCommand() {
        assertEquals(
            "'exit 0'",
            RootCommandTimeout.shellQuote("exit 0")
        )
    }

    @Test
    fun escapesEmbeddedSingleQuotes() {
        assertEquals(
            "'a'\\''b'",
            RootCommandTimeout.shellQuote("a'b")
        )
    }

    @Test
    fun preservesMultilineCommand() {
        assertEquals(
            "'id\nexit 0'",
            RootCommandTimeout.shellQuote("id\nexit 0")
        )
    }

    @Test
    fun wrapsCommandWithBoundedTimeout() {
        assertEquals(
            "exec /system/bin/timeout -k 0.5 3.5 " +
                "/system/bin/sh -c 'exit 20'",
            RootCommandTimeout.wrap("exit 20")
        )
    }

    @Test
    fun batteryUsesDedicatedTimeout() {
        assertEquals(
            "exec /system/bin/timeout -k 0.5 12 " +
                "/system/bin/sh -c 'exit 0'",
            RootCommandTimeout.wrap(
                "exit 0",
                RootCommandTimeout.Policy.BATTERY
            )
        )
    }

    @Test
    fun policiesPreserveOuterTimeouts() {
        assertEquals(
            5000L,
            RootCommandTimeout.Policy.DEFAULT.outerTimeoutMs
        )
        assertEquals(
            15000L,
            RootCommandTimeout.Policy.BATTERY.outerTimeoutMs
        )
    }
}
