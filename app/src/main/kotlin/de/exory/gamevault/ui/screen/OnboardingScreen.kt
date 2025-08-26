package de.exory.gamevault.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import de.exory.gamevault.data.model.Genre
import de.exory.gamevault.data.model.OnboardingData
import de.exory.gamevault.data.model.Platform
import de.exory.gamevault.data.model.PlatformInfo
import de.exory.gamevault.ui.components.MultiSelectDropDownGenres
import de.exory.gamevault.ui.components.MultiSelectDropDownPlatforms
import de.exory.gamevault.ui.viewmodel.OnboardingViewModel
import de.exory.gamevault.ui.viewmodel.UserViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardingScreen(
    userViewModel: UserViewModel,
    onboardingViewModel: OnboardingViewModel = koinViewModel(),
    onOnboardingComplete: () -> Unit
) {
    val genres by onboardingViewModel.genres.collectAsState()
    val platforms by onboardingViewModel.platforms.collectAsState()

    var selectedGenres by remember { mutableStateOf(setOf<Genre>()) }
    var selectedPlatforms by remember { mutableStateOf(setOf<Platform>()) }

    val platformInfos = remember { mutableStateMapOf<String, PlatformInfo>() }

    val onboardingCompleted by userViewModel.isOnboardingCompleted.collectAsState()
    LaunchedEffect(onboardingCompleted) {
        if (onboardingCompleted) {
            onOnboardingComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0C))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("♠ Willkommen! ♠", style = MaterialTheme.typography.headlineLarge, color = Color(0xFFFFD700))
            Text("Erzähl uns etwas über dich.", style = MaterialTheme.typography.bodyLarge, color = Color.White)
            Spacer(Modifier.height(32.dp))

            MultiSelectDropDownGenres(
                label = "Lieblings-Genres",
                items = genres,
                selectedItems = selectedGenres,
                onSelectionChanged = { newSelection ->
                    selectedGenres = newSelection
                }
            )
            Spacer(Modifier.height(12.dp))

            MultiSelectDropDownPlatforms(
                label = "Deine Plattformen",
                items = platforms,
                selectedItems = selectedPlatforms,
                onSelectionChanged = { newSelection ->
                    selectedPlatforms = newSelection
                    // Entferne Infos für nicht mehr ausgewählte Plattformen
                    platformInfos.keys.retainAll(newSelection.map { it.name })
                    // Stelle sicher, dass neu ausgewählte Plattformen einen Eintrag haben
                    newSelection.forEach { platform ->
                        platformInfos.putIfAbsent(platform.name, PlatformInfo())
                    }
                }
            )

            selectedPlatforms.forEach { platform ->
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = platformInfos[platform.name]?.gamertag ?: "",
                    onValueChange = { newValue ->
                        platformInfos[platform.name] = platformInfos[platform.name]?.copy(gamertag = newValue)
                            ?: PlatformInfo(gamertag = newValue)
                    },
                    label = { Text("${platform.name} Gamertag", color = Color.White) },
                    textStyle = TextStyle(color = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val onboardingData = OnboardingData(
                        favoriteGenres = selectedGenres.map { it.name },
                        platforms = platformInfos.toMap()
                    )
                    userViewModel.completeOnboarding(onboardingData)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                enabled = selectedGenres.isNotEmpty() && selectedPlatforms.isNotEmpty()
            ) {
                Text("Abschließen", color = Color.Black)
            }
        }
    }
}