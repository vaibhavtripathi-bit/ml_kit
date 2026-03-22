package com.vaibhav.mlkit.features.facemesh

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface FaceMeshUiState {
    data object Idle : FaceMeshUiState
    data object Loading : FaceMeshUiState
    data class Success(val meshes: List<FaceMeshResult>, val bitmap: Bitmap) : FaceMeshUiState
    data class Error(val message: String) : FaceMeshUiState
}

class FaceMeshViewModel : ViewModel() {

    private val repository = FaceMeshRepository()

    private val _uiState = MutableStateFlow<FaceMeshUiState>(FaceMeshUiState.Idle)
    val uiState: StateFlow<FaceMeshUiState> = _uiState

    fun process(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = FaceMeshUiState.Loading
            repository.detectMesh(bitmap)
                .onSuccess { _uiState.value = FaceMeshUiState.Success(it, bitmap) }
                .onFailure { _uiState.value = FaceMeshUiState.Error(it.message ?: "Error") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

