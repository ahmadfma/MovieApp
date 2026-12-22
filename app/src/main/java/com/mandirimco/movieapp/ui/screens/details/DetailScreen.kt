package com.mandirimco.movieapp.ui.screens.details

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.mandirimco.movieapp.R
import com.mandirimco.movieapp.domain.models.MovieDetails
import com.mandirimco.movieapp.domain.models.Review
import com.mandirimco.movieapp.ui.components.AppTopBar
import com.mandirimco.movieapp.ui.components.ErrorContent
import com.mandirimco.movieapp.ui.components.InlineRetry
import com.mandirimco.movieapp.ui.components.LoadingIndicator
import com.mandirimco.movieapp.ui.components.Rating

@Composable
fun DetailScreen(
    movieId: Int,
    onBack: () -> Unit,
    viewModel: DetailViewModel = viewModel(),
) {
    val detailsState by viewModel.detailsState.collectAsState()
    val reviewsState by viewModel.reviewsState.collectAsState()
    val listState = rememberLazyListState()
    val shouldLoadMore by remember {
        derivedStateOf {
            (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: 0) >= reviewsState.reviews.size - 2
        }
    }
    LaunchedEffect(movieId) { viewModel.loadMovie(movieId) }
    LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) viewModel.loadNextReviewsPage() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        AppTopBar(stringResource(R.string.movie_details), onBack)
        when {
            detailsState.isLoading -> LoadingIndicator()
            detailsState.error != null -> ErrorContent(detailsState.error) {
                viewModel.loadMovie(
                    movieId,
                    forceRefresh = true
                )
            }

            detailsState.movie != null -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item { MovieHero(detailsState.movie!!, detailsState.trailer?.key) }
                item {
                    Text(
                        stringResource(R.string.community_reviews),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(20.dp, 24.dp, 20.dp, 8.dp)
                    )
                }
                when {
                    reviewsState.isLoading -> item { LoadingIndicator() }
                    reviewsState.error != null && reviewsState.reviews.isEmpty() -> item {
                        ErrorContent(
                            reviewsState.error,
                            viewModel::retryReviews
                        )
                    }

                    reviewsState.reviews.isEmpty() -> item {
                        Text(
                            stringResource(R.string.no_reviews),
                            Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    else -> items(reviewsState.reviews, key = Review::id) { ReviewCard(it) }
                }
                item {
                    if (reviewsState.isLoadingMore) LoadingIndicator(Modifier.padding(12.dp)) else if (reviewsState.error != null) InlineRetry(
                        reviewsState.error,
                        viewModel::loadNextReviewsPage
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieHero(movie: MovieDetails, trailerKey: String?) {
    val context = LocalContext.current
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            AsyncImage(
                movie.backdropUrl ?: movie.posterUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (trailerKey != null) {
                ElevatedButton(onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://www.youtube.com/watch?v=$trailerKey".toUri()
                        )
                    )
                }, modifier = Modifier.align(Alignment.Center)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null); Spacer(
                    Modifier.width(
                        6.dp
                    )
                ); Text(stringResource(R.string.watch_trailer))
                }
            }
        }
        Column(Modifier.padding(20.dp)) {
            Text(
                movie.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
            if (movie.tagline.isNotBlank()) Text(
                movie.tagline,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp)
            )
            Row(
                Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Rating(
                    movie.rating,
                    movie.voteCount
                ); movie.runtime?.let {
                Text(
                    stringResource(R.string.runtime_minutes, it),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }
            LazyRow(
                Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movie.genres, key = { it.id }) {
                    AssistChip(
                        onClick = {},
                        label = { Text(it.name, style = MaterialTheme.typography.bodySmall, color = Color.Gray) }, )
                }
            }
            Text(
                movie.overview.ifBlank { stringResource(R.string.synopsis_unavailable) },
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ReviewCard(review: Review) {
    Card(
        Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    review.author,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                ); review.rating?.let { Rating(it, 0) }
            }
            Text(
                review.content,
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                review.createdAt.take(10),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}
