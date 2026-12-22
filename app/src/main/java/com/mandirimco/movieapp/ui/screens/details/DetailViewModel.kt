package com.mandirimco.movieapp.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mandirimco.movieapp.di.AppContainer
import com.mandirimco.movieapp.domain.models.MovieDetails
import com.mandirimco.movieapp.domain.models.Review
import com.mandirimco.movieapp.domain.models.Trailer
import com.mandirimco.movieapp.domain.usecase.GetMovieDetailUseCase
import com.mandirimco.movieapp.domain.usecase.GetMovieReviewsUseCase
import com.mandirimco.movieapp.domain.usecase.GetMovieTrailerUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MovieDetailsUiState(
    val isLoading: Boolean = true,
    val movie: MovieDetails? = null,
    val trailer: Trailer? = null,
    val error: String? = null,
)

data class ReviewsUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val reviews: List<Review> = emptyList(),
    val page: Int = 0,
    val canLoadMore: Boolean = true,
    val error: String? = null,
)

class DetailViewModel(
    private val getMovieDetails: GetMovieDetailUseCase = AppContainer.getMovieDetailUseCase,
    private val getMovieTrailer: GetMovieTrailerUseCase = AppContainer.getMovieTrailerUseCase,
    private val getMovieReviews: GetMovieReviewsUseCase = AppContainer.getMovieReviewsUseCase,
) : ViewModel() {
    private val _detailsState = MutableStateFlow(MovieDetailsUiState())
    val detailsState: StateFlow<MovieDetailsUiState> = _detailsState.asStateFlow()
    private val _reviewsState = MutableStateFlow(ReviewsUiState())
    val reviewsState: StateFlow<ReviewsUiState> = _reviewsState.asStateFlow()
    private var movieId: Int? = null

    fun loadMovie(selectedMovieId: Int, forceRefresh: Boolean = false) {
        if (movieId == selectedMovieId && _detailsState.value.movie != null && !forceRefresh) return
        movieId = selectedMovieId
        _detailsState.value = MovieDetailsUiState(isLoading = true)
        _reviewsState.value = ReviewsUiState(isLoading = true)
        loadDetails(selectedMovieId)
        loadReviews(forceRefresh = true)
    }

    fun loadNextReviewsPage() {
        val state = _reviewsState.value
        if (movieId == null || state.isLoading || state.isLoadingMore || !state.canLoadMore) return
        loadReviews(page = state.page + 1, replace = false)
    }

    fun retryReviews() = loadReviews(forceRefresh = true)

    private fun loadDetails(selectedMovieId: Int) = viewModelScope.launch {
        getMovieDetails(selectedMovieId).fold(
            onSuccess = { movie ->
                _detailsState.value = _detailsState.value.copy(isLoading = false, movie = movie)
                getMovieTrailer(selectedMovieId).onSuccess { trailer -> _detailsState.value = _detailsState.value.copy(trailer = trailer) }
            },
            onFailure = { _detailsState.value = MovieDetailsUiState(isLoading = false, error = it.message) },
        )
    }

    private fun loadReviews(forceRefresh: Boolean = false, page: Int = 1, replace: Boolean = true) {
        val selectedMovieId = movieId ?: return
        if (!forceRefresh && _reviewsState.value.reviews.isNotEmpty() && replace) return
        viewModelScope.launch {
            _reviewsState.value = _reviewsState.value.copy(isLoading = replace, isLoadingMore = !replace, error = null)
            getMovieReviews(selectedMovieId, page).fold(
                onSuccess = { result ->
                    _reviewsState.value = ReviewsUiState(
                        isLoading = false,
                        reviews = if (replace) result.items else _reviewsState.value.reviews + result.items,
                        page = result.page,
                        canLoadMore = result.hasNextPage,
                    )
                },
                onFailure = { error -> _reviewsState.value = _reviewsState.value.copy(isLoading = false, isLoadingMore = false, error = error.message) },
            )
        }
    }
}
