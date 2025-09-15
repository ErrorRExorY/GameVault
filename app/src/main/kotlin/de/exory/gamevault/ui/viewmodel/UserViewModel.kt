package de.exory.gamevault.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.OnboardingData
import de.exory.gamevault.data.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {
    val currentUser = repository.currentUser
    val displayName = repository.displayName
    val isLoggedIn = repository.isLoggedIn
    val email = repository.email
    val isPremium = repository.isPremium
    val authError = repository.authError
    val isOnboardingCompleted = repository.isOnboardingCompleted
    val favoriteGames = repository.favoriteGames
    val watchList = repository.watchList

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) = viewModelScope.launch {
        try {
            repository.login(email, password)
            errorMessage = null
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Login fehlgeschlagen"
        }
    }

    fun register(email: String, password: String, username: String) = viewModelScope.launch {
        try {
            repository.register(email, password, username)
            errorMessage = null
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Registrierung fehlgeschlagen"
        }
    }

    fun logout() = viewModelScope.launch { repository.logout() }

    fun completeOnboarding(data: OnboardingData) = viewModelScope.launch {
        repository.completeOnboarding(data)
    }

    fun toggleFavoriteGame(game: Game) = viewModelScope.launch {
        repository.toggleFavoriteGame(game)
    }

    fun clearAuthError() = viewModelScope.launch {
        repository.clearAuthError()
    }

    fun addToWatchList(game: Game, releaseDate: String) = viewModelScope.launch {
        repository.addToWatchList(game, releaseDate)
    }

    fun removeFromWatchList(gameId: Int) = viewModelScope.launch {
        repository.removeFromWatchList(gameId)
    }

//    fun updateGamertag(platform: String, index: Int, newTag: String) = viewModelScope.launch {
//        repository.updateGamertag(platform, index, newTag)
//    }
}
