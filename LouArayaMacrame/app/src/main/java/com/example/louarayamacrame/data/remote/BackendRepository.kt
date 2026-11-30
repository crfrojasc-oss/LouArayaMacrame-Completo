package com.example.louarayamacrame.data.remote

import android.content.Context
import com.example.louarayamacrame.model.AppNotification
import com.example.louarayamacrame.model.CustomRequest
import com.example.louarayamacrame.model.EventShowroom
import com.example.louarayamacrame.model.MacrameCampaign
import com.example.louarayamacrame.model.MacrameCollection
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

object BackendRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var sessionManager: SessionManager? = null

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val errors = _errors.asSharedFlow()

    private val _activeUser = MutableStateFlow<UserProfile?>(null)
    val activeUser = _activeUser.asStateFlow()

    private val _products = MutableStateFlow<List<MacrameProduct>>(emptyList())
    val products = _products.asStateFlow()

    private val _events = MutableStateFlow<List<EventShowroom>>(emptyList())
    val events = _events.asStateFlow()

    private val _collections = MutableStateFlow<List<MacrameCollection>>(emptyList())
    val collections = _collections.asStateFlow()

    private val _campaigns = MutableStateFlow<List<MacrameCampaign>>(emptyList())
    val campaigns = _campaigns.asStateFlow()

    private val _requests = MutableStateFlow<List<CustomRequest>>(emptyList())
    val requests = _requests.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications = _notifications.asStateFlow()

    fun initialize(context: Context? = null) {
        context?.let { ctx ->
            if (sessionManager == null) {
                sessionManager = SessionManager(ctx.applicationContext)
                restoreSavedSession()
            }
        }
        refreshPublicData()
    }

    private fun restoreSavedSession() {
        val manager = sessionManager ?: return
        val savedToken = manager.getSavedToken()
        val savedUser = manager.getSavedUser()

        if (!savedToken.isNullOrBlank() && savedUser != null) {
            ApiClient.setAccessToken(savedToken)
            _activeUser.value = savedUser
            refreshPrivateData(savedUser.id)

            scope.launch {
                try {
                    val updatedApiUser = ApiClient.api.getUser(savedUser.id)
                    val updatedUser = updatedApiUser.toDomain()
                    _activeUser.value = updatedUser
                    sessionManager?.saveSession(savedToken, updatedUser)
                } catch (error: Exception) {
                    if (error is HttpException && error.code() == 401) {
                        logout()
                    }
                }
            }
        }
    }

    fun reportError(error: Throwable) {
        _errors.tryEmit(apiErrorMessage(error))
    }

    fun refreshPublicData() {
        refreshSilent({ ApiClient.api.getProducts() }) { result -> _products.value = result.map(ApiProduct::toDomain) }
        refreshSilent({ ApiClient.api.getEvents() }) { result -> _events.value = result.map(ApiEvent::toDomain) }
        refreshSilent({ ApiClient.api.getCollections() }) { result -> _collections.value = result.map(ApiCollection::toDomain) }
        refreshSilent({ ApiClient.api.getCampaigns() }) { result -> _campaigns.value = result.map(ApiCampaign::toDomain) }
    }

    suspend fun login(emailOrAlias: String, password: String): UserProfile {
        val response = ApiClient.api.login(LoginRequest(emailOrAlias.trim(), password))
        acceptAuthenticatedUser(response)
        refreshPrivateData(response.id)
        return response.toDomain()
    }

    suspend fun register(
        name: String,
        alias: String,
        email: String,
        phone: String,
        password: String,
        avatarId: String
    ): UserProfile {
        val phoneDigits = phone.filter(Char::isDigit).takeLast(9)
        val response = ApiClient.api.register(
            RegisterRequest(name.trim(), alias.trim(), email.trim(), phoneDigits, password, avatarId)
        )
        acceptAuthenticatedUser(response)
        refreshPrivateData(response.id)
        return response.toDomain()
    }

    suspend fun updateProfile(name: String, alias: String, phone: String, avatarId: String): UserProfile {
        val current = _activeUser.value ?: error("Debes iniciar sesión para editar tu perfil.")
        val response = ApiClient.api.updateProfile(
            current.id,
            UpdateProfileRequest(
                name = name.ifBlank { current.name },
                alias = alias.ifBlank { current.alias },
                phone = phone.ifBlank { current.phone },
                avatarId = avatarId
            )
        )
        val updated = response.toDomain()
        _activeUser.value = updated
        sessionManager?.getSavedToken()?.let { token ->
            sessionManager?.saveSession(token, updated)
        }
        return updated
    }

    fun logout() {
        ApiClient.clearAccessToken()
        sessionManager?.clearSession()
        _activeUser.value = null
        _requests.value = emptyList()
        _notifications.value = emptyList()
    }

    fun toggleFavorite(productId: String) {
        launchRequest {
            val updated = ApiClient.api.toggleFavorite(productId).toDomain()
            _products.value = _products.value.map { if (it.id == productId) updated else it }
        }
    }

    fun findProductById(id: String): MacrameProduct? = _products.value.firstOrNull { it.id == id }

    fun findProductByQr(code: String): MacrameProduct? =
        _products.value.firstOrNull {
            it.qrCodeId.equals(code, ignoreCase = true) || it.id.equals(code, ignoreCase = true)
        }

    suspend fun fetchProductByQr(code: String): MacrameProduct? {
        return try {
            ApiClient.api.getProductByQr(code).toDomain().also { product ->
                _products.value = listOf(product) + _products.value.filterNot { it.id == product.id }
            }
        } catch (error: HttpException) {
            if (error.code() == 404) null else throw error
        }
    }

    suspend fun saveProduct(product: MacrameProduct) {
        val request = ProductRequest(
            name = product.name,
            category = product.category,
            price = product.price,
            description = product.description,
            dimensions = product.dimensions,
            materials = product.materials,
            isAvailable = product.isAvailable,
            isCustomOrder = product.isCustomOrder,
            qrCodeId = product.qrCodeId,
            imageResourceName = product.imageResourceName,
            isFavorite = product.isFavorite
        )
        val saved = if (product.id.isNotBlank()) {
            ApiClient.api.updateProduct(product.id, request)
        } else {
            ApiClient.api.createProduct(request)
        }.toDomain()
        _products.value = listOf(saved) + _products.value.filterNot { it.id == saved.id }
    }

    suspend fun deleteProduct(productId: String) {
        ApiClient.api.deleteProduct(productId)
        _products.value = _products.value.filterNot { it.id == productId }
    }

    suspend fun addEvent(event: EventShowroom): EventShowroom {
        val saved = ApiClient.api.createEvent(event.toRequest()).toDomain()
        _events.value = listOf(saved) + _events.value
        return saved
    }

    suspend fun createRequest(
        user: UserProfile,
        eventType: String,
        dimensions: String,
        materialPreference: String,
        colorPalette: String,
        requiredDate: String,
        comments: String
    ): CustomRequest {
        val response = ApiClient.api.createRequest(
            CreateRequest(
                userIdString = user.id,
                userEmail = user.email,
                userAlias = user.alias,
                eventType = eventType,
                dimensions = dimensions,
                materialPreference = materialPreference,
                colorPalette = colorPalette,
                requiredDate = requiredDate,
                comments = comments
            )
        )
        val created = response.toDomain()
        _requests.value = listOf(created) + _requests.value.filterNot { it.id == created.id }
        return created
    }

    fun refreshRequests() {
        val user = _activeUser.value ?: return
        refresh({ ApiClient.api.getRequests(if (user.role == UserRole.ADMIN) null else user.id) }) { result ->
            _requests.value = result.map(ApiRequest::toDomain)
        }
    }

    fun updateRequestStatus(requestId: String, status: String) {
        launchRequest {
            val updated = ApiClient.api.updateRequestStatus(requestId, RequestStatusRequest(status)).toDomain()
            _requests.value = _requests.value.map { if (it.id == requestId) updated else it }
        }
    }

    fun refreshNotifications() {
        val user = _activeUser.value ?: return
        refresh({ ApiClient.api.getNotifications(user.id) }) { result ->
            _notifications.value = result.map(ApiNotification::toDomain)
        }
    }

    fun markNotificationRead(id: String) {
        val userId = _activeUser.value?.id ?: return
        launchRequest {
            val updated = ApiClient.api.markNotificationRead(id, userId).toDomain()
            _notifications.value = _notifications.value.map { if (it.id == id) updated else it }
        }
    }

    fun markAllNotificationsRead() {
        val userId = _activeUser.value?.id ?: return
        launchRequest {
            ApiClient.api.markAllNotificationsRead(userId)
            _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        }
    }

    suspend fun createCampaign(
        title: String,
        subtitle: String,
        category: String,
        startDate: String,
        endDate: String,
        badgeText: String,
        sendPush: Boolean
    ) {
        val saved = ApiClient.api.createCampaign(
            CampaignRequest(title, subtitle, category, startDate, endDate, badgeText, true, sendPush)
        ).toDomain()
        _campaigns.value = listOf(saved) + _campaigns.value
        refreshPublicData()
    }

    private fun acceptAuthenticatedUser(user: ApiUser) {
        val token = user.accessToken ?: error("El servidor no devolvió un token de acceso.")
        ApiClient.setAccessToken(token)
        val domainUser = user.toDomain()
        _activeUser.value = domainUser
        sessionManager?.saveSession(token, domainUser)
    }

    private fun refreshPrivateData(userId: String) {
        refresh({ ApiClient.api.getRequests(if (_activeUser.value?.role == UserRole.ADMIN) null else userId) }) { result ->
            _requests.value = result.map(ApiRequest::toDomain)
        }
        refresh({ ApiClient.api.getNotifications(userId) }) { result ->
            _notifications.value = result.map(ApiNotification::toDomain)
        }
    }

    private fun <T> refresh(request: suspend () -> T, update: (T) -> Unit) {
        scope.launch {
            try {
                update(request())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError(error)
            }
        }
    }

    private fun <T> refreshSilent(request: suspend () -> T, update: (T) -> Unit) {
        scope.launch {
            try {
                update(request())
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                // Background refresh silently fails if server is temporarily unreachable
            }
        }
    }

    private fun launchRequest(request: suspend () -> Unit) {
        scope.launch {
            try {
                request()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                reportError(error)
            }
        }
    }
}

