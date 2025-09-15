package de.exory.gamevault.data.model

import java.util.Date

data class WatchListEntry(
    val gameId: Int = 0,
    val name: String = "",
    val releaseDate: String? = null,
    val backgroundImage: String? = null,
    val createdAt: Long = 0L
)
