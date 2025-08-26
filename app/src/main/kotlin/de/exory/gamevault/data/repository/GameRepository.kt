package de.exory.gamevault.data.repository

import de.exory.gamevault.BuildConfig
import de.exory.gamevault.data.model.*
import de.exory.gamevault.data.remote.ApiService

interface GameRepository {
    suspend fun getGenres(): List<Genre>
    suspend fun getPlatforms(): List<Platform>
    suspend fun searchGames(query: String?, genres: String?, platforms: String?): List<Game>
    suspend fun getGameDetails(id: Int): GameDetails
    suspend fun getGameScreenshots(id: Int): List<ScreenShot>
    suspend fun getGameDevelopers(id: Int): List<GameDeveloper>
    suspend fun getGameSeries(id: Int): List<Game>
}