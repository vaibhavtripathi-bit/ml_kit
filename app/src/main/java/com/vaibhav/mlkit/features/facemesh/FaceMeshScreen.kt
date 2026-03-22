package com.vaibhav.mlkit.features.facemesh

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
fun FaceMeshScreen(
    onBack: () -> Unit,
    vm: FaceMeshViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val pickImage = rememberImagePicker { bitmap -> bitmap?.let { vm.process(it) } }

    FeatureScaffold(title = "Face Mesh (468 Landmarks)", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Detects 468 3D facial landmarks. Pick a clear front-facing photo for best results.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "⚠️ This feature uses a beta ML Kit API.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary
            )
            Button(onClick = pickImage) { Text("Pick Image") }

            when (val state = uiState) {
                is FaceMeshUiState.Loading -> LoadingIndicator()
                is FaceMeshUiState.Success -> {
                    val bmp = state.bitmap
                    Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.matchParentSize()
                        )
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val scaleX = size.width / bmp.width
                            val scaleY = size.height / bmp.height
                            state.meshes.forEach { mesh ->
                                mesh.points.forEach { pt ->
                                    drawCircle(
                                        color = Color.Green,
                                        radius = 3f,
                                        center = Offset(pt.position.x * scaleX, pt.position.y * scaleY)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        "${state.meshes.size} face(s) · ${state.meshes.sumOf { it.points.size }} total points",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                is FaceMeshUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

