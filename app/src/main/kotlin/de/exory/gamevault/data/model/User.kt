package de.exory.gamevault.data.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String? = null,
    val isPremium: Boolean = false,
    val platforms: Map<String, PlatformInfo> = emptyMap()
)