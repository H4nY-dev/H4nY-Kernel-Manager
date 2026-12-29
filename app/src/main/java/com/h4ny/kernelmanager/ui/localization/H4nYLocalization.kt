package com.h4ny.kernelmanager.ui.localization

import android.content.res.Configuration
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.h4ny.kernelmanager.data.model.LanguageMode
import java.util.Locale

internal data class LanguageSelection(
    val mode: LanguageMode,
    val onSelected: (LanguageMode) -> Unit
)

internal val LocalLanguageSelection =
    compositionLocalOf<LanguageSelection> {
        error("Language selection is not initialized")
    }

@Composable
internal fun H4nYLocalization(
    languageMode: LanguageMode,
    onLanguageSelected: (LanguageMode) -> Unit,
    content: @Composable () -> Unit
) {
    val activityResultRegistryOwner = requireNotNull(
        LocalActivityResultRegistryOwner.current
    ) {
        "H4nYLocalization requires an ActivityResultRegistryOwner"
    }

    val context = LocalContext.current
    val currentConfiguration = LocalConfiguration.current

    val configuration = remember(
        currentConfiguration,
        languageMode
    ) {
        Configuration(currentConfiguration).apply {
            val locale = Locale.forLanguageTag(
                languageMode.localeTag
            )
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    val localizedContext = remember(context, configuration) {
        context.createConfigurationContext(
            configuration
        )
    }

    CompositionLocalProvider(
        LocalActivityResultRegistryOwner provides
            activityResultRegistryOwner,
        LocalConfiguration provides configuration,
        LocalContext provides localizedContext,
        LocalLanguageSelection provides LanguageSelection(
            mode = languageMode,
            onSelected = onLanguageSelected
        ),
        content = content
    )
}
