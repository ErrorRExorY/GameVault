package de.exory.gamevault.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import de.exory.gamevault.ui.components.GameCard
import de.exory.gamevault.ui.viewmodel.GameDetailViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel
import de.exory.gamevault.ui.viewmodel.WatchListViewModel
import kotlinx.coroutines.flow.toList
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GameDetailScreen(
    viewModel: GameDetailViewModel = koinViewModel(),
    userViewModel: UserViewModel,
    watchListViewModel: WatchListViewModel,
    onGameSeriesClick: (Int) -> Unit,
) {
    val favoriteGames by userViewModel.favoriteGames.collectAsState()
    val game by viewModel.game.collectAsState()
    val screenshots by viewModel.screenshots.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val playtime by viewModel.playtime.collectAsState()
    val rating by viewModel.rating.collectAsState()
    val esrbRating by viewModel.esrbRating.collectAsState()
    val alternativeNames by viewModel.alternativeNames.collectAsState()
    val publishers = viewModel.publishers
    val developers = viewModel.developers

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            error != null -> Text(text = error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            game != null -> {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AsyncImage(
                        model = game!!.backgroundImage,
                        contentDescription = game!!.name,
                        modifier = Modifier.fillMaxWidth().height(250.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(game!!.name, style = MaterialTheme.typography.headlineMedium)

                        Spacer(Modifier.height(4.dp))
                        Text("Release Date: ${game!!.released ?: "N/A"}", style = MaterialTheme.typography.bodySmall)

                        game!!.metacritic?.let { score ->
                            val scoreColor = when {
                                score > 75 -> Color(0xFF4CAF50)
                                score > 50 -> Color(0xFFFFEB3B)
                                else -> Color(0xFFF44336)
                            }
                            Text("Metascore: $score", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = scoreColor)
                        }

                        rating?.let { Text("Rating: ${String.format("%.1f", it)} / 5", style = MaterialTheme.typography.bodyMedium) }
                        playtime?.let { Text("Playtime: $it h", style = MaterialTheme.typography.bodyMedium) }
                        esrbRating?.let { Text("ESRB: $it", style = MaterialTheme.typography.bodyMedium) }

                        if (alternativeNames.isNotEmpty()) Text("Alternative Names: ${alternativeNames.joinToString()}", style = MaterialTheme.typography.bodyMedium)
                        if (publishers.isNotEmpty()) {
                            Text(
                                text = "Publisher",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(publishers) { publisher ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(50.dp)
                                    ) {
                                        AsyncImage(
                                            model = publisher.imageBackground,
                                            contentDescription = publisher.name,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(30.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = publisher.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }

                        Spacer(Modifier.height(16.dp))
                        Text("About", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(game!!.description ?: "No description available.", style = MaterialTheme.typography.bodyMedium)

                        if (screenshots.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text("Screenshots", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(screenshots) { shot ->
                                    AsyncImage(
                                        model = shot.image,
                                        contentDescription = "Screenshot",
                                        modifier = Modifier.height(150.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                        if (viewModel.gameSeries.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Game Series",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(viewModel.gameSeries) { series ->
                                    val isWatched = watchListViewModel.watchList.collectAsState().value.any { it.gameId == series.id }

                                    GameCard(
                                        game = series,
                                        onClick = { onGameSeriesClick(series.id) },
                                        onFavoriteClick = { userViewModel.toggleFavoriteGame(series) },
                                        isFavorite = favoriteGames.any { it.id == series.id },
                                        isWatched = isWatched,
                                        onBellClick = {
                                            if (isWatched) {
                                                watchListViewModel.removeFromWatchList(series.id)
                                            } else {
                                                val releaseDate = series.released?.let {
                                                    val localDate = LocalDate.parse(it)
                                                    localDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                                } ?: ""
                                                watchListViewModel.addToWatchList(series, releaseDate)
                                            }
                                        },
                                        modifier = Modifier.width(160.dp)
                                    )
                                }
                            }
                        }
                        if (developers.isNotEmpty()) {
                            Text(
                                text = "Development Team",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(developers) { dev ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(50.dp)
                                    ) {
                                        AsyncImage(
                                            model = dev.image,
                                            contentDescription = dev.name,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(RoundedCornerShape(30.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = dev.name,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
