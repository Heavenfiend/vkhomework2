// ui.viewmodel/GifListViewModel.kt
package com.example.vk_homework2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vk_homework2.model.GifItem
import com.example.vk_homework2.repository.GifRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class GifUiState { // состояние UI
    object Loading : GifUiState()
    object LoadingMore : GifUiState()
    data class Success(val gifs: List<GifItem>, val hasMore: Boolean) : GifUiState()
    object Error : GifUiState()
}

class GifListViewModel(
    private val repository: GifRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<GifUiState>(GifUiState.Loading)
    val uiState: StateFlow<GifUiState> = _uiState

    private var offset = 0
    private val limit = 20
    private var allGifs = mutableListOf<GifItem>()
    private var isLoadingMore = false

    init {
        loadGifs()
    }

    private fun loadGifs() {

        if (isLoadingMore && _uiState.value !is GifUiState.Loading) {
            return
        }

        isLoadingMore = true

        viewModelScope.launch {
            try {
                val newGifs = repository.getTrendingGifs(limit, offset)
                val hasMore = newGifs.size == limit && offset < 499

                allGifs.addAll(newGifs)
                offset += newGifs.size

                val currentState = _uiState.value
                val newState = when (currentState) {
                    is GifUiState.Loading -> {
                        GifUiState.Success(allGifs.toList(), hasMore)
                    }
                    is GifUiState.LoadingMore,
                    is GifUiState.Success -> {
                        GifUiState.Success(allGifs.toList(), hasMore)
                    }
                    else -> {

                        GifUiState.Success(allGifs.toList(), hasMore)
                    }
                }

                _uiState.value = newState
            } catch (e: Exception) {

                isLoadingMore = false

                val currentState = _uiState.value
                _uiState.value = if (currentState is GifUiState.Success) {

                    GifUiState.Success(currentState.gifs, currentState.hasMore)
                } else {
                    GifUiState.Error
                }
            } finally {

                if (_uiState.value !is GifUiState.Loading) {
                    isLoadingMore = false
                }
            }
        }
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (currentState is GifUiState.Success && currentState.hasMore && !isLoadingMore) {
            _uiState.value = GifUiState.LoadingMore
            loadGifs()
        }
    }

    fun retry() {
        _uiState.value = GifUiState.Loading
        offset = 0
        allGifs.clear()
        isLoadingMore = false
        loadGifs()
    }
}