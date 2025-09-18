package com.revolut.prepare.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.revolut.prepare.main.domain.entity.PixabayResponseEntity
import com.revolut.prepare.main.domain.usecase.PixabayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageSearchViewModel @Inject constructor(
    private val pixabayUseCase: PixabayUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImageSearchUiState())
    val uiState: StateFlow<ImageSearchUiState> = _uiState.asStateFlow()

    fun searchImages(query: String) {
        if (query.isBlank()) return

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                val response = pixabayUseCase.loadImages(refresh = true, request = query)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    images = response,
                    searchQuery = query
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ImageSearchUiState(
    val isLoading: Boolean = false,
    val images: PixabayResponseEntity? = null,
    val searchQuery: String = "",
    val error: String? = null
)