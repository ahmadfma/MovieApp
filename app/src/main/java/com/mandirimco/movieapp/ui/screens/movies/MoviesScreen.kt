package com.mandirimco.movieapp.ui.screens.movies

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mandirimco.movieapp.R
import com.mandirimco.movieapp.domain.models.Movie
import com.mandirimco.movieapp.ui.components.AppTopBar
import com.mandirimco.movieapp.ui.components.ErrorContent
import com.mandirimco.movieapp.ui.components.InlineRetry
import com.mandirimco.movieapp.ui.components.LoadingIndicator
import com.mandirimco.movieapp.ui.components.Rating

@Composable
fun MoviesScreen(
    genreId: Int,
    genreName: String,
    onBack: () -> Unit,
    onMovieSelected: (Int) -> Unit,
    viewModel: MoviesViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: 0) >= state.movies.lastIndex - 3
        }
    }
    LaunchedEffect(genreId) { viewModel.loadMovies(genreId) }
    LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) viewModel.loadNextPage() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        AppTopBar(genreName, onBack)
        when {
            state.isLoading -> LoadingIndicator()
            state.error != null && state.movies.isEmpty() -> ErrorContent(state.error) {
                viewModel.loadMovies(
                    genreId,
                    forceRefresh = true
                )
            }

            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(state.movies, key = Movie::id) { MovieRow(it) { onMovieSelected(it.id) } }
                item {
                    if (state.isLoadingMore) LoadingIndicator(Modifier.padding(12.dp)) else if (state.error != null) InlineRetry(
                        state.error,
                        viewModel::loadNextPage
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieRow(movie: Movie, onClick: () -> Unit) {
    Log.d("Moview", "MovieRow: $movie")
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier
                .padding(12.dp)
                .height(142.dp)
        ) {
            AsyncImage(
                movie.posterUrl,
                contentDescription = null,
                modifier = Modifier
                    .width(96.dp)
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentScale = ContentScale.Crop
            )
            Column(
                Modifier.padding(start = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        movie.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        movie.releaseDate.take(4)
                            .ifBlank { stringResource(R.string.release_date_unavailable) },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Rating(movie.rating, movie.voteCount)
                Text(
                    movie.overview.ifBlank { stringResource(R.string.synopsis_unavailable) },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
