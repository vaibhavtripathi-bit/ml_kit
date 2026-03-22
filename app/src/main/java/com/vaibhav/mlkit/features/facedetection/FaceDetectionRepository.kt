package com.vaibhav.mlkit.features.facedetection

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.tasks.await

data class FaceInfo(
    val index: Int,
    val smileProbability: Float?,
    val leftEyeOpenProbability: Float?,
    val rightEyeOpenProbability: Float?,
    val headEulerAngleY: Float,
    val headEulerAngleZ: Float,
    val boundingBox: android.graphics.Rect
)

class FaceDetectionRepository {

    private val detector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
    )

    suspend fun detectFaces(bitmap: Bitmap): Result<List<FaceInfo>> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        detector.process(image).await().mapIndexed { index, face -> face.toInfo(index) }
    }

    private fun Face.toInfo(index: Int) = FaceInfo(
        index = index + 1,
        smileProbability = smilingProbability,
        leftEyeOpenProbability = leftEyeOpenProbability,
        rightEyeOpenProbability = rightEyeOpenProbability,
        headEulerAngleY = headEulerAngleY,
        headEulerAngleZ = headEulerAngleZ,
        boundingBox = boundingBox
    )

    fun close() = detector.close()
}

