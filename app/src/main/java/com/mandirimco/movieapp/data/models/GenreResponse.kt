package com.mandirimco.movieapp.data.models

data class GenreResponse(
    val genres: List<GenreDto>
)

data class GenreDto(
    val id: Int,
    val name: String,
)