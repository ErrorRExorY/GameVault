package de.exory.gamevault.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class CommunityUser(
    val uid: String,
    val displayName: String,
    val email: String? = null
)

data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val content: String,
    val createdAt: Long
)

class CommunityViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _searchResults = MutableStateFlow<List<CommunityUser>>(emptyList())
    val searchResults: StateFlow<List<CommunityUser>> = _searchResults

    private val _posts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val posts: StateFlow<List<CommunityPost>> = _posts

    init {
        loadPosts()
    }

    fun searchUsers(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            try {
                val snapshot = firestore.collection("users")
                    .whereGreaterThanOrEqualTo("displayName", query)
                    .whereLessThanOrEqualTo("displayName", query + "\uf8ff")
                    .get()
                    .await()

                val users = snapshot.documents.mapNotNull { doc ->
                    val uid = doc.getString("uid") ?: return@mapNotNull null
                    val name = doc.getString("displayName") ?: "Unbekannt"
                    val email = doc.getString("email")
                    CommunityUser(uid, name, email)
                }.filter { it.uid != auth.currentUser?.uid }

                _searchResults.value = users
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            }
        }
    }

    fun addFriend(user: CommunityUser) {
        val currentUid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val friendRef = firestore.collection("users")
                    .document(currentUid)
                    .collection("friends")
                    .document(user.uid)

                friendRef.set(
                    mapOf(
                        "uid" to user.uid,
                        "displayName" to user.displayName,
                        "email" to user.email,
                        "addedAt" to System.currentTimeMillis()
                    )
                ).await()
            } catch (e: Exception) {
                // TODO: Error Handling
            }
        }
    }

    fun startChat(user: CommunityUser) {
        val currentUid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val chatsRef = firestore.collection("chats")
                val chatId = if (currentUid < user.uid) "$currentUid-${user.uid}" else "${user.uid}-$currentUid"

                val chatDoc = chatsRef.document(chatId)
                val snapshot = chatDoc.get().await()
                if (!snapshot.exists()) {
                    chatDoc.set(
                        mapOf(
                            "participants" to listOf(currentUid, user.uid),
                            "createdAt" to System.currentTimeMillis()
                        )
                    ).await()
                }
                // hier könnte man Navigation in einen ChatScreen triggern
            } catch (e: Exception) {
                // TODO: Error Handling
            }
        }
    }

    fun createPost(text: String) {
        val currentUser = auth.currentUser ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            try {
                val post = mapOf(
                    "authorId" to currentUser.uid,
                    "authorName" to (currentUser.displayName ?: currentUser.email ?: "Unbekannt"),
                    "content" to text,
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("posts").add(post).await()
            } catch (e: Exception) {
                // TODO: Error Handling
            }
        }
    }

    private fun loadPosts() {
        firestore.collection("posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val loadedPosts = snapshot.documents.mapNotNull { doc ->
                        CommunityPost(
                            id = doc.id,
                            authorId = doc.getString("authorId") ?: "",
                            authorName = doc.getString("authorName") ?: "Unbekannt",
                            content = doc.getString("content") ?: "",
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    }
                    _posts.value = loadedPosts
                }
            }
    }
}
