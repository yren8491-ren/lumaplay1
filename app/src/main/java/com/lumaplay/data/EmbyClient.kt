package com.lumaplay.data

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

data class EmbyAuthResponse(
    @SerializedName("AccessToken") val accessToken: String,
    @SerializedName("User") val user: EmbyUser
)
data class EmbyUser(
    @SerializedName("Id") val id: String,
    @SerializedName("Name") val name: String
)
data class EmbyUserData(
    @SerializedName("PlaybackPositionTicks") val playbackPositionTicks: Long? = null,
    @SerializedName("Played") val played: Boolean? = null
)
data class EmbyItem(
    @SerializedName("Id") val id: String,
    @SerializedName("Name") val name: String,
    @SerializedName("Type") val type: String? = null,
    @SerializedName("ImageTags") val imageTags: Map<String, String>? = null,
    @SerializedName("UserData") val userData: EmbyUserData? = null,
    @SerializedName("Overview") val overview: String? = null
)
data class EmbyItemsResponse(
    @SerializedName("Items") val items: List<EmbyItem> = emptyList(),
    @SerializedName("TotalRecordCount") val total: Int = 0
)
data class EmbyPlaybackInfo(
    @SerializedName("MediaSources") val mediaSources: List<EmbyMediaSource> = emptyList()
)
data class EmbyMediaSource(
    @SerializedName("Id") val id: String,
    @SerializedName("Path") val path: String? = null,
    @SerializedName("Container") val container: String? = null
)

interface EmbyApi {
    @POST("Users/AuthenticateByName")
    suspend fun authenticate(
        @Header("X-Emby-Authorization") auth: String,
        @Body body: Map<String, String>
    ): EmbyAuthResponse
    @GET("Users/{userId}/Items")
    suspend fun getItems(
        @Path("userId") userId: String,
        @Query("IncludeItemTypes") types: String = "Movie,Episode,Series",
        @Query("Recursive") recursive: Boolean = true,
        @Query("SortBy") sortBy: String = "DateCreated",
        @Query("SortOrder") order: String = "Descending",
        @Query("Fields") fields: String = "UserData,ImageTags,Overview",
        @Query("Limit") limit: Int = 100
    ): EmbyItemsResponse
    @GET("Items/{itemId}/PlaybackInfo")
    suspend fun getPlaybackInfo(
        @Path("itemId") itemId: String,
        @Query("UserId") userId: String
    ): EmbyPlaybackInfo
    @POST("Sessions/Playing")
    suspend fun reportPlaying(@Body body: Map<String, @JvmSuppressWildcards Any?>)
    @POST("Sessions/Playing/Progress")
    suspend fun reportProgress(@Body body: Map<String, @JvmSuppressWildcards Any?>)
    @POST("Sessions/Playing/Stopped")
    suspend fun reportStopped(@Body body: Map<String, @JvmSuppressWildcards Any?>)
}

class EmbyClient(private val settings: AppSettings) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val token = settings.getSync("emby_token", "")
            val req = chain.request().newBuilder().apply {
                header("X-Emby-Authorization",
                    "MediaBrowser Client=\"LumaPlay\", Device=\"Android TV\", DeviceId=\"${settings.deviceId}\", Version=\"1.0\"")
                if (token.isNotEmpty()) header("X-Emby-Token", token)
            }.build()
            chain.proceed(req)
        }
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    @Volatile private var _api: EmbyApi? = null
    private var _baseUrl: String = ""

    val api: EmbyApi?
        get() {
            val server = settings.getSync("emby_server", "")
            if (server.isEmpty()) return null
            val normalized = if (server.endsWith("/")) server else "$server/"
            if (_api == null || _baseUrl != normalized) {
                _baseUrl = normalized
                _api = Retrofit.Builder()
                    .baseUrl(normalized)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(EmbyApi::class.java)
            }
            return _api
        }

    suspend fun login(server: String, username: String, password: String): EmbyAuthResponse? = withContext(Dispatchers.IO) {
        settings.putSync("emby_server", server.trimEnd('/'))
        _api = null
        val auth = api ?: return@withContext null
        runCatching {
            auth.authenticate(
                auth = "MediaBrowser Client=\"LumaPlay\", Device=\"Android TV\", DeviceId=\"${settings.deviceId}\", Version=\"1.0\"",
                body = mapOf("Username" to username, "Pw" to password)
            ).also {
                settings.putSync("emby_token", it.accessToken)
                settings.putSync("emby_user_id", it.user.id)
            }
        }.getOrNull()
    }

    suspend fun fetchLibrary(): List<EmbyItem> = withContext(Dispatchers.IO) {
        val a = api ?: return@withContext emptyList()
        val uid = settings.getSync("emby_user_id", "")
        if (uid.isEmpty()) return@withContext emptyList()
        runCatching { a.getItems(uid).items }.getOrDefault(emptyList())
    }

    suspend fun fetchPlaybackUrl(itemId: String): String? = withContext(Dispatchers.IO) {
        val a = api ?: return@withContext null
        val uid = settings.getSync("emby_user_id", "")
        val token = settings.getSync("emby_token", "")
        val server = settings.getSync("emby_server", "")
        runCatching {
            val info = a.getPlaybackInfo(itemId, uid)
            val src = info.mediaSources.firstOrNull() ?: return@withContext null
            "$server/Videos/$itemId/stream?static=true&MediaSourceId=${src.id}&api_key=$token"
        }.getOrNull()
    }

    fun imageUrl(itemId: String, maxWidth: Int = 500): String {
        val server = settings.getSync("emby_server", "")
        val token = settings.getSync("emby_token", "")
        return "$server/Items/$itemId/Images/Primary?maxWidth=$maxWidth&api_key=$token"
    }
}