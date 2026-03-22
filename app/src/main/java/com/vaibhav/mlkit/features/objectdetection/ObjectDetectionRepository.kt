package com.vaibhav.mlkit.features.objectdetection

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import kotlinx.coroutines.tasks.await

data class DetectedObject(
    val trackingId: Int?,
    val labels: List<Pair<String, Float>>,
    val boundingBox: Rect
)

class ObjectDetectionRepository {

    private val detector = ObjectDetection.getClient(
        ObjectDetectorOptions.Builder()
            .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
            .enableMultipleObjects()
            .enableClassification()
            .build()
    )

    suspend fun detect(bitmap: Bitmap): Result<List<DetectedObject>> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        detector.process(image).await().map { obj ->
            DetectedObject(
                trackingId = obj.trackingId,
                labels = obj.labels.map { it.text to it.confidence },
                boundingBox = obj.boundingBox
            )
        }
    }

    fun close() = detector.close()
}

