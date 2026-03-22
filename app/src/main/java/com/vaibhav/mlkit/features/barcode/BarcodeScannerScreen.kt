package com.vaibhav.mlkit.features.barcode

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.camera.CameraPermissionWrapper
import com.vaibhav.mlkit.core.camera.CameraPreview
import com.vaibhav.mlkit.core.ui.FeatureScaffold

@Composable
fun BarcodeScannerScreen(
    onBack: () -> Unit,
    vm: BarcodeScannerViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()

    FeatureScaffold(title = "Barcode & QR Scanner", onBack = onBack) {
        CameraPermissionWrapper {
            Box(modifier = Modifier.fillMaxSize()) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    onFrameCaptured = { imageProxy ->
                        // CameraX built-in toBitmap() correctly handles YUV_420_888
                        val bitmap = imageProxy.toBitmap()
                        imageProxy.close()
                        vm.processFrame(bitmap)
                    }
                )

                // Result overlay at the bottom
                when (val state = uiState) {
                    is BarcodeScannerUiState.Found -> {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                state.results.forEach { result ->
                                    Text("📦 ${result.format} · ${result.valueType}", style = MaterialTheme.typography.labelMedium)
                                    Text(result.rawValue, style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.height(8.dp))
                                }
                                Button(onClick = vm::reset, modifier = Modifier.align(Alignment.End)) {
                                    Text("Scan Again")
                                }
                            }
                        }
                    }
                    is BarcodeScannerUiState.Error -> {
                        Text(
                            "Error: ${state.message}",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                        )
                    }
                    is BarcodeScannerUiState.Scanning -> {
                        Text(
                            "Point camera at a barcode or QR code…",
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}


