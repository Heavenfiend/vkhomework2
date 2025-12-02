package com.example.vk_homework2.model

import com.google.gson.annotations.SerializedName

data class GiphyResponse(
    @SerializedName("data")
    val data: List<GifNetworkEntity>,

    @SerializedName("pagination")
    val pagination: Pagination
)

data class GifNetworkEntity(
    val id: String,
    val title: String,
    val images: ImageVariants
)

data class ImageVariants(
    @SerializedName("fixed_height")
    val fixedHeight: ImageDetails?
)

data class ImageDetails(
    val url: String
)

data class Pagination(
    @SerializedName("total_count")
    val totalCount: Int,

    @SerializedName("count")
    val count: Int,

    @SerializedName("offset")
    val offset: Int
)