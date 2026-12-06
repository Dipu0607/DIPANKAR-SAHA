package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MobiWorldRepository
import com.example.model.ActivationStatus
import com.example.model.AppTab
import com.example.model.DEFAULT_INFO_SOURCE
import com.example.model.DashboardMetrics
import com.example.model.ImeiLookupResult
import com.example.model.PhoneFormInput
import com.example.model.PhoneRecord
import com.example.model.SearchHistoryRecord
import com.example.model.UiState
import com.example.model.WarrantyState
import com.example.util.CsvExporter
import com.example.util.DateAndWarrantyUtils
import com.example.util.ImeiValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val imeiInput: String = "",
    val multiDeviceMode: Boolean = false,
    val scannedQueue: List<String> = emptyList(),
    val isSearching: Boolean = false,
    val lookupResult: ImeiLookupResult? = null,
    val errorMessage: String? = null,
    val scannerPaused: Boolean = false
)

data class AdminUiState(
    val searchQuery: String = "",
    val statusFilter: ActivationStatus? = null,
    val editorForm: PhoneFormInput? = null,
    val isSaving: Boolean = false,
    val formError: String? = null,
    val pendingDeleteRecord: PhoneRecord? = null,
    val isVerifiedOwnerAdmin: Boolean = false
)

class MobiWorldViewModel(
    private val repository: MobiWorldRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
    val currentUserName: String?
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _scannerState = MutableStateFlow(ScannerUiState())
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _adminState = MutableStateFlow(AdminUiState())
    val adminState: StateFlow<AdminUiState> = _adminState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    val phonesState: StateFlow<UiState<List<PhoneRecord>>> = repository.observePhones(currentUserId)
        .map<List<PhoneRecord>, UiState<List<PhoneRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing phones", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync phone inventory."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val historyState: StateFlow<UiState<List<SearchHistoryRecord>>> =
        repository.observeSearchHistory(currentUserId)
            .map<List<SearchHistoryRecord>, UiState<List<SearchHistoryRecord>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing search history", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load search history."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val dashboardMetrics: StateFlow<DashboardMetrics> = phonesState
        .map { state ->
            val list = (state as? UiState.Success)?.data ?: emptyList()
            var activated = 0
            var notActivated = 0
            var unknown = 0
            var activeWarranty = 0
            var expiringSoon = 0
            var expiredWarranty = 0

            list.forEach { phone ->
                when (phone.resolvedStatus) {
                    ActivationStatus.ACTIVATED -> activated++
                    ActivationStatus.NOT_ACTIVATED -> notActivated++
                    ActivationStatus.UNKNOWN -> unknown++
                }
                when (DateAndWarrantyUtils.evaluateWarranty(phone.warrantyExpiryDate).first) {
                    WarrantyState.ACTIVE -> activeWarranty++
                    WarrantyState.EXPIRING_SOON -> {
                        activeWarranty++
                        expiringSoon++
                    }
                    WarrantyState.EXPIRED -> expiredWarranty++
                    WarrantyState.UNSPECIFIED -> Unit
                }
            }
            DashboardMetrics(
                totalRegistered = list.size,
                activatedCount = activated,
                notActivatedCount = notActivated,
                unknownCount = unknown,
                activeWarrantyCount = activeWarranty,
                expiringSoonCount = expiringSoon,
                expiredWarrantyCount = expiredWarranty
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DashboardMetrics()
        )

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureStaffProfile(user)
                val isAdmin = repository.checkIsVerifiedAdmin(user)
                _adminState.update { it.copy(isVerifiedOwnerAdmin = isAdmin) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun onManualImeiChange(raw: String) {
        val digits = ImeiValidator.sanitizeDigits(raw)
        _scannerState.update {
            it.copy(
                imeiInput = digits,
                errorMessage = null
            )
        }
    }

    fun toggleMultiDeviceMode() {
        _scannerState.update { it.copy(multiDeviceMode = !it.multiDeviceMode, scannerPaused = false) }
    }

    fun setScannerPaused(paused: Boolean) {
        _scannerState.update { it.copy(scannerPaused = paused) }
    }

    fun onBarcodeDetected(rawPayload: String) {
        val extracted = ImeiValidator.extractImeiFromBarcode(rawPayload) ?: return
        val current = _scannerState.value
        if (current.multiDeviceMode) {
            if (!current.scannedQueue.contains(extracted)) {
                _scannerState.update {
                    it.copy(
                        imeiInput = extracted,
                        scannedQueue = listOf(extracted) + it.scannedQueue,
                        errorMessage = null
                    )
                }
                emitMessage("Captured IMEI $extracted (${current.scannedQueue.size + 1} in queue)")
            }
        } else {
            if (current.imeiInput != extracted) {
                _scannerState.update {
                    it.copy(
                        imeiInput = extracted,
                        scannerPaused = true,
                        errorMessage = null
                    )
                }
                emitMessage("IMEI detected: $extracted")
            }
        }
    }

    fun selectQueuedImei(imei: String) {
        _scannerState.update { it.copy(imeiInput = imei, errorMessage = null) }
        searchImei(imei)
    }

    fun removeQueuedImei(imei: String) {
        _scannerState.update { state ->
            state.copy(scannedQueue = state.scannedQueue.filterNot { it == imei })
        }
    }

    fun clearScannedQueue() {
        _scannerState.update { it.copy(scannedQueue = emptyList()) }
    }

    fun clearScanner() {
        _scannerState.update {
            it.copy(
                imeiInput = "",
                lookupResult = null,
                errorMessage = null,
                scannerPaused = false
            )
        }
    }

    fun searchImei(imeiOverride: String? = null) {
        val candidate = ImeiValidator.sanitizeDigits(imeiOverride ?: _scannerState.value.imeiInput)
        if (!ImeiValidator.isExactFifteenDigits(candidate)) {
            _scannerState.update {
                it.copy(errorMessage = "Enter a valid 15-digit IMEI number (${candidate.length}/15 digits).")
            }
            return
        }

        _scannerState.update {
            it.copy(
                imeiInput = candidate,
                isSearching = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = repository.lookupImeiAndRecordHistory(
                userId = currentUserId,
                staffEmail = currentUserEmail,
                rawImei = candidate
            )
            result.onSuccess { lookup ->
                _scannerState.update {
                    it.copy(
                        isSearching = false,
                        lookupResult = lookup,
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _scannerState.update {
                    it.copy(
                        isSearching = false,
                        errorMessage = err.localizedMessage ?: "Unable to check IMEI right now."
                    )
                }
            }
        }
    }

    fun inspectImeiFromHistory(imei: String) {
        _selectedTab.value = AppTab.SCAN
        searchImei(imei)
    }

    fun updateAdminSearch(query: String) {
        _adminState.update { it.copy(searchQuery = query) }
    }

    fun updateAdminStatusFilter(status: ActivationStatus?) {
        _adminState.update { it.copy(statusFilter = status) }
    }

    fun openAddDeviceForm(prefillImei: String = "") {
        val cleanImei = ImeiValidator.sanitizeDigits(prefillImei)
        val existingRecord = (phonesState.value as? UiState.Success)?.data
            ?.firstOrNull { it.imei == cleanImei }

        if (existingRecord != null) {
            openEditDeviceForm(existingRecord)
            return
        }

        _adminState.update {
            it.copy(
                editorForm = PhoneFormInput(
                    isEditing = false,
                    imei = cleanImei,
                    activationStatus = ActivationStatus.NOT_ACTIVATED,
                    informationSource = DEFAULT_INFO_SOURCE
                ),
                formError = null
            )
        }
    }

    fun openEditDeviceForm(record: PhoneRecord) {
        _adminState.update {
            it.copy(
                editorForm = PhoneFormInput(
                    isEditing = true,
                    imei = record.imei,
                    brand = record.brand,
                    model = record.model,
                    activationStatus = record.resolvedStatus,
                    activationDate = record.activationDate.orEmpty(),
                    warrantyStartDate = record.warrantyStartDate.orEmpty(),
                    warrantyExpiryDate = record.warrantyExpiryDate.orEmpty(),
                    warrantyMonths = record.warrantyMonths?.toString().orEmpty(),
                    informationSource = record.informationSource.ifBlank { DEFAULT_INFO_SOURCE },
                    customerName = record.customerName.orEmpty(),
                    notes = record.notes.orEmpty()
                ),
                formError = null
            )
        }
    }

    fun closeDeviceForm() {
        _adminState.update { it.copy(editorForm = null, formError = null, isSaving = false) }
    }

    fun saveDeviceForm(form: PhoneFormInput) {
        _adminState.update { it.copy(isSaving = true, formError = null) }
        viewModelScope.launch {
            val result = repository.savePhoneRecord(
                userId = currentUserId,
                staffEmail = currentUserEmail,
                form = form
            )
            result.onSuccess {
                _adminState.update { it.copy(isSaving = false, editorForm = null, formError = null) }
                emitMessage(
                    if (form.isEditing) "Updated IMEI ${form.imei}" else "Registered IMEI ${form.imei}"
                )
                // Refresh live lookup result if currently viewing this IMEI in Scanner
                val activeLookup = _scannerState.value.lookupResult
                if (activeLookup != null && activeLookup.imei == ImeiValidator.sanitizeDigits(form.imei)) {
                    searchImei(activeLookup.imei)
                }
            }.onFailure { err ->
                _adminState.update {
                    it.copy(
                        isSaving = false,
                        formError = err.localizedMessage ?: "Failed to save phone record."
                    )
                }
            }
        }
    }

    fun requestDeletePhone(record: PhoneRecord) {
        _adminState.update { it.copy(pendingDeleteRecord = record) }
    }

    fun cancelDeletePhone() {
        _adminState.update { it.copy(pendingDeleteRecord = null) }
    }

    fun confirmDeletePhone() {
        val target = _adminState.value.pendingDeleteRecord ?: return
        _adminState.update { it.copy(pendingDeleteRecord = null) }
        viewModelScope.launch {
            repository.deletePhoneRecord(currentUserId, target.imei)
                .onSuccess {
                    emitMessage("Deleted IMEI ${target.imei}")
                    if (_scannerState.value.lookupResult?.imei == target.imei) {
                        _scannerState.update { it.copy(lookupResult = null) }
                    }
                }
                .onFailure { err ->
                    emitMessage(err.localizedMessage ?: "Delete failed.")
                }
        }
    }

    fun deleteHistoryEntry(historyId: String) {
        viewModelScope.launch {
            repository.deleteSearchHistoryEntry(currentUserId, historyId)
                .onSuccess { emitMessage("History entry removed") }
                .onFailure { err -> emitMessage(err.localizedMessage ?: "Could not delete entry.") }
        }
    }

    fun buildCsvContent(): String? {
        val records = (phonesState.value as? UiState.Success)?.data ?: return null
        if (records.isEmpty()) return null
        return CsvExporter.buildPhonesCsv(records)
    }

    fun emitMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    private companion object {
        const val TAG = "MobiWorldVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
