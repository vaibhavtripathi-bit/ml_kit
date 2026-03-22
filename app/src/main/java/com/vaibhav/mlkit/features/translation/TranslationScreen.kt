package com.vaibhav.mlkit.features.translation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
fun TranslationScreen(
    onBack: () -> Unit,
    vm: TranslationViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    var inputText by remember { mutableStateOf("") }
    var selectedSource by remember { mutableStateOf(vm.languages.first()) }
    var selectedTarget by remember { mutableStateOf(vm.languages[1]) }

    FeatureScaffold(title = "On-Device Translation", onBack = onBack) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Translates text on-device. First use downloads the language model (~15 MB).",
                style = MaterialTheme.typography.bodyMedium
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                LanguageDropdown(
                    label = "From",
                    languages = vm.languages,
                    selected = selectedSource,
                    onSelect = { selectedSource = it },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                LanguageDropdown(
                    label = "To",
                    languages = vm.languages,
                    selected = selectedTarget,
                    onSelect = { selectedTarget = it },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Text to translate") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { vm.translate(inputText, selectedSource.first, selectedTarget.first) },
                enabled = inputText.isNotBlank()
            ) { Text("Translate") }

            when (val state = uiState) {
                is TranslationUiState.DownloadingModel -> {
                    LoadingIndicator()
                    Text("Downloading language model…", style = MaterialTheme.typography.bodySmall)
                }
                is TranslationUiState.Translating -> LoadingIndicator()
                is TranslationUiState.Success -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Translation", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(state.translatedText, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                is TranslationUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageDropdown(
    label: String,
    languages: List<Pair<String, String>>,
    selected: Pair<String, String>,
    onSelect: (Pair<String, String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected.second,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            languages.forEach { lang ->
                DropdownMenuItem(
                    text = { Text(lang.second) },
                    onClick = {
                        onSelect(lang)
                        expanded = false
                    }
                )
            }
        }
    }
}

