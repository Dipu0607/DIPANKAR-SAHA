package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ActivationStatus
import com.example.model.DEFAULT_INFO_SOURCE
import com.example.model.ImeiLookupResult
import com.example.model.NO_API_INFO_SOURCE
import com.example.model.PhoneFormInput
import com.example.model.PhoneRecord
import com.example.model.SearchHistoryRecord
import com.example.model.SearchResultStatus
import com.example.util.DateAndWarrantyUtils
import com.example.util.ImeiValidator
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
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

private const val OWNER_ADMIN_EMAIL = "dipankarsaha9233@gmail.com"

class MobiWorldRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Staff must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    suspend fun ensureStaffProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() }?.take(100)
                ?: user.email?.substringBefore("@")?.take(100)
                ?: "Mobi World Staff"
            val email = user.email?.take(150)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "shopName" to "Mobi World",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to displayName,
                    "email" to email,
                    "shopName" to "Mobi World",
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsVerifiedAdmin(user: FirebaseUser): Boolean {
        if (user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        val path = "admins/${user.uid}"
        return try {
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    fun observePhones(userId: String): Flow<List<PhoneRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user listener." }
        val path = "users/$userId/phones"
        emitAll(
            db.collection("users").document(userId).collection("phones")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PhoneRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSearchHistory(userId: String): Flow<List<SearchHistoryRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user listener." }
        val path = "users/$userId/search_history"
        emitAll(
            db.collection("users").document(userId).collection("search_history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SearchHistoryRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.searchedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun lookupImeiAndRecordHistory(
        userId: String,
        staffEmail: String?,
        rawImei: String
    ): Result<ImeiLookupResult> {
        val imei = ImeiValidator.sanitizeDigits(rawImei)
        if (!ImeiValidator.isExactFifteenDigits(imei)) {
            return Result.failure(IllegalArgumentException("IMEI must be exactly 15 numeric digits."))
        }
        val phonePath = "users/$userId/phones/$imei"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }

            val doc = db.collection("users").document(userId)
                .collection("phones").document(imei)
                .get()
                .await()

            val record = if (doc.exists()) {
                doc.toObject(PhoneRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }

            val sourceLabel = record?.informationSource?.takeIf { it.isNotBlank() }
                ?: NO_API_INFO_SOURCE

            val historyDocRef = db.collection("users").document(userId)
                .collection("search_history").document()

            val historyPayload = mapOf(
                "ownerId" to userId,
                "imei" to imei,
                "brand" to (record?.brand?.takeIf { it.isNotBlank() } ?: "Unregistered").take(60),
                "model" to (record?.model?.takeIf { it.isNotBlank() } ?: "Not in Mobi World Registry").take(100),
                "activationStatus" to (record?.resolvedStatus ?: ActivationStatus.UNKNOWN).name,
                "searchResult" to if (record != null) SearchResultStatus.FOUND.name else SearchResultStatus.NOT_FOUND.name,
                "informationSource" to sourceLabel.take(120),
                "searchedByEmail" to staffEmail?.takeIf { it.isNotBlank() }?.take(150),
                "searchedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            try {
                historyDocRef.set(historyPayload).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, historyDocRef.path)
            }

            Result.success(
                ImeiLookupResult(
                    imei = imei,
                    record = record,
                    searchDateDisplay = DateAndWarrantyUtils.nowDisplayDateTime(),
                    luhnValid = ImeiValidator.isValidLuhn(imei),
                    informationSource = sourceLabel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, phonePath)
            Result.failure(e)
        }
    }

    suspend fun savePhoneRecord(
        userId: String,
        staffEmail: String?,
        form: PhoneFormInput
    ): Result<Unit> {
        val imei = ImeiValidator.sanitizeDigits(form.imei)
        val brand = form.brand.trim()
        val model = form.model.trim()
        val source = form.informationSource.trim().ifBlank { DEFAULT_INFO_SOURCE }

        if (!ImeiValidator.isExactFifteenDigits(imei)) {
            return Result.failure(IllegalArgumentException("IMEI must be exactly 15 numeric digits."))
        }
        if (brand.isBlank() || brand.length > 60) {
            return Result.failure(IllegalArgumentException("Brand is required (1–60 characters)."))
        }
        if (model.isBlank() || model.length > 100) {
            return Result.failure(IllegalArgumentException("Phone model is required (1–100 characters)."))
        }
        if (!DateAndWarrantyUtils.isValidIsoDateOrBlank(form.activationDate)) {
            return Result.failure(IllegalArgumentException("Activation date must use YYYY-MM-DD format."))
        }
        if (!DateAndWarrantyUtils.isValidIsoDateOrBlank(form.warrantyStartDate)) {
            return Result.failure(IllegalArgumentException("Warranty start date must use YYYY-MM-DD format."))
        }
        if (!DateAndWarrantyUtils.isValidIsoDateOrBlank(form.warrantyExpiryDate)) {
            return Result.failure(IllegalArgumentException("Warranty expiry date must use YYYY-MM-DD format."))
        }

        val parsedMonths = form.warrantyMonths.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()
        if (form.warrantyMonths.isNotBlank() && (parsedMonths == null || parsedMonths < 0L || parsedMonths > 120L)) {
            return Result.failure(IllegalArgumentException("Warranty months must be between 0 and 120."))
        }

        val docPath = "users/$userId/phones/$imei"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }

            val docRef = db.collection("users").document(userId)
                .collection("phones").document(imei)
            val existingSnap = docRef.get().await()

            val activationDateVal = form.activationDate.trim().takeIf { it.isNotEmpty() }?.take(32)
            val warrantyStartVal = form.warrantyStartDate.trim().takeIf { it.isNotEmpty() }?.take(32)
            val warrantyExpiryVal = form.warrantyExpiryDate.trim().takeIf { it.isNotEmpty() }?.take(32)
            val customerVal = form.customerName.trim().takeIf { it.isNotEmpty() }?.take(100)
            val notesVal = form.notes.trim().takeIf { it.isNotEmpty() }?.take(500)
            val emailVal = staffEmail?.trim()?.takeIf { it.isNotEmpty() }?.take(150)

            if (existingSnap.exists()) {
                // Partial update preserving immutable ownerId, imei, and createdAt
                val updatePayload: Map<String, Any> = mapOf(
                    "brand" to brand,
                    "model" to model,
                    "activationStatus" to form.activationStatus.name,
                    "activationDate" to (activationDateVal ?: FieldValue.delete()),
                    "warrantyStartDate" to (warrantyStartVal ?: FieldValue.delete()),
                    "warrantyExpiryDate" to (warrantyExpiryVal ?: FieldValue.delete()),
                    "warrantyMonths" to (parsedMonths ?: FieldValue.delete()),
                    "informationSource" to source.take(120),
                    "customerName" to (customerVal ?: FieldValue.delete()),
                    "notes" to (notesVal ?: FieldValue.delete()),
                    "updatedByEmail" to (emailVal ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            } else {
                val createPayload = mapOf(
                    "ownerId" to userId,
                    "imei" to imei,
                    "brand" to brand,
                    "model" to model,
                    "activationStatus" to form.activationStatus.name,
                    "activationDate" to activationDateVal,
                    "warrantyStartDate" to warrantyStartVal,
                    "warrantyExpiryDate" to warrantyExpiryVal,
                    "warrantyMonths" to parsedMonths,
                    "informationSource" to source.take(120),
                    "customerName" to customerVal,
                    "notes" to notesVal,
                    "updatedByEmail" to emailVal,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhoneRecord(userId: String, imei: String): Result<Unit> {
        val docPath = "users/$userId/phones/$imei"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(ImeiValidator.isExactFifteenDigits(imei)) { "Invalid IMEI for delete." }
            db.collection("users").document(userId)
                .collection("phones").document(imei)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSearchHistoryEntry(userId: String, historyId: String): Result<Unit> {
        val docPath = "users/$userId/search_history/$historyId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(historyId.isNotBlank()) { "History ID must not be blank." }
            db.collection("users").document(userId)
                .collection("search_history").document(historyId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
