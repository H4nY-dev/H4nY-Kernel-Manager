package com.h4ny.kernelmanager.ui.diagnostics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticRepository
import com.h4ny.kernelmanager.data.diagnostics.DiagnosticSnapshot
import com.h4ny.kernelmanager.data.diagnostics.RuntimeIntegrationInformation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiagnosticUiState(
    val snapshot: DiagnosticSnapshot? = null,
    val isRefreshing: Boolean = false,
    val isVerifyingRoot: Boolean = false,
    val hasError: Boolean = false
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

    private var diagnosticJob: Job? = null

    private var runtime =
        RuntimeIntegrationInformation()

    init {
        verifyRootAccess()
    }

    fun refresh() {
        runDiagnostics(verifyRoot = false)
    }

    // Startup verification or explicit user recheck.
    fun verifyRootAccess() {
        runDiagnostics(verifyRoot = true)
    }

    private fun runDiagnostics(verifyRoot: Boolean) {

        if (diagnosticJob?.isActive == true) return

        diagnosticJob = viewModelScope.launch {

            _state.value = _state.value.copy(
                isRefreshing = !verifyRoot,
                isVerifyingRoot = verifyRoot,
                hasError = false
            )

            try {
                if (verifyRoot) {
                    runtime = RuntimeIntegrationInformation()

                    runtime =
                        repository.verifyRuntimeIntegration()
                }

                _state.value = _state.value.copy(
                    snapshot = repository.snapshot(runtime)
                )

            } catch (error: CancellationException) {
                throw error

            } catch (error: Exception) {
                runtime = RuntimeIntegrationInformation()

                _state.value = _state.value.copy(
                    snapshot = null,
                    hasError = true
                )

            } finally {
                _state.value = _state.value.copy(
                    isRefreshing = false,
                    isVerifyingRoot = false
                )
            }
        }
    }
}
