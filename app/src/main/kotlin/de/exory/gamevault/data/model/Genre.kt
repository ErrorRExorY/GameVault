package de.exory.gamevault.data.model

import androidx.room.*
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@Entity(tableName = "genres")
@JsonClass(generateAdapter = true)
data class Genre(
    @PrimaryKey
    @Json(name = "id")
    val id: Int,

    @Json(name = "name")
    val name: String,

    @Json(name = "slug")
    val slug: String
)
