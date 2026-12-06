package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val DEFAULT_INFO_SOURCE = "Mobi World Staff Entry"
const val NO_API_INFO_SOURCE = "No Connected Manufacturer API — Staff Entry Available"

enum class ActivationStatus(val displayLabel: String) {
    ACTIVATED("Activated"),
    NOT_ACTIVATED("Not Activated"),
    UNKNOWN("Unknown");

    companion object {
        fun fromRaw(raw: String?): ActivationStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: UNKNOWN
    }
}

enum class SearchResultStatus(val displayLabel: String) {
    FOUND("In Registry"),
    NOT_FOUND("Not Registered");

    companion object {
        fun fromRaw(raw: String?): SearchResultStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NOT_FOUND
    }
}

enum class WarrantyState(val displayLabel: String) {
    ACTIVE("Active Warranty"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Warranty Expired"),
    UNSPECIFIED("No Warranty Set")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class PhoneRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val imei: String = "",
    val brand: String = "",
    val model: String = "",
    val activationStatus: String = ActivationStatus.UNKNOWN.name,
    val activationDate: String? = null,
    val warrantyStartDate: String? = null,
    val warrantyExpiryDate: String? = null,
    val warrantyMonths: Long? = null,
    val informationSource: String = DEFAULT_INFO_SOURCE,
    val customerName: String? = null,
    val notes: String? = null,
    val updatedByEmail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedStatus: ActivationStatus
        get() = ActivationStatus.fromRaw(activationStatus)
}

@Keep
@IgnoreExtraProperties
data class SearchHistoryRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val imei: String = "",
    val brand: String = "Unregistered",
    val model: String = "Not in Mobi World Registry",
    val activationStatus: String = ActivationStatus.UNKNOWN.name,
    val searchResult: String = SearchResultStatus.NOT_FOUND.name,
    val informationSource: String = NO_API_INFO_SOURCE,
    val searchedByEmail: String? = null,
    @ServerTimestamp val searchedAt: Timestamp? = null
) {
    val resolvedStatus: ActivationStatus
        get() = ActivationStatus.fromRaw(activationStatus)

    val resolvedResult: SearchResultStatus
        get() = SearchResultStatus.fromRaw(searchResult)
}

data class ImeiLookupResult(
    val imei: String,
    val record: PhoneRecord?,
    val searchDateDisplay: String,
    val luhnValid: Boolean,
    val informationSource: String
) {
    val found: Boolean get() = record != null
    val activationStatus: ActivationStatus
        get() = record?.resolvedStatus ?: ActivationStatus.UNKNOWN
}

data class DashboardMetrics(
    val totalRegistered: Int = 0,
    val activatedCount: Int = 0,
    val notActivatedCount: Int = 0,
    val unknownCount: Int = 0,
    val activeWarrantyCount: Int = 0,
    val expiringSoonCount: Int = 0,
    val expiredWarrantyCount: Int = 0
)

data class PhoneFormInput(
    val isEditing: Boolean = false,
    val imei: String = "",
    val brand: String = "",
    val model: String = "",
    val activationStatus: ActivationStatus = ActivationStatus.NOT_ACTIVATED,
    val activationDate: String = "",
    val warrantyStartDate: String = "",
    val warrantyExpiryDate: String = "",
    val warrantyMonths: String = "12",
    val informationSource: String = DEFAULT_INFO_SOURCE,
    val customerName: String = "",
    val notes: String = ""
)

enum class AppTab(val label: String) {
    HOME("Home"),
    SCAN("Scan IMEI"),
    HISTORY("History"),
    ADMIN("Admin")
}
