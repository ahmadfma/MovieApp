package com.mandirimco.movieapp.ui.screens.genres

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mandirimco.movieapp.R
import com.mandirimco.movieapp.domain.models.Genre
import com.mandirimco.movieapp.ui.components.ErrorContent
import com.mandirimco.movieapp.ui.components.LoadingIndicator

@Composable
fun GenresScreen(
    onGenreSelected: (Genre) -> Unit,
    viewModel: GenresViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadGenres() }
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(28.dp))
            Text(
                stringResource(R.string.genres_brand),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black
            )
            Text(
                stringResource(R.string.genres_headline),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Black
            )
            Text(
                stringResource(R.string.genres_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            when {
                state.isLoading -> LoadingIndicator()
                state.error != null -> ErrorContent(state.error) { viewModel.loadGenres(forceRefresh = true) }
                else -> GenreGrid(state.genres, onGenreSelected)
            }
        }
    }
}

@Composable
private fun GenreGrid(genres: List<Genre>, onGenreSelected: (Genre) -> Unit) {
    LazyVerticalGrid(
        GridCells.Fixed(2),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(genres, key = Genre::id) { genre ->
            Card(
                Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clickable { onGenreSelected(genre) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("✦", color = MaterialTheme.colorScheme.primary)
                    Text(
                        genre.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
