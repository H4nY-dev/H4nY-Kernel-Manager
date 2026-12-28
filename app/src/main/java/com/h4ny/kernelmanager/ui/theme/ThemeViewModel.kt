package com.h4ny.kernelmanager.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.h4ny.kernelmanager.data.model.ThemeMode
import com.h4ny.kernelmanager.data.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ThemeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        PreferencesRepository(application)

    val themeMode: StateFlow<ThemeMode?> =
        repository.themeMode.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    private val _isSaving = MutableStateFlow(false)

    val isSaving: StateFlow<Boolean> =
        _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    val error: StateFlow<String?> =
        _error.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        if (
            _isSaving.value ||
            themeMode.value == null ||
            themeMode.value == mode
        ) {
            return
        }

        _isSaving.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                repository.setThemeMode(mode)
            } catch (exception: IOException) {
                _error.value = "Unable to save theme preference."
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
