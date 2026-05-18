package com.weathersnap.presentation.create_report

import com.weathersnap.domain.model.Weather

/**
 * UI state for the Create Report screen.
 */
data class CreateReportUiState(
    val weather: Weather? = null,
    val imageUri: String? = null,
    val notes: String = "",
    val originalImageSize: Long = 0L,
    val compressedImageSize: Long = 0L,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val isLoadingDraft: Boolean = true,
)
