package de.exory.gamevault.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import de.exory.gamevault.data.model.*
import de.exory.gamevault.data.repository.GameRepository
import de.exory.gamevault.ui.navigation.GameDetailRoute
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameDetailViewModel(
    private val repository: GameRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val game = MutableStateFlow<GameDetails?>(null)
    val screenshots = MutableStateFlow<List<ScreenShot>>(emptyList())
    val isLoading = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    val playtime = MutableStateFlow<Int?>(null)
    val rating = MutableStateFlow<Double?>(null)
    val esrbRating = MutableStateFlow<String?>(null)
    val alternativeNames = MutableStateFlow<List<String>>(emptyList())
    val publishers = MutableStateFlow<List<String>>(emptyList())
    var developers by mutableStateOf(listOf<GameDeveloper>())
    var gameSeries by mutableStateOf(listOf<Game>())

    private val navArgs = savedStateHandle.toRoute<GameDetailRoute>()

    init {
        loadGameDetails(navArgs.gameId)
    }

    private fun loadGameDetails(id: Int) {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null
            try {
                val gameDeferred = async { repository.getGameDetails(id) }
                val gameDevelopers = async { repository.getGameDevelopers(id) }
                val gameSeriesDeferred = async { repository.getGameSeries(id) }
                val screenshotsDeferred = async { repository.getGameScreenshots(id) }

                val gameDetails = gameDeferred.await()
                val screenshotsList = screenshotsDeferred.await()
                developers = gameDevelopers.await()
                gameSeries = gameSeriesDeferred.await()

                game.value = gameDetails
                screenshots.value = screenshotsList

                playtime.value = gameDetails.playtime.takeIf { it > 0 }
                rating.value = gameDetails.rating.takeIf { it > 0 }
                esrbRating.value = gameDetails.esrbRating?.name
                alternativeNames.value = gameDetails.alternativeNames
                publishers.value = gameDetails.addedByStatus.keys.toList()

            } catch (e: Exception) {
                error.value = "Details konnten nicht geladen werden."
            } finally {
                isLoading.value = false
            }
        }
    }
}
