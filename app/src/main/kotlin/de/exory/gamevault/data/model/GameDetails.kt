package de.exory.gamevault.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GameDetails(
    @Json(name = "id") val id: Int,
    @Json(name = "slug") val slug: String,
    @Json(name = "name") val name: String,
    @Json(name = "name_original") val nameOriginal: String?,
    @Json(name = "description_raw") val description: String?,
    @Json(name = "metacritic") val metacritic: Int?,
    @Json(name = "metacritic_platforms") val metacriticPlatforms: List<Any> = emptyList(),
    @Json(name = "released") val released: String?,
    @Json(name = "tba") val tba: Boolean,
    @Json(name = "updated") val updated: String?,
    @Json(name = "background_image") val backgroundImage: String?,
    @Json(name = "background_image_additional") val backgroundImageAdditional: String?,
    @Json(name = "website") val website: String?,
    @Json(name = "rating") val rating: Double,
    @Json(name = "rating_top") val ratingTop: Int,
    @Json(name = "ratings") val ratings: List<RatingItem> = emptyList(),
    @Json(name = "reactions") val reactions: Map<String, Any> = emptyMap(),
    @Json(name = "added") val added: Int,
    @Json(name = "added_by_status") val addedByStatus: Map<String, Any> = emptyMap(),
    @Json(name = "playtime") val playtime: Int,
    @Json(name = "screenshots_count") val screenshotsCount: Int,
    @Json(name = "movies_count") val moviesCount: Int,
    @Json(name = "creators_count") val creatorsCount: Int,
    @Json(name = "achievements_count") val achievementsCount: Int,
    @Json(name = "parent_achievements_count") val parentAchievementsCount: String?,
    @Json(name = "reddit_url") val redditUrl: String?,
    @Json(name = "reddit_name") val redditName: String?,
    @Json(name = "reddit_description") val redditDescription: String?,
    @Json(name = "reddit_logo") val redditLogo: String?,
    @Json(name = "reddit_count") val redditCount: Int?,
    @Json(name = "twitch_count") val twitchCount: String?,
    @Json(name = "youtube_count") val youtubeCount: String?,
    @Json(name = "reviews_text_count") val reviewsTextCount: String?,
    @Json(name = "ratings_count") val ratingsCount: Int?,
    @Json(name = "suggestions_count") val suggestionsCount: Int?,
    @Json(name = "alternative_names") val alternativeNames: List<String> = emptyList(),
    @Json(name = "metacritic_url") val metacriticUrl: String?,
    @Json(name = "parents_count") val parentsCount: Int?,
    @Json(name = "additions_count") val additionsCount: Int?,
    @Json(name = "game_series_count") val gameSeriesCount: Int?,
    @Json(name = "esrb_rating") val esrbRating: EsrbRating?,
    @Json(name = "platforms") val platforms: List<ParentPlatformWrapper> = emptyList(),
    @Json(name = "developers") val developers: List<Developer> = emptyList(),
    // @Json(name = "developers") val publishers: List<Developer> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EsrbRating(
    @Json(name = "id") val id: Int,
    @Json(name = "slug") val slug: String,
    @Json(name = "name") val name: String
)

@JsonClass(generateAdapter = true)
data class RatingItem(
    @Json(name = "id") val id: Int,
    @Json(name = "title") val title: String,
    @Json(name = "count") val count: Int,
    @Json(name = "percent") val percent: Double
)

@JsonClass(generateAdapter = true)
data class Developer(
    @Json(name = "id") val id: Int,
    @Json(name = "slug") val slug: String,
    @Json(name = "games_count") val gamesCount: Int,
    @Json(name = "name") val name: String,
    @Json(name = "image_background") val imageBackground: String,
)
