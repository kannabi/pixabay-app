package com.pixabay.app.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixabay.app.common.DispatchersProvider
import com.pixabay.app.main.domain.entity.PixabayResponseEntity
import com.pixabay.app.main.domain.usecase.PixabayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImageSearchViewModel @Inject constructor(
    private val pixabayUseCase: PixabayUseCase,
    private val dispatchersProvider: DispatchersProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow<ImageSearchState>(ImageSearchState.Empty)
    val uiState: StateFlow<ImageSearchState> = _uiState.asStateFlow()

    private var loadingJob: Job? = null

    fun searchImages(query: String) {
        if (query.isBlank()) return

        _uiState.value = ImageSearchState.Loading(query)

        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            try {
                val response = pixabayUseCase.loadImages(request = query)
                _uiState.value = ImageSearchState.Data(
                    request = query,
                    data = response,
                )
            } catch (e: Exception) {
                _uiState.value = ImageSearchState.Error(
                    request = query,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = when (val state = _uiState.value) {
            is ImageSearchState.Data -> state.copy(request = query)
            is ImageSearchState.Input,
            is ImageSearchState.Error,
            ImageSearchState.Empty -> ImageSearchState.Input(query)
            is ImageSearchState.Loading -> {
                loadingJob?.cancel()
                ImageSearchState.Input(query)
            }
        }
    }
}

interface HasRequest {
    val request: String
}

sealed class ImageSearchState {

    object Empty : ImageSearchState()

    data class Input(override val request: String) : ImageSearchState(), HasRequest

    data class Loading(override val request: String) : ImageSearchState(), HasRequest

    data class Data(override val request: String, val data: PixabayResponseEntity) : ImageSearchState(), HasRequest

    data class Error(override val request: String, val error: String) : ImageSearchState(), HasRequest
}