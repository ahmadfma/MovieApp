package com.mandirimco.movieapp.data.network

import com.mandirimco.movieapp.data.models.GenreResponse
import com.mandirimco.movieapp.data.models.MovieDetailsDto
import com.mandirimco.movieapp.data.models.MoviesResponse
import com.mandirimco.movieapp.data.models.ReviewsResponse
import com.mandirimco.movieapp.data.models.VideosResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiDao {
    @GET("genre/movie/list")
    suspend fun getGenres(@Query("api_key") apiKey: String): GenreResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
    ): MoviesResponse

    @GET("movie/{movieId}")
    suspend fun getMovie(
        @Path("movieId") movieId: Int,
        @Query("api_key") apiKey: String,
    ): MovieDetailsDto

    @GET("movie/{movieId}/reviews")
    suspend fun getReviews(
        @Path("movieId") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("page") page: Int,
    ): ReviewsResponse

    @GET("movie/{movieId}/videos")
    suspend fun getVideos(
        @Path("movieId") movieId: Int,
        @Query("api_key") apiKey: String,
    ): VideosResponse
}