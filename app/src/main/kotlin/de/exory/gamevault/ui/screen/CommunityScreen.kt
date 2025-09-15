package de.exory.gamevault.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.exory.gamevault.ui.viewmodel.CommunityViewModel

@Composable
fun CommunityScreen(viewModel: CommunityViewModel) {
    val searchResults by viewModel.searchResults.collectAsState()
    val posts by viewModel.posts.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var newPostText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Community", style = MaterialTheme.typography.headlineLarge)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Suche nach Username oder Gamertag") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.searchUsers(searchQuery) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Suchen")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(searchResults) { user ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(user.displayName, style = MaterialTheme.typography.titleMedium)
                        Row {
                            IconButton(onClick = { viewModel.addFriend(user) }) {
                                Icon(Icons.Default.Add, contentDescription = "Freund hinzufügen")
                            }
                            IconButton(onClick = { viewModel.startChat(user) }) {
                                Icon(Icons.Outlined.Search, contentDescription = "Nachricht schreiben")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = newPostText,
            onValueChange = { newPostText = it },
            label = { Text("Einen neuen Post schreiben...") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { viewModel.createPost(newPostText).also { newPostText = "" } },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Post erstellen")
        }

        Spacer(Modifier.height(16.dp))

        Text("Letzte Posts", style = MaterialTheme.typography.headlineMedium)

        LazyColumn {
            items(posts) { post ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(post.content, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
