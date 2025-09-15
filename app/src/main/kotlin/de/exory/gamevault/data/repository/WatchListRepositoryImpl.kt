package de.exory.gamevault.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import de.exory.gamevault.data.model.Game
import de.exory.gamevault.data.model.WatchListEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class WatchListRepositoryImpl(
    private val externalScope: CoroutineScope,
) : WatchListRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _watchList = MutableStateFlow<List<WatchListEntry>>(emptyList())
    override val watchList: StateFlow<List<WatchListEntry>> = _watchList.asStateFlow()

    override suspend fun addToWatchList(game: Game, releaseDate: String) {
        val uid = auth.currentUser?.uid ?: return
        val docRef = firestore.collection("users").document(uid)
            .collection("watchlist").document(game.id.toString())

        val entry = mapOf(
            "gameId" to game.id,
            "name" to game.name,
            "releaseDate" to game.released,
            "backgroundImage" to game.backgroundImage,
            "createdAt" to System.currentTimeMillis()
        )

        docRef.set(entry).await()
    }

    override suspend fun removeFromWatchList(gameId: Int) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("watchlist").document(gameId.toString()).delete().await()
    }

    override suspend fun loadWatchList() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .collection("watchlist")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val entries = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(WatchListEntry::class.java)
                    }
                    _watchList.value = entries
                }
            }
    }
}
