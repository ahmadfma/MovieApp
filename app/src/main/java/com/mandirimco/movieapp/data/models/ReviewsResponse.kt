package com.mandirimco.movieapp.data.models

import com.google.gson.annotations.SerializedName

data class ReviewsResponse(
    val page: Int,
    val results: List<ReviewDto>,
    @SerializedName("total_pages") val totalPages: Int,
)


data class ReviewDto(
    val id: String,
    val author: String?,
    val content: String?,
    @SerializedName("author_details") val authorDetails: AuthorDetailsDto?,
    @SerializedName("created_at") val createdAt: String?,
)


data class AuthorDetailsDto(
    val rating: Double?,
    @SerializedName("avatar_path") val avatarPath: String?,
)
