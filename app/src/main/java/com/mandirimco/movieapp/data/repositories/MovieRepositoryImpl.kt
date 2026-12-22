package com.mandirimco.movieapp.data.repositories

import com.mandirimco.movieapp.data.models.MovieDto
import com.mandirimco.movieapp.data.source.remote.MovieRemoteDataSource
import com.mandirimco.movieapp.data.utils.extensions.toAvatarUrl
import com.mandirimco.movieapp.data.utils.extensions.toDomain
import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.domain.models.MovieDetails
import com.mandirimco.movieapp.domain.models.PageResult
import com.mandirimco.movieapp.domain.models.Review
import com.mandirimco.movieapp.domain.models.Trailer
import com.mandirimco.movieapp.domain.repositories.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class MovieRepositoryImpl(
    private val movieRemoteDataSource: MovieRemoteDataSource
): MovieRepository {

    override suspend fun getGenres(): Result<List<Genre>> = request {
        movieRemoteDataSource.getGenres().genres.map { Genre(it.id, it.name) }
    }

    override suspend fun discoverMovies(genreId: Int, page: Int): Result<PageResult<Movie>> = request {
        movieRemoteDataSource.discoverMovies(genreId, page).let { response ->
            PageResult(response.results.map(MovieDto::toDomain), response.page, response.totalPages)
        }
    }

    override suspend fun getMovie(movieId: Int): Result<MovieDetails> = request {
        movieRemoteDataSource.getMovie(movieId).toDomain()
    }

    override suspend fun getReviews(movieId: Int, page: Int): Result<PageResult<Review>> = request {
        movieRemoteDataSource.getReviews(movieId, page).let { response ->
            PageResult(response.results.map { dto ->
                Review(dto.id, dto.author ?: "Anonymous", dto.content.orEmpty(), dto.authorDetails?.rating, dto.authorDetails?.avatarPath.toAvatarUrl(), dto.createdAt.orEmpty())
            }, response.page, response.totalPages)
        }
    }

    override suspend fun getTrailer(movieId: Int): Result<Trailer?> = request {
        movieRemoteDataSource.getVideos(movieId).results
            .firstOrNull { it.site == "YouTube" && it.type == "Trailer" }
            ?.let { Trailer(it.key, it.name ?: "Official trailer") }
    }

    private suspend fun <T> request(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
        runCatching { block() }.recoverCatching { error ->
            when (error) {
                is IOException -> throw IllegalStateException("No internet connection. Please check your network and try again.")
                is HttpException -> throw IllegalStateException("TMDB request failed (${error.code()}). Please try again later.")
                else -> throw error
            }
        }
    }

}