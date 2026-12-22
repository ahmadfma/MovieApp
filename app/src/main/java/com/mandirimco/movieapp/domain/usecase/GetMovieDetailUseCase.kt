package com.mandirimco.movieapp.domain.usecase

import com.mandirimco.movieapp.domain.models.MovieDetails
import com.mandirimco.movieapp.domain.repositories.MovieRepository

class GetMovieDetailUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int): Result<MovieDetails> {
        return repository.getMovie(movieId)
    }
}