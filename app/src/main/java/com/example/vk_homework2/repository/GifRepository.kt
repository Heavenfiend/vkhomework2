package com.example.vk_homework2.repository

import com.example.vk_homework2.api.RetrofitClient
import com.example.vk_homework2.model.GifItem
import com.example.vk_homework2.util.Constants

class GifRepository {

    private val apiService = RetrofitClient.apiService
    private val apiKey = Constants.GIPHY_API_KEY

    suspend fun getTrendingGifs(limit: Int, offset: Int): List<GifItem> {
        val response = apiService.getTrendingGifs(
            apiKey = apiKey,
            limit = limit,
            offset = offset,
            rating = "g"
        )

        return response.data
            .filter { it.images.fixedHeight?.url?.isNotBlank() == true }
            .map { networkEntity ->
                GifItem(
                    id = networkEntity.id,
                    title = networkEntity.title.ifEmpty { "Untitled GIF" },
                    imageUrl = networkEntity.images.fixedHeight!!.url
                )
            }
    }
}