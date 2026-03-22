package com.vaibhav.mlkit.features.barcode

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface BarcodeScannerUiState {
    data object Scanning : BarcodeScannerUiState
    data class Found(val results: List<BarcodeResult>) : BarcodeScannerUiState
    data class Error(val message: String) : BarcodeScannerUiState
}

class BarcodeScannerViewModel : ViewModel() {

    private val repository = BarcodeScannerRepository()

    private val _uiState = MutableStateFlow<BarcodeScannerUiState>(BarcodeScannerUiState.Scanning)
    val uiState: StateFlow<BarcodeScannerUiState> = _uiState

    private var isProcessing = false

    fun processFrame(bitmap: Bitmap) {
        if (isProcessing) return
        isProcessing = true
        viewModelScope.launch {
            try {
                repository.scan(bitmap)
                    .onSuccess { results ->
                        if (results.isNotEmpty()) _uiState.value = BarcodeScannerUiState.Found(results)
                        else _uiState.value = BarcodeScannerUiState.Scanning
                    }
                    .onFailure { _uiState.value = BarcodeScannerUiState.Error(it.message ?: "Error") }
            } finally {
                isProcessing = false
            }
        }
    }

    fun reset() { _uiState.value = BarcodeScannerUiState.Scanning }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

