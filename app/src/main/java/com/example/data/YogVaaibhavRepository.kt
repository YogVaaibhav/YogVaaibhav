package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.GuidanceConfig
import com.example.model.ProductOrder
import com.example.model.SavedReport
import com.example.model.ServiceBooking
import com.example.model.SupportTicket
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class YogVaaibhavRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentUserEmail(): String = auth.currentUser?.email.orEmpty()

    fun isAdminUser(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("info.yogvaibhav@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    fun observeReports(userId: String): Flow<List<SavedReport>> = flow {
        val path = "users/$userId/reports"
        emitAll(
            db.collection("users").document(userId).collection("reports")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeOrders(userId: String): Flow<List<ProductOrder>> = flow {
        val path = "users/$userId/orders"
        emitAll(
            db.collection("users").document(userId).collection("orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProductOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeBookings(userId: String): Flow<List<ServiceBooking>> = flow {
        val path = "users/$userId/bookings"
        emitAll(
            db.collection("users").document(userId).collection("bookings")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeSupportTickets(userId: String): Flow<List<SupportTicket>> = flow {
        val path = "users/$userId/support_tickets"
        emitAll(
            db.collection("users").document(userId).collection("support_tickets")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeActiveCatalogProducts(userId: String): Flow<List<CatalogProduct>> = flow {
        val path = "catalog_products"
        emitAll(
            db.collection("catalog_products")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    emit(emptyList())
                }
        )
    }

    fun observeActiveCatalogServices(userId: String): Flow<List<CatalogService>> = flow {
        val path = "catalog_services"
        emitAll(
            db.collection("catalog_services")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, userId)
                    emit(emptyList())
                }
        )
    }

    fun observeGuidanceConfig(userId: String): Flow<GuidanceConfig?> = flow {
        val path = "app_config/guidance_rules"
        emitAll(
            db.collection("app_config").document("guidance_rules")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(GuidanceConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.GET, path, userId)
                    emit(null)
                }
        )
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            val safeName = profile.fullName.trim().ifBlank { auth.currentUser?.displayName ?: "Seeker" }.take(100)
            val safeLang = if (profile.languageCode in listOf("en", "hi", "gu", "mr")) profile.languageCode else "en"
            val safeTz = profile.birthTimezoneId.ifBlank { "Asia/Kolkata" }.take(64)

            if (!existingSnap.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to (profile.email.ifBlank { currentUserEmail() }).take(160),
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "mobileVerified" to profile.mobileVerified,
                    "languageCode" to safeLang,
                    "birthDate" to profile.birthDate.trim().take(20),
                    "birthTime" to profile.birthTime.trim().take(10),
                    "birthCity" to profile.birthCity.trim().take(120),
                    "birthLatitude" to profile.birthLatitude.coerceIn(-90.0, 90.0),
                    "birthLongitude" to profile.birthLongitude.coerceIn(-180.0, 180.0),
                    "birthTimezoneId" to safeTz,
                    "birthUtcOffsetMinutes" to profile.birthUtcOffsetMinutes.coerceIn(-720L, 840L),
                    "privacyConsentAccepted" to profile.privacyConsentAccepted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "fullName" to safeName,
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "mobileVerified" to profile.mobileVerified,
                    "languageCode" to safeLang,
                    "birthDate" to profile.birthDate.trim().take(20),
                    "birthTime" to profile.birthTime.trim().take(10),
                    "birthCity" to profile.birthCity.trim().take(120),
                    "birthLatitude" to profile.birthLatitude.coerceIn(-90.0, 90.0),
                    "birthLongitude" to profile.birthLongitude.coerceIn(-180.0, 180.0),
                    "birthTimezoneId" to safeTz,
                    "birthUtcOffsetMinutes" to profile.birthUtcOffsetMinutes.coerceIn(-720L, 840L),
                    "privacyConsentAccepted" to profile.privacyConsentAccepted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveReportSnapshot(report: SavedReport): Result<String> {
        var path = "users/unauthenticated/reports"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("reports").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "fullName" to report.fullName.trim().ifBlank { "Seeker" }.take(100),
                "birthDate" to report.birthDate.ifBlank { "1992-05-14" }.take(20),
                "birthTime" to report.birthTime.ifBlank { "09:30" }.take(10),
                "birthCity" to report.birthCity.ifBlank { "Ahmedabad, Gujarat, India" }.take(120),
                "lagnaSign" to report.lagnaSign.ifBlank { "Mesha" }.take(60),
                "rashiSign" to report.rashiSign.ifBlank { "Tula" }.take(60),
                "nakshatra" to report.nakshatra.ifBlank { "Swati" }.take(60),
                "birthNumber" to report.birthNumber.coerceIn(1L, 9L),
                "destinyNumber" to report.destinyNumber.coerceIn(1L, 9L),
                "nameNumber" to report.nameNumber.coerceIn(1L, 9L),
                "careerPrimaryPath" to if (report.careerPrimaryPath in listOf("JOB", "BUSINESS", "SELF_EMPLOYMENT")) report.careerPrimaryPath else "BUSINESS",
                "dnaVastuArchetype" to report.dnaVastuArchetype.ifBlank { "Solar-Agni Executive Signature" }.take(120),
                "summaryNote" to report.summaryNote.ifBlank { "Automatic YogVaaibhav Guidance Report" }.take(600),
                "recommendedProductCodes" to report.recommendedProductCodes.take(10),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOrder(order: ProductOrder): Result<ProductOrder> {
        var path = "users/unauthenticated/orders"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("orders").document()
            path = docRef.path
            val safeMethod = if (order.paymentMethod in listOf("UPI", "CARD", "NETBANKING")) order.paymentMethod else "UPI"
            val payload = mapOf(
                "userId" to uid,
                "invoiceNumber" to order.invoiceNumber.take(40),
                "customerName" to order.customerName.trim().ifBlank { "Customer" }.take(100),
                "customerMobile" to order.customerMobile.trim().take(20),
                "shippingAddress" to order.shippingAddress.trim().ifBlank { "India" }.padEnd(4, ' ').take(300),
                "itemsSummary" to order.itemsSummary.trim().ifBlank { "YogVaaibhav Product" }.take(500),
                "itemCount" to order.itemCount.coerceIn(1L, 100L),
                "subtotalInr" to order.subtotalInr.coerceAtLeast(0L),
                "gstInr" to order.gstInr.coerceAtLeast(0L),
                "totalInr" to order.totalInr.coerceAtLeast(0L),
                "paymentMethod" to safeMethod,
                "paymentReference" to order.paymentReference.ifBlank { "PAY-${System.currentTimeMillis()}" }.take(80),
                "status" to "CONFIRMED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(order.copy(id = docRef.id, userId = uid, status = "CONFIRMED"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createServiceBooking(booking: ServiceBooking): Result<ServiceBooking> {
        var path = "users/unauthenticated/bookings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("bookings").document()
            path = docRef.path
            val safeMethod = if (booking.paymentMethod in listOf("UPI", "CARD", "NETBANKING")) booking.paymentMethod else "UPI"
            val payload = mapOf(
                "userId" to uid,
                "bookingCode" to booking.bookingCode.take(40),
                "serviceCode" to booking.serviceCode.take(60),
                "serviceTitle" to booking.serviceTitle.take(140),
                "customerName" to booking.customerName.trim().ifBlank { "Customer" }.take(100),
                "customerMobile" to booking.customerMobile.trim().take(20),
                "appointmentDate" to booking.appointmentDate.take(30),
                "appointmentSlot" to booking.appointmentSlot.take(40),
                "consultationNotes" to booking.consultationNotes.trim().take(500),
                "amountInr" to booking.amountInr.coerceAtLeast(0L),
                "paymentMethod" to safeMethod,
                "paymentReference" to booking.paymentReference.ifBlank { "SVC-${System.currentTimeMillis()}" }.take(80),
                "status" to "CONFIRMED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(booking.copy(id = docRef.id, userId = uid, status = "CONFIRMED"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createSupportTicket(subject: String, message: String): Result<Unit> {
        var path = "users/unauthenticated/support_tickets"
        return try {
            val uid = requireUserId()
            require(subject.trim().length >= 2) { "Please enter a brief subject." }
            require(message.trim().length >= 4) { "Please enter your message." }
            val docRef = db.collection("users").document(uid).collection("support_tickets").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.trim().take(120),
                "message" to message.trim().take(1000),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val userDoc = db.collection("users").document(uid)
            for (sub in listOf("reports", "orders", "bookings", "support_tickets")) {
                val snap = userDoc.collection(sub).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            userDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS (Guarded by isAdmin() in Firestore Rules) ---

    suspend fun adminFetchAllCustomers(): Result<List<UserProfile>> {
        return try {
            requireUserId()
            val snap = db.collection("users").get().await()
            val list = snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users")
            Result.failure(e)
        }
    }

    suspend fun adminUpsertProduct(product: CatalogProduct): Result<Unit> {
        val docId = product.id.ifBlank { product.code.lowercase() }
        val path = "catalog_products/$docId"
        return try {
            requireUserId()
            val ref = db.collection("catalog_products").document(docId)
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "code" to product.code.take(60),
                        "name" to product.name.trim().take(100),
                        "priceInr" to product.priceInr.coerceIn(1L, 1_000_000L),
                        "description" to product.description.trim().take(600),
                        "intendedPurpose" to product.intendedPurpose.trim().take(400),
                        "usageInstructions" to product.usageInstructions.trim().take(500),
                        "recommendationCategory" to product.recommendationCategory.trim().take(80),
                        "active" to product.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to product.name.trim().take(100),
                        "priceInr" to product.priceInr.coerceIn(1L, 1_000_000L),
                        "description" to product.description.trim().take(600),
                        "intendedPurpose" to product.intendedPurpose.trim().take(400),
                        "usageInstructions" to product.usageInstructions.trim().take(500),
                        "recommendationCategory" to product.recommendationCategory.trim().take(80),
                        "active" to product.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpsertService(service: CatalogService): Result<Unit> {
        val docId = service.id.ifBlank { service.code.lowercase() }
        val path = "catalog_services/$docId"
        return try {
            requireUserId()
            val ref = db.collection("catalog_services").document(docId)
            val existing = ref.get().await()
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "code" to service.code.take(60),
                        "title" to service.title.trim().take(140),
                        "priceInr" to service.priceInr.coerceIn(1L, 1_000_000L),
                        "durationMinutes" to service.durationMinutes.coerceIn(15L, 480L),
                        "description" to service.description.trim().take(600),
                        "deliverables" to service.deliverables.trim().take(500),
                        "active" to service.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "title" to service.title.trim().take(140),
                        "priceInr" to service.priceInr.coerceIn(1L, 1_000_000L),
                        "durationMinutes" to service.durationMinutes.coerceIn(15L, 480L),
                        "description" to service.description.trim().take(600),
                        "deliverables" to service.deliverables.trim().take(500),
                        "active" to service.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveGuidanceConfig(config: GuidanceConfig): Result<Unit> {
        val path = "app_config/guidance_rules"
        return try {
            requireUserId()
            val ref = db.collection("app_config").document("guidance_rules")
            val existing = ref.get().await()
            val ayanamsa = if (config.ayanamsaSystem in listOf("LAHIRI", "KP", "RAMAN")) config.ayanamsaSystem else "LAHIRI"
            val numSys = if (config.numerologySystem in listOf("CHALDEAN", "PYTHAGOREAN")) config.numerologySystem else "CHALDEAN"
            val updatedBy = currentUserEmail().ifBlank { "admin" }.take(160)
            if (!existing.exists()) {
                ref.set(
                    mapOf(
                        "ayanamsaSystem" to ayanamsa,
                        "numerologySystem" to numSys,
                        "dnaVastuStrictMode" to config.dnaVastuStrictMode,
                        "announcementBanner" to config.announcementBanner.trim().take(300),
                        "updatedBy" to updatedBy,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "ayanamsaSystem" to ayanamsa,
                        "numerologySystem" to numSys,
                        "dnaVastuStrictMode" to config.dnaVastuStrictMode,
                        "announcementBanner" to config.announcementBanner.trim().take(300),
                        "updatedBy" to updatedBy,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        op: OperationType,
        path: String,
        expectedUid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
