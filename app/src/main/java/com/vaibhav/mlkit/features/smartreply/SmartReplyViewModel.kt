package com.vaibhav.mlkit.features.smartreply

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SmartReplyUiState {
    data object Idle : SmartReplyUiState
    data object Loading : SmartReplyUiState
    data class Success(val suggestions: List<String>) : SmartReplyUiState
    data class Error(val message: String) : SmartReplyUiState
}

class SmartReplyViewModel : ViewModel() {

    private val repository = SmartReplyRepository()

    private val _uiState = MutableStateFlow<SmartReplyUiState>(SmartReplyUiState.Idle)
    val uiState: StateFlow<SmartReplyUiState> = _uiState

    // conversation: list of (message text, isLocalUser)
    private val _conversation = MutableStateFlow<List<Pair<String, Boolean>>>(emptyList())
    val conversation: StateFlow<List<Pair<String, Boolean>>> = _conversation

    fun addMessage(text: String, isLocal: Boolean) {
        if (text.isBlank()) return
        _conversation.update { it + (text to isLocal) }
    }

    fun getSuggestions() {
        val conv = _conversation.value
        if (conv.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = SmartReplyUiState.Loading
            repository.getSuggestions(conv)
                .onSuccess { _uiState.value = SmartReplyUiState.Success(it) }
                .onFailure { _uiState.value = SmartReplyUiState.Error(it.message ?: "Error") }
        }
    }

    fun reset() {
        _conversation.value = emptyList()
        _uiState.value = SmartReplyUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

