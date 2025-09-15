package de.exory.gamevault.data.repository

import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.WatchListEntry
import kotlinx.coroutines.flow.StateFlow
import java.util.Date

interface WatchListRepository {
    val watchList: StateFlow<List<WatchListEntry>>

    suspend fun addToWatchList(game: Game, releaseDate: String)
    suspend fun removeFromWatchList(gameId: Int)
    suspend fun loadWatchList()
}
