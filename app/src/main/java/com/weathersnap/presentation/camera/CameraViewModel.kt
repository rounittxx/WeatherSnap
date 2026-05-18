package com.weathersnap.presentation.camera

import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weathersnap.domain.repository.DraftRepository
import com.weathersnap.util.ImageCompressor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class CameraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val imageCompressor: ImageCompressor,
    private val draftRepository: DraftRepository,
) : ViewModel() {

    val draftId: String = checkNotNull(savedStateHandle["draftId"])

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    /**
     * Captures a photo using CameraX ImageCapture use case.
     * After capture, compresses the image and persists metadata to draft.
     */
    fun capturePhoto(
        context: Context,
        imageCapture: ImageCapture,
        outputDir: File,
    ) {
        if (_uiState.value.isCapturing) return

        _uiState.update { it.copy(isCapturing = true, error = null) }

        val photoFile = File(outputDir, "photo_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri ?: Uri.fromFile(photoFile)
                    processCapture(context, savedUri, photoFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    _uiState.update {
                        it.copy(
                            isCapturing = false,
                            error = "Capture failed: ${exception.message}",
                        )
                    }
                }
            },
        )
    }

    private fun processCapture(context: Context, savedUri: Uri, originalFile: File) {
        viewModelScope.launch(Dispatchers.IO) {
            val compressionResult = imageCompressor.compress(savedUri)

            if (compressionResult != null) {
                // Persist compressed image path to draft
                val draft = draftRepository.getDraft(draftId)
                draftRepository.saveDraft(
                    draftId = draftId,
                    weather = draft?.weather,
                    imageUri = compressionResult.compressedPath,
                    notes = draft?.notes ?: "",
                    originalSize = compressionResult.originalSize,
                    compressedSize = compressionResult.compressedSize,
                )

                // Clean up the original raw capture file
                imageCompressor.deleteTempFile(compressionResult.originalPath)

                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isCapturing = false,
                            capturedImagePath = compressionResult.compressedPath,
                            originalImageSize = compressionResult.originalSize,
                            compressedImageSize = compressionResult.compressedSize,
                            isCompressionDone = true,
                        )
                    }
                }
            } else {
                // Compression failed – use original file as fallback
                val fallbackSize = originalFile.length()
                draftRepository.saveDraft(
                    draftId = draftId,
                    weather = draftRepository.getDraft(draftId)?.weather,
                    imageUri = originalFile.absolutePath,
                    notes = draftRepository.getDraft(draftId)?.notes ?: "",
                    originalSize = fallbackSize,
                    compressedSize = fallbackSize,
                )

                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isCapturing = false,
                            capturedImagePath = originalFile.absolutePath,
                            originalImageSize = fallbackSize,
                            compressedImageSize = fallbackSize,
                            isCompressionDone = true,
                        )
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun getOutputDirectory(context: Context): File {
        val cameraDir = File(context.cacheDir, "camera").also { it.mkdirs() }
        return cameraDir
    }
}