private fun ApiUser.toDomain() = UserProfile(
    id = id,
    name = name,
    alias = alias,
    email = email,
    passwordHash = "",
    phone = phone,
    role = UserRole.valueOf(role),
    avatarId = avatarId,
    avatarColorHex = avatarColorHex ?: 0xFF7B2CBF
)

private fun ApiProduct.toDomain() = MacrameProduct(
    id = id,
    name = name,
    category = category,
    price = price,
    description = description,
    dimensions = dimensions,
    materials = materials,
    isAvailable = isAvailable,
    isFavorite = isFavorite,
    isCustomOrder = isCustomOrder,
    qrCodeId = qrCodeId,
    imageResourceName = imageResourceName
)

private fun ApiEvent.toDomain() = EventShowroom(
    id, title, locationName, address, city, latitude, longitude, startDate, endDate,
    schedule, standNumber, description, status, featuredCollection
)

private fun EventShowroom.toRequest() = EventRequest(
    title, locationName, address, city, latitude, longitude, startDate, endDate,
    schedule, standNumber, description, status, featuredCollection
)

private fun ApiRequest.toDomain() = CustomRequest(
    id = id,
    folio = folio,
    userId = userId,
    userAlias = userAlias,
    eventType = eventType,
    dimensions = dimensions,
    materialPreference = materialPreference,
    colorPalette = colorPalette,
    requiredDate = requiredDate,
    comments = comments.orEmpty(),
    status = status,
    createdAt = createdAt,
    estimatedPrice = estimatedPrice
)

private fun ApiCampaign.toDomain() = MacrameCampaign(
    id = id,
    title = title,
    subtitle = subtitle,
    category = category,
    startDate = startDate,
    endDate = endDate,
    isActive = isActive,
    badgeText = badgeText.orEmpty()
)

private fun ApiCollection.toDomain() = MacrameCollection(
    id, title, subtitle, category, productCount, badgeText
)

private fun ApiNotification.toDomain() = AppNotification(
    id, title, message, date, type, isRead, targetRoute
)
