package com.vaibhav.mlkit.features.imagelabeling

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface ImageLabelingUiState {
    data object Idle : ImageLabelingUiState
    data object Loading : ImageLabelingUiState
    data class Success(val labels: List<ImageLabel>, val bitmap: Bitmap) : ImageLabelingUiState
    data class Error(val message: String) : ImageLabelingUiState
}

class ImageLabelingViewModel : ViewModel() {

    private val repository = ImageLabelingRepository()

    private val _uiState = MutableStateFlow<ImageLabelingUiState>(ImageLabelingUiState.Idle)
    val uiState: StateFlow<ImageLabelingUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ImageLabelingUiState.Loading
            repository.label(bitmap)
                .onSuccess { _uiState.value = ImageLabelingUiState.Success(it, bitmap) }
                .onFailure { _uiState.value = ImageLabelingUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

