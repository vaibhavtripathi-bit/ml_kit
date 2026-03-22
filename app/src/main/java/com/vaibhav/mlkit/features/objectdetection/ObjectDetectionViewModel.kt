package com.vaibhav.mlkit.features.objectdetection

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface ObjectDetectionUiState {
    data object Idle : ObjectDetectionUiState
    data object Loading : ObjectDetectionUiState
    data class Success(val objects: List<DetectedObject>, val bitmap: Bitmap) : ObjectDetectionUiState
    data class Error(val message: String) : ObjectDetectionUiState
}

class ObjectDetectionViewModel : ViewModel() {

    private val repository = ObjectDetectionRepository()

    private val _uiState = MutableStateFlow<ObjectDetectionUiState>(ObjectDetectionUiState.Idle)
    val uiState: StateFlow<ObjectDetectionUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ObjectDetectionUiState.Loading
            repository.detect(bitmap)
                .onSuccess { _uiState.value = ObjectDetectionUiState.Success(it, bitmap) }
                .onFailure { _uiState.value = ObjectDetectionUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

