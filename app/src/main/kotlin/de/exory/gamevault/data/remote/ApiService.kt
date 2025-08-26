package de.exory.gamevault.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import de.exory.gamevault.data.model.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

private const val BASE_URL = "https://api.rawg.io/api/"

private val loggingInterceptor = HttpLoggingInterceptor().apply {
    level = HttpLoggingInterceptor.Level.BODY
}

private val okHttpClient = OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .build()

private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

private val retrofit = Retrofit.Builder()
    .addConverterFactory(MoshiConverterFactory.create(moshi))
    .baseUrl(BASE_URL)
    .client(okHttpClient)
    .build()

interface ApiService {

    @GET("games")
    suspend fun getGames(
        @Query("key") apiKey: String,
        @Query("search") searchQuery: String? = null,
        @Query("genres") genres: String? = null,
        @Query("platforms") platforms: String? = null,
        @Query("publishers") publishers: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): ApiResponse<Game>

    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Int,
        @Query("key") apiKey: String
    ): GameDetails

    @GET("genres")
    suspend fun getGenres(
        @Query("key") apiKey: String
    ): ApiResponse<Genre>

    @GET("platforms")
    suspend fun getPlatforms(
        @Query("key") apiKey: String
    ): ApiResponse<Platform>

    @GET("publishers")
    suspend fun getPublishers(
        @Query("key") apiKey: String
    ): Any

    @GET("stores")
    suspend fun getStores(
        @Query("key") apiKey: String
    ): Any

    @GET("tags")
    suspend fun getTags(
        @Query("key") apiKey: String
    ): Any

    @GET("games/{id}/screenshots")
    suspend fun getGameScreenshots(
        @Path("id") id: Int,
        @Query("key") apiKey: String
    ): ApiResponse<ScreenShot>

    @GET("games/{game_pk}/development-team")
    suspend fun getGameDevelopers(
        @Path("game_pk") gameId: Int,
        @Query("key") apiKey: String,
        @Query("ordering") ordering: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): ApiResponse<GameDeveloper>

    @GET("games/{game_pk}/game-series")
    suspend fun getGameSeries(
        @Path("game_pk") gameId: Int,
        @Query("key") apiKey: String,
        @Query("ordering") ordering: String? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20
    ): ApiResponse<Game>

}

object GameApi {
    val retrofitService: ApiService by lazy { retrofit.create(ApiService::class.java) }
}
