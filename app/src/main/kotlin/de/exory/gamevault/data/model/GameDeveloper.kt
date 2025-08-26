package de.exory.gamevault.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GameDeveloper(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String,
    @Json(name = "image") val image: String?,
    @Json(name = "image_background") val imageBackground: String?,
    @Json(name = "games_count") val gamesCount: Int
)

@JsonClass(generateAdapter = true)
data class GamePersonResponse(
    @Json(name = "count") val count: Int,
    @Json(name = "next") val next: String?,
    @Json(name = "previous") val previous: String?,
    @Json(name = "results") val results: List<GameDeveloper>
)
