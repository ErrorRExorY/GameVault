package de.exory.gamevault.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Game(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "background_image") val backgroundImage: String?,
    @Json(name = "metacritic") val metacritic: Int?,
    @Json(name = "parent_platforms") val parentPlatforms: List<ParentPlatformWrapper>?,
    @Json(name = "released") val released: String?,
)

@JsonClass(generateAdapter = true)
data class ParentPlatformWrapper(
    @Json(name = "platform") val platform: PlatformShort
)

@JsonClass(generateAdapter = true)
data class PlatformShort(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String
)