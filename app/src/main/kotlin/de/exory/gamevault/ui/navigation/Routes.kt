package de.exory.gamevault.ui.navigation
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object FavoritesRoute

@Serializable
object WatchlistRoute

@Serializable
object ProfileRoute

@Serializable
object LoginRoute

@Serializable
object RegisterRoute

@Serializable
object OnboardingRoute

@Serializable
data class GameDetailRoute(val gameId: Int)

@Serializable
object CommunityRoute