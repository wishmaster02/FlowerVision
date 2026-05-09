package com.example.flowervision.presentation.util

sealed interface UiState {
    object Success: UiState
    object Error: UiState
    object Loading: UiState
}