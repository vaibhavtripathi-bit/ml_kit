package com.vaibhav.mlkit.features.posedetection

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlinx.coroutines.tasks.await

data class LandmarkPoint(
    val type: Int,
    val x: Float,
    val y: Float,
    val inFrameLikelihood: Float
)

data class PoseResult(
    val landmarks: List<LandmarkPoint>,
    val imageWidth: Int,
    val imageHeight: Int
)

class PoseDetectionRepository {

    private val detector = PoseDetection.getClient(
        PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.SINGLE_IMAGE_MODE)
            .build()
    )

    suspend fun detectPose(bitmap: Bitmap): Result<PoseResult?> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        val pose = detector.process(image).await()
        val landmarks = pose.allPoseLandmarks
        if (landmarks.isEmpty()) return@runCatching null
        PoseResult(
            landmarks = landmarks.map {
                LandmarkPoint(it.landmarkType, it.position.x, it.position.y, it.inFrameLikelihood)
            },
            imageWidth = bitmap.width,
            imageHeight = bitmap.height
        )
    }

    fun close() = detector.close()

    companion object {
        /** Pairs of landmark types that form skeleton bones. */
        val skeletonConnections = listOf(
            PoseLandmark.LEFT_SHOULDER to PoseLandmark.RIGHT_SHOULDER,
            PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_ELBOW,
            PoseLandmark.LEFT_ELBOW to PoseLandmark.LEFT_WRIST,
            PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_ELBOW,
            PoseLandmark.RIGHT_ELBOW to PoseLandmark.RIGHT_WRIST,
            PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_HIP,
            PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_HIP,
            PoseLandmark.LEFT_HIP to PoseLandmark.RIGHT_HIP,
            PoseLandmark.LEFT_HIP to PoseLandmark.LEFT_KNEE,
            PoseLandmark.LEFT_KNEE to PoseLandmark.LEFT_ANKLE,
            PoseLandmark.RIGHT_HIP to PoseLandmark.RIGHT_KNEE,
            PoseLandmark.RIGHT_KNEE to PoseLandmark.RIGHT_ANKLE
        )
    }
}

