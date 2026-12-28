package com.h4ny.kernelmanager

import com.h4ny.kernelmanager.ui.diagnostics.DiagnosticViewModel
import androidx.compose.ui.res.stringResource
import com.h4ny.kernelmanager.ui.localization.H4nYLocalization

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.h4ny.kernelmanager.ui.navigation.H4nYAppScaffold
import com.h4ny.kernelmanager.ui.theme.ApplySystemBars
import com.h4ny.kernelmanager.ui.theme.H4nYKernelManagerTheme
import com.h4ny.kernelmanager.ui.theme.ThemeViewModel

class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()
    private val diagnosticViewModel: DiagnosticViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            val loadedThemeMode by
                themeViewModel.themeMode.collectAsState()

            val themeMode = loadedThemeMode
                ?: return@setContent
            val loadedLanguageMode by
                themeViewModel.languageMode.collectAsState()

            val languageMode = loadedLanguageMode
                ?: return@setContent

            val isSaving by themeViewModel.isSaving.collectAsState()
            val error by themeViewModel.error.collectAsState()

            ApplySystemBars(
                activity = this@MainActivity,
                themeMode = themeMode
            )

            H4nYLocalization(
                languageMode = languageMode,
                onLanguageSelected = themeViewModel::setLanguageMode
            ) {
                H4nYKernelManagerTheme(
                    themeMode = themeMode
                ) {
                    H4nYAppScaffold(
                        diagnosticViewModel = diagnosticViewModel,
                        themeMode = themeMode,
                        isSaving = isSaving,
                        error = error?.let { stringResource(it) },
                        onThemeSelected = themeViewModel::setThemeMode,
                        onDismissError = themeViewModel::clearError
                    )
                }
            }
        }
    }
}
