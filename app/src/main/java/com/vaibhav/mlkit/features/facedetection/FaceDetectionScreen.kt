package com.vaibhav.mlkit.features.facedetection

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.image.rememberImagePicker
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

@Composable
fun FaceDetectionScreen(
    onBack: () -> Unit,
    vm: FaceDetectionViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()

    val pickImage = rememberImagePicker { bitmap -> bitmap?.let { vm.process(it) } }

    FeatureScaffold(title = "Face Detection", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Detect faces and read smile probability, eye openness and head pose.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = pickImage) { Text("Pick Image") }

            when (val state = uiState) {
                is FaceDetectionUiState.Loading -> LoadingIndicator()
                is FaceDetectionUiState.Success -> {
                    val bmp = state.bitmap
                    Box(modifier = Modifier.fillMaxWidth().height(280.dp)) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.matchParentSize()
                        )
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val scaleX = size.width / bmp.width
                            val scaleY = size.height / bmp.height
                            state.faces.forEach { face ->
                                val r = face.boundingBox
                                drawRect(
                                    color = Color.Cyan,
                                    topLeft = Offset(r.left * scaleX, r.top * scaleY),
                                    size = Size(r.width() * scaleX, r.height() * scaleY),
                                    style = Stroke(width = 4f)
                                )
                            }
                        }
                    }

                    Text("Detected ${state.faces.size} face(s)", style = MaterialTheme.typography.titleSmall)
                    state.faces.forEach { face ->
                        FaceCard(face = face)
                    }
                }
                is FaceDetectionUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

@Composable
private fun FaceCard(face: FaceInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Face #${face.index}", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            face.smileProbability?.let { Text("😊 Smile: ${(it * 100).toInt()}%") }
            face.leftEyeOpenProbability?.let { Text("👁️ Left Eye Open: ${(it * 100).toInt()}%") }
            face.rightEyeOpenProbability?.let { Text("👁️ Right Eye Open: ${(it * 100).toInt()}%") }
            Text("↔️ Head Yaw: ${"%.1f".format(face.headEulerAngleY)}°")
            Text("↻ Head Roll: ${"%.1f".format(face.headEulerAngleZ)}°")
        }
    }
}

