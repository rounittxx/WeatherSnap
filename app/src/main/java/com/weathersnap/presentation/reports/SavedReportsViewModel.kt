package com.weathersnap.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.usecase.DeleteReportUseCase
import com.weathersnap.domain.usecase.GetReportsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedReportsUiState(
    val reports: List<WeatherReport> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class SavedReportsViewModel @Inject constructor(
    private val getReportsUseCase: GetReportsUseCase,
    private val deleteReportUseCase: DeleteReportUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedReportsUiState())
    val uiState: StateFlow<SavedReportsUiState> = _uiState.asStateFlow()

    init {
        observeReports()
    }

    private fun observeReports() {
        getReportsUseCase()
            .onEach { reports ->
                _uiState.update {
                    it.copy(reports = reports, isLoading = false)
                }
            }
            .catch { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load reports",
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch {
            runCatching { deleteReportUseCase(id) }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
