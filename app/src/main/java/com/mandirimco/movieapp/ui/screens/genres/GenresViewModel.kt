package com.mandirimco.movieapp.ui.screens.genres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mandirimco.movieapp.di.AppContainer
import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.domain.usecase.GetGenresUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GenresUiState(
    val isLoading: Boolean = true,
    val genres: List<Genre> = emptyList(),
    val error: String? = null,
)

/** Owns only the state and actions required by the genres destination. */
class GenresViewModel(
    private val getGenres: GetGenresUseCase = AppContainer.getGenresUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(GenresUiState())
    val uiState: StateFlow<GenresUiState> = _uiState.asStateFlow()

    fun loadGenres(forceRefresh: Boolean = false) {
        if (_uiState.value.genres.isNotEmpty() && !forceRefresh) return
        viewModelScope.launch {
            _uiState.value = GenresUiState(isLoading = true)
            getGenres().fold(
                onSuccess = { _uiState.value = GenresUiState(isLoading = false, genres = it) },
                onFailure = { _uiState.value = GenresUiState(isLoading = false, error = it.message) },
            )
        }
    }
}
