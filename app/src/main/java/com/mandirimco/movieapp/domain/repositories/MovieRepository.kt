package com.mandirimco.movieapp.domain.repositories

import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.domain.models.MovieDetails
import com.mandirimco.movieapp.domain.models.PageResult
import com.mandirimco.movieapp.domain.models.Review
import com.mandirimco.movieapp.domain.models.Trailer

interface MovieRepository {

    suspend fun getGenres(): Result<List<Genre>>

    suspend fun discoverMovies(genreId: Int, page: Int): Result<PageResult<Movie>>

    suspend fun getMovie(movieId: Int): Result<MovieDetails>

    suspend fun getReviews(movieId: Int, page: Int): Result<PageResult<Review>>

    suspend fun getTrailer(movieId: Int): Result<Trailer?>

}