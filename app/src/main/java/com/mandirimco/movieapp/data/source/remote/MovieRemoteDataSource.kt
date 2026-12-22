package com.mandirimco.movieapp.data.source.remote

import com.mandirimco.movieapp.BuildConfig
import com.mandirimco.movieapp.data.network.MovieApiDao

class MovieRemoteDataSource(
    private val apiDao: MovieApiDao,
    private val apiKey: String = BuildConfig.API_KEY,
) {

    suspend fun getGenres() = apiDao.getGenres(apiKey)

    suspend fun getMovie(movieId: Int) = apiDao.getMovie(movieId, apiKey)

    suspend fun getVideos(movieId: Int) = apiDao.getVideos(movieId, apiKey)

    suspend fun discoverMovies(genreId: Int, page: Int) = apiDao.discoverMovies(
        apiKey = apiKey,
        genreId = genreId,
        page = page
    )

    suspend fun getReviews(movieId: Int, page: Int) = apiDao.getReviews(
        apiKey = apiKey,
        movieId = movieId,
        page = page
    )

}