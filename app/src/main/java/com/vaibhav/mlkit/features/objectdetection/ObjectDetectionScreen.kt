package com.vaibhav.mlkit.features.objectdetection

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.image.rememberImagePicker
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

private val boxColors = listOf(Color.Red, Color.Blue, Color.Magenta, Color.Cyan, Color.Green)

@Composable
fun ObjectDetectionScreen(
    onBack: () -> Unit,
    vm: ObjectDetectionViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val pickImage = rememberImagePicker { bitmap -> bitmap?.let { vm.process(it) } }

    FeatureScaffold(title = "Object Detection & Tracking", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Detects and classifies up to 5 objects per image with bounding boxes.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = pickImage) { Text("Pick Image") }

            when (val state = uiState) {
                is ObjectDetectionUiState.Loading -> LoadingIndicator()
                is ObjectDetectionUiState.Success -> {
                    val bmp = state.bitmap
                    Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.matchParentSize()
                        )
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val scaleX = size.width / bmp.width
                            val scaleY = size.height / bmp.height
                            state.objects.forEachIndexed { idx, obj ->
                                val color = boxColors[idx % boxColors.size]
                                val r = obj.boundingBox
                                drawRect(
                                    color = color,
                                    topLeft = Offset(r.left * scaleX, r.top * scaleY),
                                    size = Size(r.width() * scaleX, r.height() * scaleY),
                                    style = Stroke(width = 5f)
                                )
                                val label = obj.labels.firstOrNull()?.let {
                                    "${it.first} ${(it.second * 100).toInt()}%"
                                } ?: "Object ${idx + 1}"
                                drawIntoCanvas { canvas ->
                                    val paint = android.graphics.Paint().apply {
                                        textSize = 36f
                                        this.color = android.graphics.Color.WHITE
                                        setShadowLayer(3f, 1f, 1f, android.graphics.Color.BLACK)
                                    }
                                    canvas.nativeCanvas.drawText(
                                        label,
                                        r.left * scaleX + 4f,
                                        r.top * scaleY - 8f,
                                        paint
                                    )
                                }
                            }
                        }
                    }

                    if (state.objects.isEmpty()) {
                        Text("No objects detected.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Detected ${state.objects.size} object(s)", style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(8.dp))
                                state.objects.forEachIndexed { idx, obj ->
                                    val color = boxColors[idx % boxColors.size]
                                    Text(
                                        "■ Object ${idx + 1}: " + (obj.labels.firstOrNull()?.let {
                                            "${it.first} (${(it.second * 100).toInt()}%)"
                                        } ?: "Unlabeled"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = color
                                    )
                                }
                            }
                        }
                    }
                }
                is ObjectDetectionUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

