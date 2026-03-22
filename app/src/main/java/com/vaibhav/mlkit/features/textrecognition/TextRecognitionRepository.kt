package com.vaibhav.mlkit.features.textrecognition

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * Wraps ML Kit TextRecognizer.
 * Pure repository — no Android framework dependency beyond [Bitmap].
 * Close the recognizer when done (ViewModel.onCleared).
 */
class TextRecognitionRepository {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun recognizeText(bitmap: Bitmap): Result<String> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        val result = recognizer.process(image).await()
        result.text.ifBlank { "No text detected." }
    }

    fun close() = recognizer.close()
}

