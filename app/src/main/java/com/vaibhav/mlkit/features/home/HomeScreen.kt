package com.vaibhav.mlkit.features.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vaibhav.mlkit.navigation.NavRoutes

data class FeatureItem(
    val title: String,
    val description: String,
    val emoji: String,
    val route: String
)

private val features = listOf(
    FeatureItem("Text Recognition", "OCR on images from gallery or camera", "📝", NavRoutes.TextRecognition.route),
    FeatureItem("Language Detection", "Identify language of any text snippet", "🌍", NavRoutes.LanguageDetection.route),
    FeatureItem("Translation", "On-device text translation (no internet needed)", "🔄", NavRoutes.Translation.route),
    FeatureItem("Smart Reply", "Auto-generate reply suggestions for a conversation", "💬", NavRoutes.SmartReply.route),
    FeatureItem("Barcode / QR", "Scan barcodes and QR codes via camera", "📷", NavRoutes.BarcodeScanner.route),
    FeatureItem("Face Detection", "Detect faces + landmarks in a photo", "😀", NavRoutes.FaceDetection.route),
    FeatureItem("Face Mesh", "468 3D face landmarks in real-time", "🧊", NavRoutes.FaceMesh.route),
    FeatureItem("Pose Detection", "Full-body skeleton pose estimation", "🏃", NavRoutes.PoseDetection.route),
    FeatureItem("Image Labeling", "Label objects and scenes in an image", "🏷️", NavRoutes.ImageLabeling.route),
    FeatureItem("Object Detection", "Detect & track objects in camera feed", "🔍", NavRoutes.ObjectDetection.route),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onFeatureClick: (String) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ML Kit Demo", fontWeight = FontWeight.Bold)
                        Text(
                            "10 Features · On-Device AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(features) { feature ->
                FeatureCard(feature = feature, onClick = { onFeatureClick(feature.route) })
            }
        }
    }
}

@Composable
private fun FeatureCard(feature: FeatureItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = feature.emoji,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

