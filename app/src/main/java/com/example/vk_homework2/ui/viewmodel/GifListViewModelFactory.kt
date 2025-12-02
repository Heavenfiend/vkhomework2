package com.example.vk_homework2.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.vk_homework2.repository.GifRepository

class GifListViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GifListViewModel::class.java)) {
            return GifListViewModel(GifRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}