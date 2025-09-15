package de.exory.gamevault.data.repository

import android.util.Log
import de.exory.gamevault.BuildConfig
import de.exory.gamevault.data.model.*
import de.exory.gamevault.data.remote.ApiService

class GameRepositoryImpl(private val apiService: ApiService) : GameRepository {

    override suspend fun getGenres(): List<Genre> {
        return apiService.getGenres(BuildConfig.API_KEY).results
    }

    override suspend fun getPlatforms(): List<Platform> {
        return apiService.getPlatforms(BuildConfig.API_KEY).results
    }

    override suspend fun searchGames(query: String?, genres: String?, platforms: String?): List<Game> {
        return apiService.getGames(
            apiKey = BuildConfig.API_KEY,
            searchQuery = query,
            genres = genres,
            platforms = platforms
        ).results
    }

    override suspend fun getGameDetails(id: Int): GameDetails {
        val details = apiService.getGameDetails(id, BuildConfig.API_KEY)
        Log.d("GameRepository", "GameDetails für ID $id: $details")
        return details
    }

    override suspend fun getGameScreenshots(id: Int): List<ScreenShot> {
        return apiService.getGameScreenshots(id, apiKey = BuildConfig.API_KEY).results
    }
    override suspend fun getGameDevelopers(id: Int): List<GameDeveloper> {
        return apiService.getGameDevelopers(id, BuildConfig.API_KEY).results
    }

    override suspend fun getGameSeries(id: Int): List<Game> {
        return apiService.getGameSeries(id, BuildConfig.API_KEY).results
    }
}