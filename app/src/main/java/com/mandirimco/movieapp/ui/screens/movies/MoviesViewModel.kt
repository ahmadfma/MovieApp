package com.mandirimco.movieapp.ui.screens.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mandirimco.movieapp.di.AppContainer
import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.domain.usecase.DiscoverMoviesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MoviesUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val page: Int = 0,
    val canLoadMore: Boolean = true,
    val error: String? = null,
)

class MoviesViewModel(
    private val discoverMovies: DiscoverMoviesUseCase = AppContainer.discoverMoviesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()
    private var genreId: Int? = null

    fun loadMovies(selectedGenreId: Int, forceRefresh: Boolean = false) {
        if (genreId != selectedGenreId || forceRefresh) {
            genreId = selectedGenreId
            _uiState.value = MoviesUiState(isLoading = true)
        }
        if (_uiState.value.isLoadingMore || (!_uiState.value.isLoading && !forceRefresh && _uiState.value.movies.isNotEmpty())) return
        requestPage(page = 1, replace = true)
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (genreId == null || state.isLoading || state.isLoadingMore || !state.canLoadMore) return
        requestPage(page = state.page + 1, replace = false)
    }

    private fun requestPage(page: Int, replace: Boolean) {
        val selectedGenreId = genreId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = replace, isLoadingMore = !replace, error = null)
            discoverMovies(selectedGenreId, page).fold(
                onSuccess = { result ->
                    _uiState.value = MoviesUiState(
                        isLoading = false,
                        movies = if (replace) result.items else _uiState.value.movies + result.items,
                        page = result.page,
                        canLoadMore = result.hasNextPage,
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoadingMore = false, error = error.message)
                },
            )
        }
    }
}
