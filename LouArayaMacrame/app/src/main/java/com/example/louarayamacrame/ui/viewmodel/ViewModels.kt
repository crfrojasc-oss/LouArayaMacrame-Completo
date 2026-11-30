package com.example.louarayamacrame.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.louarayamacrame.data.QrRepository
import com.example.louarayamacrame.data.remote.BackendRepository
import com.example.louarayamacrame.data.remote.apiErrorMessage
import com.example.louarayamacrame.model.CustomRequest
import com.example.louarayamacrame.model.EventShowroom
import com.example.louarayamacrame.model.MacrameProduct
import com.example.louarayamacrame.model.QrScanHistoryItem
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    val activeUser: StateFlow<UserProfile?> = BackendRepository.activeUser
    val registeredUsers: StateFlow<List<UserProfile>> = MutableStateFlow(emptyList())

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError = _registerError.asStateFlow()

    private val _registerSuccess = MutableStateFlow(false)
    val registerSuccess = _registerSuccess.asStateFlow()

    suspend fun login(emailOrAlias: String, password: String): Boolean {
        _loginError.value = null
        if (emailOrAlias.isBlank() || password.isBlank()) {
            _loginError.value = "Por favor ingresa correo/alias y contraseña."
            return false
        }
        return try {
            BackendRepository.login(emailOrAlias, password)
            true
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e("AuthViewModel", "Login request failed", error)
            _loginError.value = apiErrorMessage(error)
            false
        }
    }

    fun register(
        name: String,
        alias: String,
        email: String,
        password: String,
        confirmPassword: String,
        phone: String,
        avatarId: String
    ) {
        _registerError.value = null
        _registerSuccess.value = false

        when {
            name.trim().length < 5 || alias.trim().length < 5 -> {
                _registerError.value = "El nombre y el alias deben tener al menos 5 caracteres."
                return
            }
            phone.filter(Char::isDigit).length != 9 -> {
                _registerError.value = "El teléfono debe tener 9 dígitos."
                return
            }
            password.length < 7 -> {
                _registerError.value = "La contraseña debe tener al menos 7 caracteres."
                return
            }
            password != confirmPassword -> {
                _registerError.value = "Las contraseñas no coinciden."
                return
            }
        }

        viewModelScope.launch {
            try {
                BackendRepository.register(name, alias, email, phone, password, avatarId)
                _registerSuccess.value = true
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _registerError.value = apiErrorMessage(error)
            }
        }
    }

    suspend fun updateProfile(name: String, alias: String, phone: String, avatarId: String) =
        BackendRepository.updateProfile(name, alias, phone, avatarId)

    fun logout() {
        BackendRepository.logout()
    }

    fun clearErrors() {
        _loginError.value = null
        _registerError.value = null
        _registerSuccess.value = false
    }
}

class DashboardViewModel : ViewModel() {
    val activeUser = BackendRepository.activeUser
    val collections = BackendRepository.collections
    val products = BackendRepository.products
    val notifications = BackendRepository.notifications

    val unreadCount: StateFlow<Int> = notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)
}

class MapViewModel : ViewModel() {
    val allEvents = BackendRepository.events

    private val _selectedCity = MutableStateFlow("Todas")
    val selectedCity = _selectedCity.asStateFlow()

    private val _selectedStatus = MutableStateFlow("Todos")
    val selectedStatus = _selectedStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedEvent = MutableStateFlow<EventShowroom?>(null)
    val selectedEvent = _selectedEvent.asStateFlow()

