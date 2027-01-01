package com.h4ny.kernelmanager.data.profiles

internal object CpuProfileBootId {
    private val pattern = Regex(
        "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
    )

    fun isValid(value: String): Boolean =
        pattern.matches(value)
}
