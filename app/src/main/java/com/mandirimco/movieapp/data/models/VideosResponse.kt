package com.mandirimco.movieapp.data.models

data class VideosResponse(
    val results: List<VideoDto>,
)

data class VideoDto(
    val key: String,
    val name: String?,
    val site: String?,
    val type: String?,
)
