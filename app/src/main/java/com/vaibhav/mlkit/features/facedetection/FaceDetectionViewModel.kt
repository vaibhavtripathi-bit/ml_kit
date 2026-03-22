package com.vaibhav.mlkit.features.facedetection

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface FaceDetectionUiState {
    data object Idle : FaceDetectionUiState
    data object Loading : FaceDetectionUiState
    data class Success(val faces: List<FaceInfo>, val bitmap: Bitmap) : FaceDetectionUiState
    data class Error(val message: String) : FaceDetectionUiState
}

class FaceDetectionViewModel : ViewModel() {

    private val repository = FaceDetectionRepository()

    private val _uiState = MutableStateFlow<FaceDetectionUiState>(FaceDetectionUiState.Idle)
    val uiState: StateFlow<FaceDetectionUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = FaceDetectionUiState.Loading
            repository.detectFaces(bitmap)
                .onSuccess { _uiState.value = FaceDetectionUiState.Success(it, bitmap) }
                .onFailure { _uiState.value = FaceDetectionUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