    val filteredEvents: StateFlow<List<EventShowroom>> = combine(
        allEvents,
        _selectedCity,
        _selectedStatus,
        _searchQuery
    ) { eventsList, city, status, query ->
        eventsList.filter { event ->
            val matchesCity = city == "Todas" || event.city.equals(city, ignoreCase = true)
            val matchesStatus = status == "Todos" || event.status.equals(status, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    event.title.contains(query, ignoreCase = true) ||
                    event.locationName.contains(query, ignoreCase = true) ||
                    event.city.contains(query, ignoreCase = true)
            matchesCity && matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            allEvents.collect { events ->
                if (_selectedEvent.value == null) _selectedEvent.value = events.firstOrNull()
            }
        }
    }

    fun setCity(city: String) {
        _selectedCity.value = city
    }

    fun setStatus(status: String) {
        _selectedStatus.value = status
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectEvent(event: EventShowroom?) {
        _selectedEvent.value = event
    }

    suspend fun addEvent(
        title: String,
        locationName: String,
        address: String,
        city: String,
        schedule: String,
        standNumber: String,
        description: String
    ) {
        _selectedEvent.value = BackendRepository.addEvent(
            EventShowroom(
                id = "",
                title = title,
                locationName = locationName,
                address = address,
                city = city,
                latitude = -33.4000,
                longitude = -70.5700,
                startDate = "Por definir",
                endDate = "Por definir",
                schedule = schedule,
                standNumber = standNumber,
                description = description,
                status = "Próximo",
                featuredCollection = "Colección General"
            )
        )
    }
}

class CatalogViewModel : ViewModel() {
    val products = BackendRepository.products

    private val _selectedCategory = MutableStateFlow("Todas")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredProducts: StateFlow<List<MacrameProduct>> = combine(
        products,
        _selectedCategory,
        _searchQuery
    ) { list, category, query ->
        list.filter { product ->
            val matchesCategory = category == "Todas" || product.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.materials.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val favoriteProducts: StateFlow<List<MacrameProduct>> = products.map { list ->
        list.filter { it.isFavorite }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(productId: String) {
        BackendRepository.toggleFavorite(productId)
    }

    fun getProductById(id: String): MacrameProduct? = BackendRepository.findProductById(id)

    fun getProductByQrCode(code: String): MacrameProduct? = BackendRepository.findProductByQr(code)

    suspend fun findProductByQrCode(code: String): MacrameProduct? {
        val local = BackendRepository.findProductByQr(code)
        if (local != null) return local
        return try {
            BackendRepository.fetchProductByQr(code)
        } catch (_: Exception) {
            null
        }
    }
}

class RequestViewModel : ViewModel() {
    val allRequests = BackendRepository.requests

    init {
        BackendRepository.refreshRequests()
    }

    fun refreshRequests() {
        BackendRepository.refreshRequests()
    }

    fun getRequestsForUser(userId: String): List<CustomRequest> =
        allRequests.value.filter { it.userId == userId }

    suspend fun createRequest(
        user: UserProfile,
        eventType: String,
        dimensions: String,
        materialPreference: String,
        colorPalette: String,
        requiredDate: String,
        comments: String
    ): CustomRequest = BackendRepository.createRequest(
        user, eventType, dimensions, materialPreference, colorPalette, requiredDate, comments
    )

    fun updateStatus(requestId: String, newStatus: String) {
        BackendRepository.updateRequestStatus(requestId, newStatus)
    }
}

class NotificationViewModel : ViewModel() {
    val notifications = BackendRepository.notifications

    val unreadCount: StateFlow<Int> = notifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    init {
        BackendRepository.refreshNotifications()
    }

    fun markAsRead(id: String) {
        BackendRepository.markNotificationRead(id)
    }

    fun markAllAsRead() {
        BackendRepository.markAllNotificationsRead()
    }
}

class AdminViewModel : ViewModel() {
    val campaigns = BackendRepository.campaigns
    val scanHistory = QrRepository.scanHistory

    suspend fun saveProduct(
        id: String?,
        name: String,
        category: String,
        price: Double,
        description: String,
        dimensions: String,
        materials: String,
        isAvailable: Boolean,
        isCustomOrder: Boolean,
        qrCodeId: String,
        imageResourceName: String? = null
    ) {
        val productId = id.orEmpty()
        val existingProduct = BackendRepository.findProductById(productId)
        val product = MacrameProduct(
            id = productId,
            name = name,
            category = category,
            price = price,
            description = description,
            dimensions = dimensions,
            materials = materials,
            isAvailable = isAvailable,
            isFavorite = existingProduct?.isFavorite ?: false,
            isCustomOrder = isCustomOrder,
            qrCodeId = qrCodeId,
            imageResourceName = imageResourceName.takeUnless { it.isNullOrBlank() } ?: existingProduct?.imageResourceName
        )
        BackendRepository.saveProduct(product)
    }

    suspend fun deleteProduct(productId: String) = BackendRepository.deleteProduct(productId)

    suspend fun createCampaign(
        title: String,
        subtitle: String,
        category: String,
        startDate: String,
        endDate: String,
        badgeText: String,
        sendPush: Boolean
    ) {
        BackendRepository.createCampaign(title, subtitle, category, startDate, endDate, badgeText, sendPush)
    }

    fun recordQrScan(qrCode: String, product: MacrameProduct?) {
        QrRepository.recordScan(qrCode, product)
    }
}
