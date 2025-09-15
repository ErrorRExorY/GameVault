package de.exory.gamevault.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import de.exory.gamevault.ui.components.ProfileInfoRow
import de.exory.gamevault.ui.viewmodel.IntentViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel

@Composable
fun ProfileScreen(
    viewModel: UserViewModel,
    intentViewModel: IntentViewModel,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val user by viewModel.currentUser.collectAsState()
    val displayName by viewModel.displayName.collectAsState()
    val email by viewModel.email.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val isPermissionGranted by intentViewModel.permissionGranted.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (user == null) {
                Text(
                    "🍽 Willkommen bei GameVault 🍽",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onLoginClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Login", color = Color.Black)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRegisterClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Registrieren", color = Color.Black)
                }
            } else {
                Text(
                    "Mein Profil",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ProfileInfoRow(icon = Icons.Default.Person, label = "Username", value = displayName)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            thickness = DividerDefaults.Thickness,
                            color = DividerDefaults.color
                        )
                        ProfileInfoRow(icon = Icons.Default.Email, label = "E-Mail", value = email ?: "N/A")
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            thickness = DividerDefaults.Thickness,
                            color = DividerDefaults.color
                        )
                        val premiumStatus = if (isPremium) "Aktiv" else "Inaktiv"
                        ProfileInfoRow(icon = Icons.Default.Star, label = "Premium-Status", value = premiumStatus)
                    }
                }
                Button(
                    onClick = { intentViewModel.requestPermission() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isPermissionGranted) "Benachrichtigungen erlaubt"
                        else "Benachrichtigungen erlauben"
                    )
                }


//                user.platforms.forEach { (platform, info) ->
//                    Card(
//                        modifier = Modifier.fillMaxWidth(),
//                        shape = RoundedCornerShape(12.dp)
//                    ) {
//                        Column(Modifier.padding(16.dp)) {
//                            Text(platform, style = MaterialTheme.typography.titleMedium)
//
//                            info.gamertag.forEachIndexed { index, gamertag ->
//                                var text by remember { mutableStateOf(gamertag) }
//
//                                OutlinedTextField(
//                                    value = text,
//                                    onValueChange = {
//                                        text = it
//                                        viewModel.updateGamertag(platform, index, it)
//                                    },
//                                    label = { Text("Gamertag ${index + 1}") },
//                                    modifier = Modifier.fillMaxWidth()
//                                )
//                                Spacer(Modifier.height(8.dp))
//                            }
//
//                            Button(
//                                onClick = { viewModel.addGamertag(platform) },
//                                modifier = Modifier.fillMaxWidth()
//                            ) {
//                                Text("➕ Gamertag hinzufügen")
//                            }
//                        }
//                    }
//                    Spacer(Modifier.height(16.dp))
//                }

                Spacer(modifier = Modifier.weight(1f)) // Füllt den leeren Raum

                Button(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Logout")
                }
            }
        }
    }
}