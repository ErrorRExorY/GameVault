package de.exory.gamevault.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import de.exory.gamevault.ui.components.GameCard
import de.exory.gamevault.ui.components.MultiSelectDropDownGenres
import de.exory.gamevault.ui.components.MultiSelectDropDownPlatforms
import de.exory.gamevault.ui.viewmodel.HomeViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel
import de.exory.gamevault.ui.viewmodel.WatchListViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    userViewModel: UserViewModel,
    watchListViewModel: WatchListViewModel,
    onGameClick: (Int) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val games by viewModel.games.collectAsState()
    val genres by viewModel.genres.collectAsState()
    val platforms by viewModel.platforms.collectAsState()
    val selectedGenres by viewModel.selectedGenres.collectAsState()
    val selectedPlatforms by viewModel.selectedPlatforms.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val favoriteGames by userViewModel.favoriteGames.collectAsState()
    val watchList by watchListViewModel.watchList.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current
    var showAdvancedSearch by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::onSearchQueryChanged,
            label = { Text("Spiel suchen...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                viewModel.searchGames()
                keyboardController?.hide()
            })
        )

        TextButton(onClick = { showAdvancedSearch = !showAdvancedSearch }) {
            Text(
                if (showAdvancedSearch) "Filter ausblenden" else "Erweiterte Suche",
                color = MaterialTheme.colorScheme.primary
            )
        }

        AnimatedVisibility(visible = showAdvancedSearch) {
            Column {
                MultiSelectDropDownGenres(
                    label = "Lieblings-Genres",
                    items = genres,
                    selectedItems = selectedGenres,
                    onSelectionChanged = viewModel::onGenreSelectionChanged
                )
                Spacer(Modifier.height(8.dp))
                MultiSelectDropDownPlatforms(
                    label = "Deine Plattformen",
                    items = platforms,
                    selectedItems = selectedPlatforms,
                    onSelectionChanged = viewModel::onPlatformSelectionChanged
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    viewModel.searchGames()
                    keyboardController?.hide()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Suchen", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            error != null -> {
                Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(games) { game ->
                        val isWatched = watchListViewModel.watchList.collectAsState().value.any { it.gameId == game.id }

                        GameCard(
                            game = game,
                            isFavorite = favoriteGames.any { it.id == game.id },
                            isWatched = isWatched,
                            onClick = { onGameClick(game.id) },
                            onFavoriteClick = { userViewModel.toggleFavoriteGame(game) },
                            onBellClick = {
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
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}
