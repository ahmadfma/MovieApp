package com.mandirimco.movieapp.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mandirimco.movieapp.ui.screens.genres.GenresScreen
import com.mandirimco.movieapp.ui.screens.details.DetailScreen
import com.mandirimco.movieapp.ui.screens.movies.MoviesScreen

private object Route {
    const val genres = "genres"
    const val movies = "movies/{genreId}/{genreName}"
    const val Details = "details/{movieId}"

    fun movies(genreId: Int, genreName: String) = "movies/$genreId/${Uri.encode(genreName)}"

    fun details(movieId: Int) = "details/$movieId"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Route.genres) {
        composable(Route.genres) {
            GenresScreen(
                onGenreSelected = {
                    navController.navigate(Route.movies(it.id, it.name))
                })
        }
        composable(Route.movies) { entry ->
            val genreId = entry.arguments?.getString("genreId")?.toIntOrNull() ?: return@composable
            MoviesScreen(
                genreId,
                Uri.decode(entry.arguments?.getString("genreName").orEmpty()),
                onBack = navController::popBackStack,
                onMovieSelected = {
                    navController.navigate(
                        Route.details(it)
                    )
                })
        }
        composable(Route.Details) { entry ->
            val movieId = entry.arguments?.getString("movieId")?.toIntOrNull() ?: return@composable
            DetailScreen(movieId, onBack = navController::popBackStack)
        }
    }
}