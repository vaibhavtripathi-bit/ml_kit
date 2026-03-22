package com.vaibhav.mlkit.features.textrecognition

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.image.rememberImagePicker
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

@Composable
fun TextRecognitionScreen(
    onBack: () -> Unit,
    vm: TextRecognitionViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    var selectedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val pickImage = rememberImagePicker { bitmap ->
        selectedBitmap = bitmap
        bitmap?.let { vm.process(it) }
    }

    FeatureScaffold(title = "Text Recognition (OCR)", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Pick an image containing text. ML Kit will extract all readable text on-device.",
                style = MaterialTheme.typography.bodyMedium
            )

            Button(onClick = pickImage) { Text("Pick Image from Gallery") }

            selectedBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Selected image",
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
            }

            when (val state = uiState) {
                is TextRecognitionUiState.Loading -> LoadingIndicator()
                is TextRecognitionUiState.Success -> ResultCard(text = state.text)
                is TextRecognitionUiState.Error -> Text(
                    "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
                else -> {}
            }
        }
    }
}

@Composable
private fun ResultCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Recognised Text", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(8.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

