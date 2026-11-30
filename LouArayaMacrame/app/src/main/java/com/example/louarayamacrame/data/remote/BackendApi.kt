package com.example.louarayamacrame.data.remote

import com.example.louarayamacrame.BuildConfig
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.JsonParseException
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class ApiUser(
    val id: String,
    val name: String,
    val alias: String,
    val email: String,
    val phone: String,
    val role: String,
    val avatarId: String,
    val avatarColorHex: Long?,
    val accessToken: String? = null,
    val tokenType: String? = null,
    val expiresIn: Long? = null
)

data class LoginRequest(val emailOrAlias: String, val password: String)
data class RegisterRequest(
    val name: String,
    val alias: String,
    val email: String,
    val phone: String,
    val password: String,
    val avatarId: String
)
data class UpdateProfileRequest(val name: String, val alias: String, val phone: String, val avatarId: String)

data class ApiProduct(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    val dimensions: String,
    val materials: String,
    val isAvailable: Boolean,
    val isFavorite: Boolean,
    val isCustomOrder: Boolean,
    val qrCodeId: String,
    val imageResourceName: String?
)

data class ProductRequest(
    val name: String,
    val category: String,
    val price: Double,
    val description: String,
    val dimensions: String,
    val materials: String,
    val isAvailable: Boolean,
    val isCustomOrder: Boolean,
    val qrCodeId: String?,
    val imageResourceName: String? = null,
    val isFavorite: Boolean = false
)

data class ApiEvent(
    val id: String,
    val title: String,
    val locationName: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val startDate: String,
    val endDate: String,
    val schedule: String,
    val standNumber: String,
    val description: String,
    val status: String,
    val featuredCollection: String
)

data class EventRequest(
    val title: String,
    val locationName: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val startDate: String,
    val endDate: String,
    val schedule: String,
    val standNumber: String,
    val description: String,
    val status: String,
    val featuredCollection: String
)

data class ApiRequest(
    val id: String,
    val folio: String,
    val userId: String,
    val userAlias: String,
    val eventType: String,
    val dimensions: String,
    val materialPreference: String,
    val colorPalette: String,
    val requiredDate: String,
    val comments: String?,
    val status: String,
    val createdAt: String,
    val estimatedPrice: Double
)

data class CreateRequest(
    val userIdString: String,
    val userEmail: String,
    val userAlias: String,
    val eventType: String,
    val dimensions: String,
    val materialPreference: String,
    val colorPalette: String,
    val requiredDate: String,
    val comments: String,
    val estimatedPrice: Double = 0.0
)
data class RequestStatusRequest(val status: String)
data class RequestPriceRequest(val estimatedPrice: Double)

data class ApiCampaign(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val startDate: String,
    val endDate: String,
    val isActive: Boolean,
    val badgeText: String?,
    val notificationRequested: Boolean,
    val notificationSent: Boolean,
    val notificationMessage: String?
)

data class CampaignRequest(
    val title: String,
    val subtitle: String,
    val category: String,
    val startDate: String,
    val endDate: String,
    val badgeText: String?,
    val isActive: Boolean? = true,
    val sendPush: Boolean = false
)

data class ApiCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val productCount: Int,
    val badgeText: String
)

data class ApiNotification(
    val id: String,
    val userIdString: String,
    val title: String,
    val message: String,
    val date: String,
    val type: String,
    val isRead: Boolean,
    val targetRoute: String
)

data class CreateNotificationRequest(
    val title: String,
    val message: String,
    val type: String,
    val targetRoute: String,
    val userIds: List<String>
)

