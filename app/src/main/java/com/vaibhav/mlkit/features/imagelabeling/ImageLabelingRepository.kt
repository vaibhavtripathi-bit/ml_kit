package com.vaibhav.mlkit.features.imagelabeling

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await

data class ImageLabel(val text: String, val confidence: Float)

class ImageLabelingRepository {

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.65f)
            .build()
    )

    suspend fun label(bitmap: Bitmap): Result<List<ImageLabel>> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        labeler.process(image).await()
            .sortedByDescending { it.confidence }
            .map { ImageLabel(it.text, it.confidence) }
    }

    fun close() = labeler.close()
}

