package com.mandirimco.movieapp.domain.usecase

import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.domain.repositories.MovieRepository

class GetGenresUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(): Result<List<Genre>> = repository.getGenres()
}