interface BackendApi {
    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): ApiUser

    @POST("api/usuarios/registro")
    suspend fun register(@Body request: RegisterRequest): ApiUser

    @GET("api/usuarios/{userIdString}")
    suspend fun getUser(@Path("userIdString") userId: String): ApiUser

    @PUT("api/usuarios/{userIdString}/perfil")
    suspend fun updateProfile(
        @Path("userIdString") userId: String,
        @Body request: UpdateProfileRequest
    ): ApiUser

    @GET("api/productos")
    suspend fun getProducts(
        @Query("category") category: String? = null,
        @Query("q") query: String? = null,
        @Query("available") available: Boolean? = null
    ): List<ApiProduct>

    @GET("api/productos/{productId}")
    suspend fun getProduct(@Path("productId") id: String): ApiProduct

    @GET("api/productos/qr/{code}")
    suspend fun getProductByQr(@Path("code") code: String): ApiProduct

    @POST("api/productos")
    suspend fun createProduct(@Body request: ProductRequest): ApiProduct

    @PUT("api/productos/{productId}")
    suspend fun updateProduct(@Path("productId") id: String, @Body request: ProductRequest): ApiProduct

    @PATCH("api/productos/{productId}/favorito")
    suspend fun toggleFavorite(@Path("productId") id: String): ApiProduct

    @DELETE("api/productos/{productId}")
    suspend fun deleteProduct(@Path("productId") id: String)

    @GET("api/eventos")
    suspend fun getEvents(
        @Query("city") city: String? = null,
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): List<ApiEvent>

    @GET("api/eventos/{eventId}")
    suspend fun getEvent(@Path("eventId") id: String): ApiEvent

    @POST("api/eventos")
    suspend fun createEvent(@Body request: EventRequest): ApiEvent

    @PUT("api/eventos/{eventId}")
    suspend fun updateEvent(@Path("eventId") id: String, @Body request: EventRequest): ApiEvent

    @DELETE("api/eventos/{eventId}")
    suspend fun deleteEvent(@Path("eventId") id: String)

    @GET("api/solicitudes")
    suspend fun getRequests(@Query("userIdString") userId: String? = null): List<ApiRequest>

    @GET("api/solicitudes/{requestId}")
    suspend fun getRequest(@Path("requestId") id: String): ApiRequest

    @POST("api/solicitudes")
    suspend fun createRequest(@Body request: CreateRequest): ApiRequest

    @PATCH("api/solicitudes/{requestId}/estado")
    suspend fun updateRequestStatus(@Path("requestId") id: String, @Body request: RequestStatusRequest): ApiRequest

    @PATCH("api/solicitudes/{requestId}/presupuesto")
    suspend fun updateRequestPrice(@Path("requestId") id: String, @Body request: RequestPriceRequest): ApiRequest

    @DELETE("api/solicitudes/{requestId}")
    suspend fun deleteRequest(@Path("requestId") id: String)

    @GET("api/notificaciones")
    suspend fun getNotifications(@Query("userIdString") userId: String): List<ApiNotification>

    @POST("api/notificaciones")
    suspend fun createNotification(@Body request: CreateNotificationRequest): ApiNotification

    @PATCH("api/notificaciones/{notificationId}/leida")
    suspend fun markNotificationRead(
        @Path("notificationId") id: String,
        @Query("userIdString") userId: String
    ): ApiNotification

    @PATCH("api/notificaciones/leidas")
    suspend fun markAllNotificationsRead(@Query("userIdString") userId: String): Map<String, Int>

    @GET("api/campannas")
    suspend fun getCampaigns(@Query("active") active: Boolean? = null): List<ApiCampaign>

    @GET("api/campannas/{contentId}")
    suspend fun getCampaign(@Path("contentId") id: String): ApiCampaign

    @POST("api/campannas")
    suspend fun createCampaign(@Body request: CampaignRequest): ApiCampaign

    @PUT("api/campannas/{contentId}")
    suspend fun updateCampaign(@Path("contentId") id: String, @Body request: CampaignRequest): ApiCampaign

    @DELETE("api/campannas/{contentId}")
    suspend fun deleteCampaign(@Path("contentId") id: String)

    @GET("api/colecciones")
    suspend fun getCollections(): List<ApiCollection>
}

object ApiClient {
    private val gson = Gson()

    @Volatile
    private var cachedApi: BackendApi? = null
    @Volatile
    private var accessToken: String? = null

    private val candidateBaseUrls = listOf(
        BuildConfig.API_BASE_URL,
        "http://10.0.2.2:18000/",
        "http://127.0.0.1:18000/",
        "http://192.168.1.93:18000/",
        "http://localhost:18000/"
    )

    @Volatile
    private var activeBaseUrl: String? = null

    val api: BackendApi
        get() = cachedApi ?: synchronized(this) {
            cachedApi ?: buildApi().also { cachedApi = it }
        }

    fun setAccessToken(token: String) {
        accessToken = token
    }

    fun clearAccessToken() {
        accessToken = null
    }

    fun productImageUrl(imageName: String): String {
        val baseUrl = activeBaseUrl ?: BuildConfig.API_BASE_URL
        return "${baseUrl.trimEnd('/')}/images/productos/$imageName.jpg"
    }

    private fun buildApi(): BackendApi {
        val failoverInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()

            val urlsToTry = LinkedHashSet<String>().apply {
                activeBaseUrl?.let { add(it) }
                addAll(candidateBaseUrls)
            }

            var lastException: IOException? = null

            for (baseUrlString in urlsToTry) {
                val targetBaseUrl = baseUrlString.toHttpUrlOrNull() ?: continue
                val newUrl = originalRequest.url.newBuilder()
                    .scheme(targetBaseUrl.scheme)
                    .host(targetBaseUrl.host)
                    .port(targetBaseUrl.port)
                    .build()

                val newRequest = originalRequest.newBuilder()
                    .url(newUrl)
                    .apply {
                        accessToken?.let { header("Authorization", "Bearer $it") }
                    }
                    .build()

                try {
                    val response = chain.proceed(newRequest)
                    if (response.isSuccessful || response.code < 500) {
                        activeBaseUrl = baseUrlString
                        return@Interceptor response
                    }
                    response.close()
                } catch (e: IOException) {
                    lastException = e
                }
            }

            throw lastException ?: IOException("No se pudo conectar con el servidor.")
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(failoverInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(BackendApi::class.java)
    }
}

fun apiErrorMessage(error: Throwable): String {
    if (error is HttpException) {
        val body = error.response()?.errorBody()?.string()
        if (!body.isNullOrBlank()) {
            val parsed = try {
                JsonParser.parseString(body)
            } catch (_: JsonParseException) {
                return body
            }
            if (parsed.isJsonObject) {
                val message = parsed.asJsonObject.get("message")
                if (message != null && message.isJsonPrimitive && !message.asString.isNullOrBlank()) {
                    return message.asString
                }
            }
            return body
        }
        return "Error HTTP ${error.code()}: ${error.message()}"
    }
    return when (error) {
        is IOException -> "No se pudo conectar con el servidor. Verifica que el backend esté iniciado y la URL configurada."
        else -> error.message ?: "Ocurrió un error al comunicarse con el servidor."
    }
}
