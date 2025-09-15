package de.exory.gamevault.data.repository

import com.google.firebase.auth.FirebaseUser
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.OnboardingData
import de.exory.gamevault.data.model.User
import de.exory.gamevault.data.model.WatchListEntry
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    val currentUser: StateFlow<FirebaseUser?>
    val displayName: StateFlow<String>
    val isLoggedIn: StateFlow<Boolean>
    val email: StateFlow<String?>
    val isPremium: StateFlow<Boolean>
    val authError: StateFlow<String?>
    val favoriteGames: StateFlow<List<Game>>
    val isOnboardingCompleted: StateFlow<Boolean>
    val watchList: StateFlow<List<WatchListEntry>>

    suspend fun login(email: String, password: String)
    suspend fun register(email: String, password: String, username: String)
    suspend fun logout()
    suspend fun completeOnboarding(data: OnboardingData)
    suspend fun toggleFavoriteGame(game: Game)
    suspend fun clearAuthError()
    suspend fun addToWatchList(game: Game, releaseDate: String)
    suspend fun removeFromWatchList(gameId: Int)
    //suspend fun updateGamertag(platform: String, index: Int, newTag: String)
}
