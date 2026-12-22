package com.mandirimco.movieapp.data.utils.extensions

import com.mandirimco.movieapp.BuildConfig
import com.mandirimco.movieapp.data.models.MovieDetailsDto
import com.mandirimco.movieapp.data.models.MovieDto
import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.domain.models.MovieDetails

fun MovieDto.toDomain() = Movie(
    id,
    title.orEmpty(),
    overview.orEmpty(),
    posterPath.toImageUrl(),
    backdropPath.toImageUrl(),
    releaseDate.orEmpty(),
    voteAverage ?: 0.0,
    voteCount ?: 0
)

fun MovieDetailsDto.toDomain() = MovieDetails(
    id,
    title.orEmpty(),
    overview.orEmpty(),
    posterPath.toImageUrl(),
    backdropPath.toImageUrl(),
    releaseDate.orEmpty(),
    voteAverage ?: 0.0,
    voteCount ?: 0,
    runtime,
    genres.orEmpty().map { Genre(it.id, it.name) },
    tagline.orEmpty()
)

fun String?.toImageUrl(): String? = this?.let {
    "${BuildConfig.IMAGE_BASE_URL}$it"
}

fun String?.toAvatarUrl(): String? = this?.let {
    if (it.startsWith("/http")) it.drop(1) else "${BuildConfig.IMAGE_BASE_URL}$it"
}