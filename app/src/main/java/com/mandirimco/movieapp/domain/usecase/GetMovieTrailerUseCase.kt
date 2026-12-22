package com.mandirimco.movieapp.domain.usecase

import com.mandirimco.movieapp.domain.models.Trailer
import com.mandirimco.movieapp.domain.repositories.MovieRepository

class GetMovieTrailerUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int): Result<Trailer?> {
        return repository.getTrailer(movieId)
    }
}