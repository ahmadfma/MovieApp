package com.mandirimco.movieapp.domain.usecase

import com.mandirimco.movieapp.domain.models.PageResult
import com.mandirimco.movieapp.domain.models.Review
import com.mandirimco.movieapp.domain.repositories.MovieRepository

class GetMovieReviewsUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int, page: Int): Result<PageResult<Review>> {
        return repository.getReviews(movieId, page)
    }
}