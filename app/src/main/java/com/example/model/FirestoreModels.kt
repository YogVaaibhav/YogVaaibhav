package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val mobileVerified: Boolean = false,
    val languageCode: String = "en",
    val birthDate: String = "",
    val birthTime: String = "",
    val birthCity: String = "",
    val birthLatitude: Double = 23.0225,
    val birthLongitude: Double = 72.5714,
    val birthTimezoneId: String = "Asia/Kolkata",
    val birthUtcOffsetMinutes: Long = 330L,
    val privacyConsentAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun hasCompleteBirthDetails(): Boolean =
        fullName.isNotBlank() && birthDate.isNotBlank() && birthTime.isNotBlank() && birthCity.isNotBlank()
}

@Keep
@IgnoreExtraProperties
data class SavedReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val birthDate: String = "",
    val birthTime: String = "",
    val birthCity: String = "",
    val lagnaSign: String = "",
    val rashiSign: String = "",
    val nakshatra: String = "",
    val birthNumber: Long = 1L,
    val destinyNumber: Long = 1L,
    val nameNumber: Long = 1L,
    val careerPrimaryPath: String = "BUSINESS",
    val dnaVastuArchetype: String = "",
    val summaryNote: String = "",
    val recommendedProductCodes: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val invoiceNumber: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val shippingAddress: String = "",
    val itemsSummary: String = "",
    val itemCount: Long = 1L,
    val subtotalInr: Long = 0L,
    val gstInr: Long = 0L,
    val totalInr: Long = 0L,
    val paymentMethod: String = "UPI",
    val paymentReference: String = "",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceBooking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingCode: String = "",
    val serviceCode: String = "",
    val serviceTitle: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val appointmentDate: String = "",
    val appointmentSlot: String = "",
    val consultationNotes: String = "",
    val amountInr: Long = 0L,
    val paymentMethod: String = "UPI",
    val paymentReference: String = "",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogProduct(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val priceInr: Long = 0L,
    val description: String = "",
    val intendedPurpose: String = "",
    val usageInstructions: String = "",
    val recommendationCategory: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogService(
    @DocumentId val id: String = "",
    val code: String = "",
    val title: String = "",
    val priceInr: Long = 0L,
    val durationMinutes: Long = 60L,
    val description: String = "",
    val deliverables: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GuidanceConfig(
    @DocumentId val id: String = "",
    val ayanamsaSystem: String = "LAHIRI",
    val numerologySystem: String = "CHALDEAN",
    val dnaVastuStrictMode: Boolean = true,
    val announcementBanner: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val product: CatalogProduct,
    val quantity: Int = 1
)
