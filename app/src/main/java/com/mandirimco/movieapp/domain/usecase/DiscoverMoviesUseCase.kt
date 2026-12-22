package com.mandirimco.movieapp.domain.usecase

import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.domain.models.PageResult
import com.mandirimco.movieapp.domain.repositories.MovieRepository

class DiscoverMoviesUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(genreId: Int, page: Int): Result<PageResult<Movie>> {
        return repository.discoverMovies(genreId, page)
    }
}