package com.mandirimco.movieapp.di

import com.mandirimco.movieapp.BuildConfig
import com.mandirimco.movieapp.data.network.MovieApiDao
import com.mandirimco.movieapp.data.repositories.MovieRepositoryImpl
import com.mandirimco.movieapp.data.source.remote.MovieRemoteDataSource
import com.mandirimco.movieapp.domain.repositories.MovieRepository
import com.mandirimco.movieapp.domain.usecase.DiscoverMoviesUseCase
import com.mandirimco.movieapp.domain.usecase.GetGenresUseCase
import com.mandirimco.movieapp.domain.usecase.GetMovieDetailUseCase
import com.mandirimco.movieapp.domain.usecase.GetMovieReviewsUseCase
import com.mandirimco.movieapp.domain.usecase.GetMovieTrailerUseCase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppContainer {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder().apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }.build()
    }

    private val apiDao: MovieApiDao by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApiDao::class.java)
    }

    private val movieRemoteDataSource: MovieRemoteDataSource by lazy { MovieRemoteDataSource(apiDao) }
    private val movieRepository: MovieRepository by lazy { MovieRepositoryImpl(movieRemoteDataSource) }

    val getGenresUseCase: GetGenresUseCase by lazy { GetGenresUseCase(movieRepository) }
    val discoverMoviesUseCase: DiscoverMoviesUseCase by lazy { DiscoverMoviesUseCase(movieRepository) }
    val getMovieDetailUseCase: GetMovieDetailUseCase by lazy { GetMovieDetailUseCase(movieRepository) }
    val getMovieReviewsUseCase: GetMovieReviewsUseCase by lazy { GetMovieReviewsUseCase(movieRepository) }
    val getMovieTrailerUseCase: GetMovieTrailerUseCase by lazy { GetMovieTrailerUseCase(movieRepository) }

}