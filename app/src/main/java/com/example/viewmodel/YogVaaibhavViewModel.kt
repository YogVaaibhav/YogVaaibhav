package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.YogVaaibhavRepository
import com.example.engine.AyanamsaSystem
import com.example.engine.CityDatabase
import com.example.engine.DnaVastuAndCareerEngine
import com.example.engine.FullYogVaaibhavReport
import com.example.engine.NumerologySystem
import com.example.localization.AppLanguage
import com.example.model.CartItem
import com.example.model.CatalogDefaults
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.GuidanceConfig
import com.example.model.ProductOrder
import com.example.model.SavedReport
import com.example.model.ServiceBooking
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class YogVaaibhavViewModel(
    private val repository: YogVaaibhavRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    initialLanguage: AppLanguage = AppLanguage.EN
) : ViewModel() {

    val isAdmin: Boolean = repository.isAdminUser()

    private val _selectedLanguage = MutableStateFlow(initialLanguage)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _lastConfirmedOrder = MutableStateFlow<ProductOrder?>(null)
    val lastConfirmedOrder: StateFlow<ProductOrder?> = _lastConfirmedOrder.asStateFlow()

    private val _lastConfirmedBooking = MutableStateFlow<ServiceBooking?>(null)
    val lastConfirmedBooking: StateFlow<ServiceBooking?> = _lastConfirmedBooking.asStateFlow()

    private val _adminCustomers = MutableStateFlow<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
    val adminCustomers: StateFlow<UiState<List<UserProfile>>> = _adminCustomers.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .asUiState("Failed to load customer profile")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedReportsState: StateFlow<UiState<List<SavedReport>>> =
        repository.observeReports(currentUserId)
            .asUiState("Failed to load report history")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val ordersState: StateFlow<UiState<List<ProductOrder>>> =
        repository.observeOrders(currentUserId)
            .asUiState("Failed to load orders")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val bookingsState: StateFlow<UiState<List<ServiceBooking>>> =
        repository.observeBookings(currentUserId)
            .asUiState("Failed to load appointments")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeSupportTickets(currentUserId)
            .asUiState("Failed to load support tickets")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val guidanceConfig: StateFlow<GuidanceConfig> =
        repository.observeGuidanceConfig(currentUserId)
            .map { it ?: GuidanceConfig(id = "guidance_rules") }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(GuidanceConfig(id = "guidance_rules"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), GuidanceConfig(id = "guidance_rules"))

    val products: StateFlow<List<CatalogProduct>> =
        repository.observeActiveCatalogProducts(currentUserId)
            .map { remote -> mergeProducts(CatalogDefaults.defaultProducts, remote) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(CatalogDefaults.defaultProducts)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CatalogDefaults.defaultProducts)

    val services: StateFlow<List<CatalogService>> =
        repository.observeActiveCatalogServices(currentUserId)
            .map { remote -> mergeServices(CatalogDefaults.defaultServices, remote) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(CatalogDefaults.defaultServices)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), CatalogDefaults.defaultServices)

    val fullReport: StateFlow<FullYogVaaibhavReport?> =
        combine(profileState, guidanceConfig) { pState, config ->
            val profile = (pState as? UiState.Success)?.data
            if (profile != null && profile.hasCompleteBirthDetails()) {
                DnaVastuAndCareerEngine.generateFullReport(
                    fullName = profile.fullName,
                    birthDate = profile.birthDate,
                    birthTime = profile.birthTime,
                    birthCity = profile.birthCity,
                    latitude = profile.birthLatitude,
                    longitude = profile.birthLongitude,
                    timezoneId = profile.birthTimezoneId,
                    utcOffsetMinutes = profile.birthUtcOffsetMinutes.toInt(),
                    ayanamsaSystem = AyanamsaSystem.fromRaw(config.ayanamsaSystem),
                    numerologySystem = NumerologySystem.fromRaw(config.numerologySystem),
                    dnaVastuStrictMode = config.dnaVastuStrictMode
                )
            } else null
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    init {
        viewModelScope.launch {
            profileState.collect { state ->
                val profile = (state as? UiState.Success)?.data
                if (profile != null && profile.languageCode.isNotBlank()) {
                    _selectedLanguage.value = AppLanguage.fromCode(profile.languageCode)
                }
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun updateLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        val existing = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.saveUserProfile(existing.copy(languageCode = language.code))
        }
    }

    fun saveBirthDetailsAndGenerateReport(
        fullName: String,
        mobileNumber: String,
        mobileVerified: Boolean,
        birthDate: String,
        birthTime: String,
        birthCity: String,
        privacyAccepted: Boolean,
        onComplete: () -> Unit
    ) {
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            _feedbackMessage.value = "Please enter your full name."
            return
        }
        val geo = CityDatabase.resolveHistoricalGeo(birthCity, birthDate, birthTime)
        val lang = _selectedLanguage.value
        val existing = (profileState.value as? UiState.Success)?.data

        val updatedProfile = UserProfile(
            id = currentUserId,
            userId = currentUserId,
            fullName = cleanName,
            email = currentUserEmail,
            mobileNumber = mobileNumber.trim(),
            mobileVerified = mobileVerified || (existing?.mobileVerified == true),
            languageCode = lang.code,
            birthDate = birthDate.trim(),
            birthTime = birthTime.trim(),
            birthCity = geo.cityDisplay,
            birthLatitude = geo.latitude,
            birthLongitude = geo.longitude,
            birthTimezoneId = geo.timezoneId,
            birthUtcOffsetMinutes = geo.utcOffsetMinutes.toLong(),
            privacyConsentAccepted = privacyAccepted || (existing?.privacyConsentAccepted == true)
        )

        val config = guidanceConfig.value
        val computed = DnaVastuAndCareerEngine.generateFullReport(
            fullName = updatedProfile.fullName,
            birthDate = updatedProfile.birthDate,
            birthTime = updatedProfile.birthTime,
            birthCity = updatedProfile.birthCity,
            latitude = updatedProfile.birthLatitude,
            longitude = updatedProfile.birthLongitude,
            timezoneId = updatedProfile.birthTimezoneId,
            utcOffsetMinutes = updatedProfile.birthUtcOffsetMinutes.toInt(),
            ayanamsaSystem = AyanamsaSystem.fromRaw(config.ayanamsaSystem),
            numerologySystem = NumerologySystem.fromRaw(config.numerologySystem),
            dnaVastuStrictMode = config.dnaVastuStrictMode
        )

        viewModelScope.launch {
            _isBusy.value = true
            val profileResult = repository.saveUserProfile(updatedProfile)
            if (profileResult.isFailure) {
                _isBusy.value = false
                _feedbackMessage.value = profileResult.exceptionOrNull()?.localizedMessage
                    ?: "Could not save birth details."
                return@launch
            }

            val snapshot = SavedReport(
                userId = currentUserId,
                fullName = computed.fullName,
                birthDate = computed.birthDate,
                birthTime = computed.birthTime,
                birthCity = computed.birthCity,
                lagnaSign = computed.vedic.lagnaRashi.sanskritName,
                rashiSign = computed.vedic.moonRashi.sanskritName,
                nakshatra = "${computed.vedic.moonNakshatra} P${computed.vedic.moonNakshatraPada}",
                birthNumber = computed.numerology.birthNumber.toLong(),
                destinyNumber = computed.numerology.destinyNumber.toLong(),
                nameNumber = computed.numerology.nameNumber.toLong(),
                careerPrimaryPath = computed.career.primaryPath,
                dnaVastuArchetype = computed.dnaVastu.archetypeTitle,
                summaryNote = computed.dnaVastu.personalGuidance.take(580),
                recommendedProductCodes = computed.recommendedProducts.map { it.productCode }
            )
            repository.saveReportSnapshot(snapshot)
            _isBusy.value = false
            _feedbackMessage.value = "Automatic reports generated and saved."
            onComplete()
        }
    }

    // --- CART & COMMERCE ---

    fun addToCart(product: CatalogProduct) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.product.code == product.code }
        if (idx >= 0) {
            current[idx] = current[idx].copy(quantity = (current[idx].quantity + 1).coerceAtMost(20))
        } else {
            current.add(CartItem(product, 1))
        }
        _cartItems.value = current
        _feedbackMessage.value = "${product.name} added to cart"
    }

    fun updateCartQuantity(productCode: String, delta: Int) {
        val current = _cartItems.value.toMutableList()
        val idx = current.indexOfFirst { it.product.code == productCode }
        if (idx >= 0) {
            val nextQty = current[idx].quantity + delta
            if (nextQty <= 0) current.removeAt(idx)
            else current[idx] = current[idx].copy(quantity = nextQty.coerceAtMost(20))
            _cartItems.value = current
        }
    }

    fun buyNow(product: CatalogProduct) {
        _cartItems.value = listOf(CartItem(product, 1))
    }

    fun cartSubtotalInr(): Long = _cartItems.value.sumOf { it.product.priceInr * it.quantity }
    fun cartGstInr(): Long = (cartSubtotalInr() * 18L) / 100L
    fun cartTotalInr(): Long = cartSubtotalInr() + cartGstInr()

    fun placeOrder(
        shippingAddress: String,
        paymentMethod: String,
        onSuccess: (ProductOrder) -> Unit
    ) {
        val items = _cartItems.value
        if (items.isEmpty()) {
            _feedbackMessage.value = "Your cart is empty."
            return
        }
        if (shippingAddress.trim().length < 6) {
            _feedbackMessage.value = "Please enter a valid delivery address."
            return
        }
        val profile = (profileState.value as? UiState.Success)?.data
        val subtotal = cartSubtotalInr()
        val gst = cartGstInr()
        val total = subtotal + gst
        val summary = items.joinToString(", ") { "${it.product.name} ×${it.quantity}" }
        val suffix = (System.currentTimeMillis() % 100000).toString().padStart(5, '0')
        val order = ProductOrder(
            userId = currentUserId,
            invoiceNumber = "YV-2026-$suffix",
            customerName = profile?.fullName?.ifBlank { currentUserDisplayName } ?: currentUserDisplayName.ifBlank { "Customer" },
            customerMobile = profile?.mobileNumber.orEmpty(),
            shippingAddress = shippingAddress.trim(),
            itemsSummary = summary,
            itemCount = items.sumOf { it.quantity }.toLong(),
            subtotalInr = subtotal,
            gstInr = gst,
            totalInr = total,
            paymentMethod = paymentMethod,
            paymentReference = "TXN-$paymentMethod-$suffix",
            status = "CONFIRMED"
        )
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createOrder(order)
            _isBusy.value = false
            result.onSuccess { created ->
                _cartItems.value = emptyList()
                _lastConfirmedOrder.value = created
                _feedbackMessage.value = "Order ${created.invoiceNumber} confirmed!"
                onSuccess(created)
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to place order."
            }
        }
    }

    fun bookConsultancyService(
        service: CatalogService,
        appointmentDate: String,
        appointmentSlot: String,
        notes: String,
        paymentMethod: String,
        onSuccess: (ServiceBooking) -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val suffix = (System.currentTimeMillis() % 100000).toString().padStart(5, '0')
        val booking = ServiceBooking(
            userId = currentUserId,
            bookingCode = "APT-2026-$suffix",
            serviceCode = service.code,
            serviceTitle = service.title,
            customerName = profile?.fullName?.ifBlank { currentUserDisplayName } ?: currentUserDisplayName.ifBlank { "Customer" },
            customerMobile = profile?.mobileNumber.orEmpty(),
            appointmentDate = appointmentDate,
            appointmentSlot = appointmentSlot,
            consultationNotes = notes.trim(),
            amountInr = service.priceInr,
            paymentMethod = paymentMethod,
            paymentReference = "SVC-$paymentMethod-$suffix",
            status = "CONFIRMED"
        )
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createServiceBooking(booking)
            _isBusy.value = false
            result.onSuccess { created ->
                _lastConfirmedBooking.value = created
                _feedbackMessage.value = "Appointment ${created.bookingCode} booked!"
                onSuccess(created)
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Failed to book appointment."
            }
        }
    }

    fun submitSupportTicket(subject: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createSupportTicket(subject, message)
            _isBusy.value = false
            res.onSuccess {
                _feedbackMessage.value = "Support inquiry submitted."
                onDone()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Unable to submit inquiry."
            }
        }
    }

    fun deleteAccountData(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteAllUserData()
            _isBusy.value = false
            res.onSuccess {
                _cartItems.value = emptyList()
                onDeleted()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Could not delete cloud data."
            }
        }
    }

    // --- ADMIN ACTIONS ---

    fun loadAdminCustomers() {
        if (!isAdmin) return
        viewModelScope.launch {
            _adminCustomers.value = UiState.Loading
            val res = repository.adminFetchAllCustomers()
            _adminCustomers.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Admin access required") }
            )
        }
    }

    fun adminSaveProductPrice(product: CatalogProduct, newPriceInr: Long) {
        if (!isAdmin) return
        viewModelScope.launch {
            val res = repository.adminUpsertProduct(product.copy(priceInr = newPriceInr))
            _feedbackMessage.value = if (res.isSuccess) "Updated ${product.name} price to ₹$newPriceInr"
            else res.exceptionOrNull()?.localizedMessage ?: "Update failed"
        }
    }

    fun adminSaveServicePrice(service: CatalogService, newPriceInr: Long) {
        if (!isAdmin) return
        viewModelScope.launch {
            val res = repository.adminUpsertService(service.copy(priceInr = newPriceInr))
            _feedbackMessage.value = if (res.isSuccess) "Updated ${service.title} price to ₹$newPriceInr"
            else res.exceptionOrNull()?.localizedMessage ?: "Update failed"
        }
    }

    fun adminUpdateGuidanceConfig(
        ayanamsa: String,
        numerology: String,
        strictMode: Boolean,
        announcement: String
    ) {
        if (!isAdmin) return
        viewModelScope.launch {
            val res = repository.adminSaveGuidanceConfig(
                GuidanceConfig(
                    id = "guidance_rules",
                    ayanamsaSystem = ayanamsa,
                    numerologySystem = numerology,
                    dnaVastuStrictMode = strictMode,
                    announcementBanner = announcement,
                    updatedBy = currentUserEmail
                )
            )
            _feedbackMessage.value = if (res.isSuccess) "Calculation rules & banner updated."
            else res.exceptionOrNull()?.localizedMessage ?: "Could not save rules."
        }
    }

    private fun mergeProducts(
        defaults: List<CatalogProduct>,
        overrides: List<CatalogProduct>
    ): List<CatalogProduct> {
        if (overrides.isEmpty()) return defaults
        val overrideByCode = overrides.associateBy { it.code.uppercase() }
        val mergedDefaults = defaults.map { def -> overrideByCode[def.code.uppercase()] ?: def }
        val extraRemote = overrides.filter { ov -> defaults.none { it.code.equals(ov.code, ignoreCase = true) } }
        return mergedDefaults + extraRemote
    }

    private fun mergeServices(
        defaults: List<CatalogService>,
        overrides: List<CatalogService>
    ): List<CatalogService> {
        if (overrides.isEmpty()) return defaults
        val overrideByCode = overrides.associateBy { it.code.uppercase() }
        val mergedDefaults = defaults.map { def -> overrideByCode[def.code.uppercase()] ?: def }
        val extraRemote = overrides.filter { ov -> defaults.none { it.code.equals(ov.code, ignoreCase = true) } }
        return mergedDefaults + extraRemote
    }

    private fun <T> Flow<T>.asUiState(fallbackMessage: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, fallbackMessage, root)
                emit(UiState.Error(root.localizedMessage ?: fallbackMessage))
            }

    private companion object {
        const val TAG = "YogVaaibhavVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
