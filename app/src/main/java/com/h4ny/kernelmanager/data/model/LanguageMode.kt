package com.h4ny.kernelmanager.data.model

enum class LanguageMode(
    val storageKey: String,
    val localeTag: String
) {
    ENGLISH("en", "en-US"),
    CZECH("cs", "cs-CZ");

    companion object {
        val DEFAULT = ENGLISH

        fun fromStorageKey(value: String?): LanguageMode {
            return entries.firstOrNull {
                it.storageKey == value
            } ?: DEFAULT
        }
    }
}
