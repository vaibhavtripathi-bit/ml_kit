package com.vaibhav.mlkit.features.facemesh

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import com.google.mlkit.vision.facemesh.FaceMeshPoint
import kotlinx.coroutines.tasks.await

data class FaceMeshResult(
    val points: List<FaceMeshPoint>,
    val imageWidth: Int,
    val imageHeight: Int
)

class FaceMeshRepository {

    private val detector = FaceMeshDetection.getClient(
        FaceMeshDetectorOptions.Builder()
            .setUseCase(FaceMeshDetectorOptions.FACE_MESH)
            .build()
    )

    suspend fun detectMesh(bitmap: Bitmap): Result<List<FaceMeshResult>> = runCatching {
        val image = InputImage.fromBitmap(bitmap, 0)
        detector.process(image).await().map { mesh ->
            FaceMeshResult(
                points = mesh.allPoints,
                imageWidth = bitmap.width,
                imageHeight = bitmap.height
            )
        }
    }

    fun close() = detector.close()
}

