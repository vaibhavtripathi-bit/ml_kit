package com.vaibhav.mlkit.features.languagedetection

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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

@Composable
fun LanguageDetectionScreen(
    onBack: () -> Unit,
    vm: LanguageDetectionViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }

    FeatureScaffold(title = "Language Detection", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Type or paste text below. ML Kit will identify the language on-device.",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Enter text") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { vm.detect(inputText) },
                enabled = inputText.isNotBlank()
            ) {
                Text("Detect Language")
            }

            when (val state = uiState) {
                is LanguageDetectionUiState.Loading -> LoadingIndicator()
                is LanguageDetectionUiState.Success -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "Top language: ${state.topLanguage.uppercase()}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("All candidates:", style = MaterialTheme.typography.labelMedium)
                            state.candidates.forEach { (lang, conf) ->
                                Column(modifier = Modifier.padding(top = 4.dp)) {
                                    Text("$lang — ${(conf * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                                    LinearProgressIndicator(
                                        progress = { conf },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
                is LanguageDetectionUiState.Error -> Text(
                    "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
                else -> {}
            }
        }
    }
}

