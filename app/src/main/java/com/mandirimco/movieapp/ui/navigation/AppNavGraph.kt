package com.mandirimco.movieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mandirimco.movieapp.ui.screens.genres.GenresScreen
import com.mandirimco.movieapp.ui.screens.details.DetailScreen
import com.mandirimco.movieapp.ui.screens.movies.MoviesScreen

private object Route {
    const val genres = "genres"
    const val movies = "movies"
    const val details = "details"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Route.genres) {
        composable(Route.genres) {
            GenresScreen(
                { selectedGenre ->

                }
            )
        }
        composable(Route.movies) {
            MoviesScreen()
        }
        composable(Route.details) {
            DetailScreen()
        }
    }
}