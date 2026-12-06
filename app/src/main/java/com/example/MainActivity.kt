package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOutFromMobiWorld
import com.example.data.MobiWorldRepository
import com.example.model.AppTab
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.MobiWorldTopHeader
import com.example.ui.components.PhoneRecordEditorDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.ImeiScannerScreen
import com.example.ui.screens.SearchHistoryScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGoldSurface
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.MobiWorldTheme
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureAlabaster
import com.example.ui.theme.RadiantGold
import com.example.util.DateAndWarrantyUtils
import com.example.viewmodel.MobiWorldViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MobiWorldTheme {
                MobiWorldRoot()
            }
        }
    }
}

@Composable
private fun MobiWorldRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            MobiWorldShell(
                currentUserId = user.uid,
                currentUserEmail = user.email,
                currentUserName = user.displayName,
                onSignOut = {
                    signOutFromMobiWorld(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }
    }
}

@Composable
private fun MobiWorldShell(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserName: String?,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MobiWorldViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MobiWorldViewModel(
                    repository = MobiWorldRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserName = currentUserName
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val phonesState by viewModel.phonesState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val adminState by viewModel.adminState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Zero-permission Storage Access Framework CSV Exporter
    val csvCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = viewModel.buildCsvContent()
            if (csv == null) {
                viewModel.emitMessage("No phone records available to export.")
            } else {
                try {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(csv.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.emitMessage("Exported Mobi World IMEI records to CSV.")
                } catch (e: Exception) {
                    viewModel.emitMessage("CSV export failed: ${e.localizedMessage ?: "I/O error"}")
                }
            }
        }
    }

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Mobi World IMEI", text))
        viewModel.emitMessage(
            if (text.contains("\n")) "Copied all queued IMEIs to clipboard"
            else "IMEI $text copied to clipboard"
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                MobiWorldTopHeader(
                    staffEmail = currentUserEmail,
                    onSignOutClick = onSignOut,
                    modifier = Modifier.statusBarsPadding()
                )
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = DeepGoldSurface,
                        contentColor = RadiantGold,
                        actionColor = ChampagneGold,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MatteCharcoal,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MatteCharcoal,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = RadiantGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "mobi_world_tabs"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeDashboardScreen(
                                metrics = metrics,
                                phonesState = phonesState,
                                historyState = historyState,
                                onNavigateToScan = { viewModel.selectTab(AppTab.SCAN) },
                                onNavigateToHistory = { viewModel.selectTab(AppTab.HISTORY) },
                                onAddDeviceClick = { viewModel.openAddDeviceForm() },
                                onInspectImei = { imei -> viewModel.inspectImeiFromHistory(imei) },
                                onCopyImei = copyToClipboard
                            )
                            AppTab.SCAN -> ImeiScannerScreen(
                                state = scannerState,
                                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                                onManualImeiChange = viewModel::onManualImeiChange,
                                onBarcodeDetected = viewModel::onBarcodeDetected,
                                onToggleMultiDevice = viewModel::toggleMultiDeviceMode,
                                onResumeScan = { viewModel.setScannerPaused(false) },
                                onCopyImei = copyToClipboard,
                                onSearchImei = { viewModel.searchImei() },
                                onClear = viewModel::clearScanner,
                                onSelectQueuedImei = viewModel::selectQueuedImei,
                                onRemoveQueuedImei = viewModel::removeQueuedImei,
                                onClearQueue = viewModel::clearScannedQueue,
                                onRegisterOrUpdate = { imei -> viewModel.openAddDeviceForm(imei) }
                            )
                            AppTab.HISTORY -> SearchHistoryScreen(
                                historyState = historyState,
                                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                                onInspectImei = { imei -> viewModel.inspectImeiFromHistory(imei) },
                                onCopyImei = copyToClipboard,
                                onDeleteEntry = viewModel::deleteHistoryEntry
                            )
                            AppTab.ADMIN -> AdminPanelScreen(
                                adminState = adminState,
                                phonesState = phonesState,
                                staffEmail = currentUserEmail,
                                onBackToHome = { viewModel.selectTab(AppTab.HOME) },
                                onSearchChange = viewModel::updateAdminSearch,
                                onStatusFilterChange = viewModel::updateAdminStatusFilter,
                                onAddPhoneClick = { viewModel.openAddDeviceForm() },
                                onEditPhoneClick = viewModel::openEditDeviceForm,
                                onDeletePhoneClick = viewModel::requestDeletePhone,
                                onCopyImei = copyToClipboard,
                                onExportCsvClick = {
                                    if (viewModel.buildCsvContent() == null) {
                                        viewModel.emitMessage("Register at least one device before exporting CSV.")
                                    } else {
                                        csvCreateLauncher.launch(
                                            "mobi_world_imei_${DateAndWarrantyUtils.todayIso()}.csv"
                                        )
                                    }
                                },
                                onViewHistoryClick = { viewModel.selectTab(AppTab.HISTORY) }
                            )
                        }
                    }
                }
            }
        }

        // Modal Device Editor Dialog (Accessible from Dashboard, Scanner Result, or Admin Panel)
        adminState.editorForm?.let { form ->
            PhoneRecordEditorDialog(
                initialForm = form,
                isSaving = adminState.isSaving,
                errorMessage = adminState.formError,
                onDismiss = viewModel::closeDeviceForm,
                onSave = viewModel::saveDeviceForm
            )
        }

        // Delete Confirmation Dialog
        adminState.pendingDeleteRecord?.let { rec ->
            DeleteConfirmDialog(
                imei = rec.imei,
                modelLabel = "${rec.brand} ${rec.model}",
                onConfirm = viewModel::confirmDeletePhone,
                onDismiss = viewModel::cancelDeletePhone
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.HOME -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
    AppTab.SCAN -> if (selected) Icons.Filled.QrCodeScanner else Icons.Outlined.QrCodeScanner
    AppTab.HISTORY -> if (selected) Icons.Filled.History else Icons.Outlined.History
    AppTab.ADMIN -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}
