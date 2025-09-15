package de.exory.gamevault.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.unit.dp
import de.exory.gamevault.ui.components.GameCard
import de.exory.gamevault.ui.viewmodel.UserViewModel
import de.exory.gamevault.ui.viewmodel.WatchListViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    viewModel: UserViewModel,
    watchListViewModel: WatchListViewModel,
    onGameClick: (Int) -> Unit
) {
    val favoriteGames by viewModel.favoriteGames.collectAsState()
    val watchlist by watchListViewModel.watchList.collectAsState()
    val watchlistGames = favoriteGames.filter { game ->
        watchlist.any { it.gameId == game.id }
    }


        Box(modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            if (watchlistGames.isEmpty()) {
                Text(
                    text = "Deine Watchlist ist leer.",
                    color = Color.Gray
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(watchlistGames) { game ->
                        GameCard(
                            game = game,
                            isFavorite = true,
                            onClick = { onGameClick(game.id) },
                            onFavoriteClick = { viewModel.toggleFavoriteGame(game) },
                            onBellClick = {
                                val isWatched = watchlist.any { it.gameId == game.id }
                                if (isWatched) {
                                    watchListViewModel.removeFromWatchList(game.id)
                                } else {
                                    val releaseDate = game.released?.let {
                                        val localDate = LocalDate.parse(it)
                                        localDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                    } ?: ""
                                    watchListViewModel.addToWatchList(game, releaseDate)
                                }
                            },
                            isWatched = true,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
