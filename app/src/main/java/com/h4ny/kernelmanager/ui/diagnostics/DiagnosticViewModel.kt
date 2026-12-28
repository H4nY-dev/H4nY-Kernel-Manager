package com.h4ny.kernelmanager.ui.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticRepository
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiagnosticUiState(
    val snapshot: DiagnosticSnapshot? = null,
    val isRefreshing: Boolean = false
)

class DiagnosticViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        DiagnosticRepository(application)

    private val _state =
        MutableStateFlow(DiagnosticUiState())

    val state: StateFlow<DiagnosticUiState> =
        _state.asStateFlow()

    private var refreshJob: Job? = null

    fun refresh() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _state.value =
                _state.value.copy(isRefreshing = true)

            try {
                _state.value = DiagnosticUiState(
                    snapshot = repository.snapshot()
                )
            } finally {
                _state.value =
                    _state.value.copy(isRefreshing = false)
            }
        }
    }
}
