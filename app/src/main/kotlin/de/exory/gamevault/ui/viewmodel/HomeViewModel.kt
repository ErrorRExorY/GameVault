package de.exory.gamevault.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.Genre
import de.exory.gamevault.data.model.Platform
import de.exory.gamevault.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: GameRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _games = MutableStateFlow<List<Game>>(emptyList())
    val games = _games.asStateFlow()

    private val _genres = MutableStateFlow<List<Genre>>(emptyList())
    val genres = _genres.asStateFlow()

    private val _platforms = MutableStateFlow<List<Platform>>(emptyList())
    val platforms = _platforms.asStateFlow()

    private val _selectedGenres = MutableStateFlow<Set<Genre>>(emptySet())
    val selectedGenres = _selectedGenres.asStateFlow()

    private val _selectedPlatforms = MutableStateFlow<Set<Platform>>(emptySet())
    val selectedPlatforms = _selectedPlatforms.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        loadFilterData()
        searchGames()
    }

    private fun loadFilterData() {
        viewModelScope.launch {
            try {
                _genres.value = repository.getGenres()
                _platforms.value = repository.getPlatforms()
            } catch (e: Exception) {
                _error.value = "Filter konnten nicht geladen werden."
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onGenreSelectionChanged(genres: Set<Genre>) {
        _selectedGenres.value = genres
    }

    fun onPlatformSelectionChanged(platforms: Set<Platform>) {
        _selectedPlatforms.value = platforms
    }

    fun searchGames() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val genreIds = _selectedGenres.value.map { it.id }.joinToString(",").ifEmpty { null }
                val platformIds = _selectedPlatforms.value.map { it.id }.joinToString(",").ifEmpty { null }
                val query = _searchQuery.value.ifBlank { null }

                _games.value = repository.searchGames(query, genreIds, platformIds)
            } catch (e: Exception) {
                _error.value = "Fehler bei der Suche."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
