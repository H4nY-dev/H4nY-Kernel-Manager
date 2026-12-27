package com.h4ny.kernelmanager.data.model

enum class ThemeMode(val storageKey: String) {
    PURE_BLACK("pure_black"),
    DARK("dark"),
    WHITE("white"),
    SYSTEM("system");

    companion object {
        val DEFAULT = PURE_BLACK

        fun fromStorageKey(value: String?): ThemeMode {
            return entries.firstOrNull {
                it.storageKey == value
            } ?: DEFAULT
        }
    }
}
