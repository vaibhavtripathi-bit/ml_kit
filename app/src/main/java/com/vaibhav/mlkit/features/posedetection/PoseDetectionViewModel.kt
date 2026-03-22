package com.vaibhav.mlkit.features.posedetection

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface PoseDetectionUiState {
    data object Idle : PoseDetectionUiState
    data object Loading : PoseDetectionUiState
    data class Success(val pose: PoseResult?, val bitmap: Bitmap) : PoseDetectionUiState
    data class Error(val message: String) : PoseDetectionUiState
}

class PoseDetectionViewModel : ViewModel() {

    private val repository = PoseDetectionRepository()

    private val _uiState = MutableStateFlow<PoseDetectionUiState>(PoseDetectionUiState.Idle)
    val uiState: StateFlow<PoseDetectionUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = PoseDetectionUiState.Loading
            repository.detectPose(bitmap)
                .onSuccess { _uiState.value = PoseDetectionUiState.Success(it, bitmap) }
                .onFailure { _uiState.value = PoseDetectionUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

