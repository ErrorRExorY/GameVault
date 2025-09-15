package de.exory.gamevault.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.repository.WatchListRepository
import kotlinx.coroutines.launch
import java.util.Date

class WatchListViewModel(
    private val repository: WatchListRepository
) : ViewModel() {

    val watchList = repository.watchList

    init {
        viewModelScope.launch {
            repository.loadWatchList()
        }
    }

    fun addToWatchList(game: Game, releaseDate: String) = viewModelScope.launch {
        repository.addToWatchList(game, releaseDate)
    }

    fun removeFromWatchList(gameId: Int) = viewModelScope.launch {
        repository.removeFromWatchList(gameId)
    }
}
