package com.weathersnap.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles JPEG image compression while preserving acceptable quality.
 * Saves compressed image to app's internal cache directory.
 */
@Singleton
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private const val TARGET_QUALITY = 75
        private const val MAX_DIMENSION = 1920
        private const val COMPRESSED_DIR = "compressed_images"
    }

    data class CompressionResult(
        val originalPath: String,
        val compressedPath: String,
        val originalSize: Long,
        val compressedSize: Long,
    )

    /**
     * Compresses an image from the given URI.
     * Down-scales large images and reduces JPEG quality intelligently.
     * @param sourceUri URI of the original image
     * @return [CompressionResult] with paths and sizes, or null on failure
     */
    fun compress(sourceUri: Uri): CompressionResult? {
        return runCatching {
            val originalFile = File(sourceUri.path ?: return@runCatching null)
            val originalSize = originalFile.length()

            // Decode with sub-sampling to avoid OOM for very large images
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(originalFile.absolutePath, options)

            val inSampleSize = calculateInSampleSize(options, MAX_DIMENSION, MAX_DIMENSION)
            options.inJustDecodeBounds = false
            options.inSampleSize = inSampleSize

            val bitmap = BitmapFactory.decodeFile(originalFile.absolutePath, options)
                ?: return@runCatching null

            val compressedDir = File(context.cacheDir, COMPRESSED_DIR).also { it.mkdirs() }
            val compressedFile = File(compressedDir, "compressed_${System.currentTimeMillis()}.jpg")

            FileOutputStream(compressedFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, TARGET_QUALITY, out)
            }
            bitmap.recycle()

            CompressionResult(
                originalPath = originalFile.absolutePath,
                compressedPath = compressedFile.absolutePath,
                originalSize = originalSize,
                compressedSize = compressedFile.length(),
            )
        }.getOrNull()
    }

    /**
     * Deletes a temporary file at the given path. Safe to call if file doesn't exist.
     */
    fun deleteTempFile(path: String) {
        runCatching { File(path).delete() }
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int,
    ): Int {
        val (height, width) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
