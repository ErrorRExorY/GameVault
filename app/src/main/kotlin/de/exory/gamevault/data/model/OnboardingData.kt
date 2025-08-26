package de.exory.gamevault.data.model

data class OnboardingData(
    val favoriteGenres: List<String> = emptyList(),
    val platforms: Map<String, PlatformInfo> = emptyMap()
)