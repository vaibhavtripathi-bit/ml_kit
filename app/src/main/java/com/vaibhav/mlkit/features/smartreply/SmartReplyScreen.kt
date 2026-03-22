package com.vaibhav.mlkit.features.smartreply

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaibhav.mlkit.core.ui.FeatureScaffold
import com.vaibhav.mlkit.core.ui.LoadingIndicator

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartReplyScreen(
    onBack: () -> Unit,
    vm: SmartReplyViewModel = viewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val conversation by vm.conversation.collectAsState()
    var messageText by remember { mutableStateOf("") }
    var isLocalUser by remember { mutableStateOf(false) }

    FeatureScaffold(title = "Smart Reply", onBack = onBack) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Build a conversation, then tap 'Get Suggestions'. ML Kit will propose replies for the local user.",
                style = MaterialTheme.typography.bodySmall
            )

            // Conversation thread
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(conversation) { (msg, isLocal) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isLocal) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isLocal) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(msg, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Suggestions
            when (val state = uiState) {
                is SmartReplyUiState.Loading -> LoadingIndicator()
                is SmartReplyUiState.Success -> if (state.suggestions.isNotEmpty()) {
                    Text("Suggestions:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        state.suggestions.forEach { suggestion ->
                            SuggestionChip(
                                onClick = {
                                    vm.addMessage(suggestion, isLocal = true)
                                    vm.getSuggestions()
                                },
                                label = { Text(suggestion) }
                            )
                        }
                    }
                } else {
                    Text("No suggestions available.", style = MaterialTheme.typography.bodySmall)
                }
                is SmartReplyUiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                else -> {}
            }

            // Input area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text(if (isLocalUser) "You" else "Remote") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Button(
                        onClick = {
                            vm.addMessage(messageText, isLocal = isLocalUser)
                            messageText = ""
                        },
                        enabled = messageText.isNotBlank()
                    ) { Text("Send") }
                    OutlinedButton(onClick = { isLocalUser = !isLocalUser }) {
                        Text(if (isLocalUser) "You" else "Remote")
                    }
                }
            }

            Row(modifier = Modifier.padding(top = 8.dp)) {
                Button(
                    onClick = vm::getSuggestions,
                    enabled = conversation.isNotEmpty()
                ) { Text("Get Suggestions") }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = vm::reset) { Text("Clear") }
            }
        }
    }
}

