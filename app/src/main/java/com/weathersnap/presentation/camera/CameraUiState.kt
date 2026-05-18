package com.weathersnap.presentation.camera

/**
 * UI state for the Camera screen.
 */
data class CameraUiState(
    val isCapturing: Boolean = false,
    val capturedImagePath: String? = null,
    val originalImageSize: Long = 0L,
    val compressedImageSize: Long = 0L,
    val error: String? = null,
    val isCompressionDone: Boolean = false,
)
