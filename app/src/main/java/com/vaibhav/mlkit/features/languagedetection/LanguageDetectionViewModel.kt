package com.vaibhav.mlkit.features.languagedetection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface LanguageDetectionUiState {
    data object Idle : LanguageDetectionUiState
    data object Loading : LanguageDetectionUiState
    data class Success(
        val topLanguage: String,
        val candidates: List<Pair<String, Float>>
    ) : LanguageDetectionUiState
    data class Error(val message: String) : LanguageDetectionUiState
}

class LanguageDetectionViewModel : ViewModel() {

    private val repository = LanguageDetectionRepository()

    private val _uiState = MutableStateFlow<LanguageDetectionUiState>(LanguageDetectionUiState.Idle)
    val uiState: StateFlow<LanguageDetectionUiState> = _uiState

    fun detect(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _uiState.value = LanguageDetectionUiState.Loading
            val topResult = repository.detectLanguage(text)
            val candidatesResult = repository.detectPossibleLanguages(text)
            if (topResult.isSuccess) {
                _uiState.value = LanguageDetectionUiState.Success(
                    topLanguage = topResult.getOrDefault("und"),
                    candidates = candidatesResult.getOrDefault(emptyList())
                )
            } else {
                _uiState.value = LanguageDetectionUiState.Error(topResult.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

