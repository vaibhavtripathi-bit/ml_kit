package com.vaibhav.mlkit.features.textrecognition

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface TextRecognitionUiState {
    data object Idle : TextRecognitionUiState
    data object Loading : TextRecognitionUiState
    data class Success(val text: String) : TextRecognitionUiState
    data class Error(val message: String) : TextRecognitionUiState
}

class TextRecognitionViewModel : ViewModel() {

    private val repository = TextRecognitionRepository()

    private val _uiState = MutableStateFlow<TextRecognitionUiState>(TextRecognitionUiState.Idle)
    val uiState: StateFlow<TextRecognitionUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = TextRecognitionUiState.Loading
            repository.recognizeText(bitmap)
                .onSuccess { _uiState.value = TextRecognitionUiState.Success(it) }
                .onFailure { _uiState.value = TextRecognitionUiState.Error(it.message ?: "Unknown error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

