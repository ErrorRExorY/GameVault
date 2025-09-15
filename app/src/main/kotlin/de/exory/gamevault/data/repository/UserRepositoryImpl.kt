package de.exory.gamevault.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.OnboardingData
import de.exory.gamevault.data.model.ParentPlatformWrapper
import de.exory.gamevault.data.model.PlatformShort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.collections.get
import kotlin.coroutines.resumeWithException

class UserRepositoryImpl(
    private val externalScope: CoroutineScope
) : UserRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val usersCollection = firestore.collection("users")

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    override val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _displayName = MutableStateFlow("Gast")
    override val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(auth.currentUser != null)
    override val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _email = MutableStateFlow<String?>(auth.currentUser?.email)
    override val email: StateFlow<String?> = _email.asStateFlow()

    private val _isPremium = MutableStateFlow(false)
    override val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    override val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isOnboardingCompleted = MutableStateFlow(false)
    override val isOnboardingCompleted: StateFlow<Boolean> = _isOnboardingCompleted.asStateFlow()

    private val _favoriteGames = MutableStateFlow<List<Game>>(emptyList())
    override val favoriteGames: StateFlow<List<Game>> = _favoriteGames.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _currentUser.value = user
            _isLoggedIn.value = user != null
            if (user != null) loadUserData(user.uid) else resetUserState()
        }
        auth.currentUser?.let { loadUserData(it.uid) }
    }

    private fun resetUserState() {
        _displayName.value = "Gast"
        _email.value = null
        _isPremium.value = false
        _isOnboardingCompleted.value = false
        _favoriteGames.value = emptyList()
    }

    override suspend fun login(email: String, password: String) =
        suspendCancellableCoroutine<Unit> { cont ->
            _authError.value = null
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    cont.resume(Unit) {}
                    result.user?.let { user ->
                        FirebaseMessaging.getInstance().token
                            .addOnSuccessListener { token ->
                                usersCollection.document(user.uid)
                                    .update("fcmToken", token)
                            }
                    }
                }
                .addOnFailureListener { cont.resumeWithException(it) }
        }

    override suspend fun register(email: String, password: String, username: String) =
        suspendCancellableCoroutine<Unit> { cont ->
            _authError.value = null
            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    result.user?.let { user ->
                        val userData = hashMapOf(
                            "uid" to user.uid,
                            "email" to user.email,
                            "createdAt" to System.currentTimeMillis(),
                            "displayName" to username,
                            "isPremium" to false,
                            "onboardingCompleted" to false
                        )
                        usersCollection.document(user.uid).set(userData)
                            .addOnSuccessListener { cont.resume(Unit) {} }
                            .addOnFailureListener { cont.resumeWithException(it) }
                    } ?: cont.resumeWithException(Exception("User ist null nach Registrierung"))
                }
                .addOnFailureListener { cont.resumeWithException(it) }
        }

    override suspend fun logout() {
        auth.signOut()
    }

    private fun loadUserData(uid: String) {
        usersCollection.document(uid).addSnapshotListener { document, error ->
            if (error != null) return@addSnapshotListener
            if (document != null && document.exists()) {
                _displayName.value = document.getString("displayName") ?: "Gast"
                _email.value = document.getString("email")
                _isPremium.value = document.getBoolean("isPremium") ?: false
                _isOnboardingCompleted.value = document.getBoolean("onboardingCompleted") ?: false

                val rawList = document.get("favoriteGames") as? List<*> ?: emptyList<Any>()
                _favoriteGames.value = if (rawList.firstOrNull() is HashMap<*, *>) {
                    @Suppress("UNCHECKED_CAST")
                    (rawList as List<HashMap<String, Any>>).map { mapToGame(it) }
                } else emptyList()
            }
        }
    }

    private fun mapToGame(map: HashMap<String, Any>): Game {
        val platformsList = map["parent_platforms"] as? List<*> ?: emptyList<Any>()
        val mappedPlatforms = platformsList.mapNotNull { item ->
            val wrapperMap = item as? HashMap<*, *> ?: return@mapNotNull null
            val platformMap = wrapperMap["platform"] as? HashMap<*, *> ?: return@mapNotNull null
            val id = (platformMap["id"] as? Long)?.toInt() ?: 0
            val name = platformMap["name"] as? String ?: ""
            val slug = platformMap["slug"] as? String ?: ""
            ParentPlatformWrapper(PlatformShort(id = id, name = name, slug = slug))
        }
        return Game(
            id = (map["id"] as? Long)?.toInt() ?: 0,
            name = map["name"] as? String ?: "",
            backgroundImage = map["backgroundImage"] as? String,
            metacritic = (map["metacritic"] as? Long)?.toInt(),
            released = map["released"] as? String,
            parentPlatforms = mappedPlatforms
        )
    }

    override suspend fun completeOnboarding(data: OnboardingData) {
        currentUser.value?.uid?.let { uid ->
            val updates = mapOf(
                "favoriteGenres" to data.favoriteGenres,
                "platforms" to data.platforms,
                "onboardingCompleted" to true
            )
            try {
                usersCollection.document(uid).update(updates).await()
                _isOnboardingCompleted.value = true
            } catch (e: Exception) {
                _authError.value = e.localizedMessage
            }
        }
    }

    override suspend fun toggleFavoriteGame(game: Game) {
        val isFavorite = _favoriteGames.value.any { it.id == game.id }
        if (isFavorite) removeFavoriteGameById(game.id) else addFavoriteGame(game)
    }

    private suspend fun addFavoriteGame(game: Game) {
        currentUser.value?.uid?.let { uid ->
            usersCollection.document(uid).update("favoriteGames", FieldValue.arrayUnion(game)).await()
        }
    }

    private suspend fun removeFavoriteGameById(gameId: Int) {
        currentUser.value?.uid?.let { uid ->
            val updated = _favoriteGames.value.filterNot { it.id == gameId }
            usersCollection.document(uid).update("favoriteGames", updated).await()
        }
    }

    override suspend fun clearAuthError() {
        _authError.value = null
    }

}