package com.weathersnap.presentation.create_report

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.model.Weather
import com.weathersnap.domain.model.WeatherReport
import com.weathersnap.domain.repository.DraftRepository
import com.weathersnap.domain.usecase.SaveReportUseCase
import com.weathersnap.util.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for CreateReportScreen.
 *
 * Lifecycle strategy:
 * - On init, restores draft from Room DB using draftId from SavedStateHandle
 * - On every state change (image, notes), persists to Room draft table
 * - On save, writes final report to reports table and deletes draft
 * - On discard, deletes draft and cleans temp image files
 *
 * This guarantees no data loss across rotation, process death, or backgrounding.
 */
@HiltViewModel
class CreateReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val draftRepository: DraftRepository,
    private val saveReportUseCase: SaveReportUseCase,
    private val imageCompressor: ImageCompressor,
) : ViewModel() {

    val draftId: String = checkNotNull(savedStateHandle["draftId"])

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    // The current weather is passed via a shared WeatherViewModel or from SavedStateHandle
    // We keep a reference here for when navigating from WeatherScreen
    private var pendingWeather: Weather? = null

    init {
        restoreDraft()
    }

    /**
     * Called from WeatherScreen navigation to attach the selected weather snapshot
     * before the CreateReport screen is visible.
     */
    fun setWeather(weather: Weather) {
        pendingWeather = weather
        _uiState.update { it.copy(weather = weather) }
        persistDraft()
    }

    fun onNotesChanged(notes: String) {
        _uiState.update { it.copy(notes = notes) }
        persistDraft()
    }

    /**
     * Called after CameraScreen saves a compressed image and returns.
     * @param compressedUri URI of the compressed photo
     * @param originalSize size of the original capture
     * @param compressedSize size after compression
     */
    fun onImageCaptured(
        compressedUri: String,
        originalSize: Long,
        compressedSize: Long,
    ) {
        _uiState.update {
            it.copy(
                imageUri = compressedUri,
                originalImageSize = originalSize,
                compressedImageSize = compressedSize,
            )
        }
        persistDraft()
    }

    fun saveReport() {
        val state = _uiState.value
        if (state.isSaving || state.isSaved) return
        val weather = state.weather ?: run {
            _uiState.update { it.copy(error = "No weather data selected") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            runCatching {
                val report = WeatherReport(
                    cityName = weather.city.name,
                    latitude = weather.city.latitude,
                    longitude = weather.city.longitude,
                    temperature = weather.temperature,
                    condition = weather.condition,
                    humidity = weather.humidity,
                    windSpeed = weather.windSpeed,
                    pressure = weather.pressure,
                    weatherCode = weather.weatherCode,
                    notes = state.notes,
                    originalImagePath = state.imageUri,
                    compressedImagePath = state.imageUri,
                    originalImageSize = state.originalImageSize,
                    compressedImageSize = state.compressedImageSize,
                    savedAt = System.currentTimeMillis(),
                )
                saveReportUseCase(report)
            }.onSuccess {
                // Clean up draft after successful save
                draftRepository.deleteDraft(draftId)
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isSaving = false, error = error.message ?: "Failed to save report")
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun discardDraft() {
        viewModelScope.launch {
            // Delete temp image files
            _uiState.value.imageUri?.let { path ->
                imageCompressor.deleteTempFile(path)
            }
            draftRepository.deleteDraft(draftId)
        }
    }

    private fun restoreDraft() {
        viewModelScope.launch {
            val draft = draftRepository.getDraft(draftId)
            if (draft != null) {
                _uiState.update {
                    it.copy(
                        weather = draft.weather,
                        imageUri = draft.imageUri,
                        notes = draft.notes,
                        originalImageSize = draft.originalImageSize,
                        compressedImageSize = draft.compressedImageSize,
                        isLoadingDraft = false,
                    )
                }
            } else {
                _uiState.update { it.copy(isLoadingDraft = false) }
            }
        }
    }

    private fun persistDraft() {
        viewModelScope.launch {
            val state = _uiState.value
            draftRepository.saveDraft(
                draftId = draftId,
                weather = state.weather,
                imageUri = state.imageUri,
                notes = state.notes,
                originalSize = state.originalImageSize,
                compressedSize = state.compressedImageSize,
            )
        }
    }
}
