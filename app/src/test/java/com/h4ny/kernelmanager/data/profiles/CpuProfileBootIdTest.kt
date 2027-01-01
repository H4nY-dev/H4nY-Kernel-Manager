package com.h4ny.kernelmanager.data.profiles

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CpuProfileBootIdTest {
    @Test
    fun acceptsValidBootIds() {
        assertTrue(CpuProfileBootId.isValid(
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee"
        ))
        assertTrue(CpuProfileBootId.isValid(
            "AAAAAAAA-BBBB-CCCC-DDDD-EEEEEEEEEEEE"
        ))
    }

    @Test
    fun rejectsMalformedBootIds() {
        val invalid = listOf(
            "",
            "-".repeat(36),
            "a".repeat(36),
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeeg",
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeee",
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee ",
            "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee\n"
        )

        invalid.forEach {
            assertFalse(CpuProfileBootId.isValid(it))
        }
    }
}
