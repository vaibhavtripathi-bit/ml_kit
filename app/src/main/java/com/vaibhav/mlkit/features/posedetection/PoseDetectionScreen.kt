package com.vaibhav.mlkit.features.posedetection

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.image.rememberImagePicker
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

@Composable
fun PoseDetectionScreen(
    onBack: () -> Unit,
    vm: PoseDetectionViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val pickImage = rememberImagePicker { bitmap -> bitmap?.let { vm.process(it) } }

    FeatureScaffold(title = "Pose Detection", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Detects 33 full-body pose landmarks and draws skeleton lines. Best with full-body photos.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = pickImage) { Text("Pick Image") }

            when (val state = uiState) {
                is PoseDetectionUiState.Loading -> LoadingIndicator()
                is PoseDetectionUiState.Success -> {
                    val bmp = state.bitmap
                    if (state.pose == null) {
                        Text("No pose detected. Try a full-body photo.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        val landmarkMap = state.pose.landmarks.associateBy { it.type }
                        Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.matchParentSize()
                            )
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val scaleX = size.width / bmp.width
                                val scaleY = size.height / bmp.height

                                // Draw skeleton connections
                                PoseDetectionRepository.skeletonConnections.forEach { (startType, endType) ->
                                    val start = landmarkMap[startType] ?: return@forEach
                                    val end = landmarkMap[endType] ?: return@forEach
                                    if (start.inFrameLikelihood > 0.5f && end.inFrameLikelihood > 0.5f) {
                                        drawLine(
                                            color = Color.Yellow,
                                            start = Offset(start.x * scaleX, start.y * scaleY),
                                            end = Offset(end.x * scaleX, end.y * scaleY),
                                            strokeWidth = 5f
                                        )
                                    }
                                }

                                // Draw landmark dots
                                state.pose.landmarks.forEach { lm ->
                                    if (lm.inFrameLikelihood > 0.5f) {
                                        drawCircle(
                                            color = Color.Red,
                                            radius = 8f,
                                            center = Offset(lm.x * scaleX, lm.y * scaleY)
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            "${state.pose.landmarks.size} landmarks detected",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                is PoseDetectionUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

