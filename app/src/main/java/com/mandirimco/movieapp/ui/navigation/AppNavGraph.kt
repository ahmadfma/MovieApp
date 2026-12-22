package com.mandirimco.movieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mandirimco.movieapp.ui.screens.details.DetailActivity
import com.mandirimco.movieapp.ui.screens.genres.GenresActivity
import com.mandirimco.movieapp.ui.screens.movies.MoviesActivity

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
            GenresActivity()
        }
        composable(Route.movies) {
            MoviesActivity()
        }
        composable(Route.details) {
            DetailActivity()
        }
    }
}