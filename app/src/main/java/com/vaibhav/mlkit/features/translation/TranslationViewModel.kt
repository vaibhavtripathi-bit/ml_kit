package com.vaibhav.mlkit.features.translation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface TranslationUiState {
    data object Idle : TranslationUiState
    data object DownloadingModel : TranslationUiState
    data object Translating : TranslationUiState
    data class Success(val translatedText: String) : TranslationUiState
    data class Error(val message: String) : TranslationUiState
}

class TranslationViewModel : ViewModel() {

    private val repository = TranslationRepository()

    private val _uiState = MutableStateFlow<TranslationUiState>(TranslationUiState.Idle)
    val uiState: StateFlow<TranslationUiState> = _uiState

    val languages = TranslationRepository.supportedLanguages

    fun translate(text: String, sourceCode: String, targetCode: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.switchLanguages(sourceCode, targetCode)
            _uiState.value = TranslationUiState.DownloadingModel
            repository.ensureModelDownloaded()
                .onFailure {
                    _uiState.value = TranslationUiState.Error("Model download failed: ${it.message}")
                    return@launch
                }
            _uiState.value = TranslationUiState.Translating
            repository.translate(text)
                .onSuccess { _uiState.value = TranslationUiState.Success(it) }
                .onFailure { _uiState.value = TranslationUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

