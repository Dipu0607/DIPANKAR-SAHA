package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.components.ImeiActivationResultCard
import com.example.ui.theme.AmberPending
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepGoldSurface
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldActivated
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureAlabaster
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftGraphite
import com.example.ui.theme.SoftPlatinum
import com.example.util.ImeiValidator
import com.example.viewmodel.ScannerUiState
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@Composable
fun ImeiScannerScreen(
    state: ScannerUiState,
    onBackToHome: () -> Unit,
    onManualImeiChange: (String) -> Unit,
    onBarcodeDetected: (String) -> Unit,
    onToggleMultiDevice: () -> Unit,
    onResumeScan: () -> Unit,
    onCopyImei: (String) -> Unit,
    onSearchImei: () -> Unit,
    onClear: () -> Unit,
    onSelectQueuedImei: (String) -> Unit,
    onRemoveQueuedImei: (String) -> Unit,
    onClearQueue: () -> Unit,
    onRegisterOrUpdate: (String) -> Unit
) {
    BackHandler(onBack = onBackToHome)

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDeniedOnce = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Title + Multi-Device Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.scanner_title),
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp),
                            color = RadiantGold
                        )
                        Text(
                            text = "Point camera at smartphone box IMEI barcode",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlatinum
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCarbon,
                        border = BorderStroke(
                            1.dp,
                            if (state.multiDeviceMode) ChampagneGold else HairlineBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Layers,
                                contentDescription = null,
                                tint = if (state.multiDeviceMode) ChampagneGold else SoftPlatinum,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Batch",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureAlabaster
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = state.multiDeviceMode,
                                onCheckedChange = { onToggleMultiDevice() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBlack,
                                    checkedTrackColor = ChampagneGold,
                                    uncheckedThumbColor = SoftPlatinum,
                                    uncheckedTrackColor = SoftGraphite
                                ),
                                modifier = Modifier.testTag("multi_device_switch")
                            )
                        }
                    }
                }
            }

            // Live CameraX + ML Kit Barcode Viewfinder
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.2.dp, GoldBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(236.dp)
                ) {
                    if (hasCameraPermission && cameraError == null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            CameraImeiPreview(
                                isPaused = state.scannerPaused,
                                torchEnabled = torchEnabled,
                                onBarcodeDetected = onBarcodeDetected,
                                onCameraError = { msg -> cameraError = msg }
                            )

                            ScannerReticleOverlay(isPaused = state.scannerPaused)

                            // Top overlay controls (Torch & Mode badge)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = ObsidianBlack.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = when {
                                            state.scannerPaused -> "IMEI CAPTURED"
                                            state.multiDeviceMode -> "MULTI-DEVICE SCAN"
                                            else -> "LIVE BARCODE SCAN"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RadiantGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianBlack.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    IconButton(
                                        onClick = { torchEnabled = !torchEnabled },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("scanner_torch_button")
                                    ) {
                                        Icon(
                                            imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                            contentDescription = "Toggle flashlight",
                                            tint = if (torchEnabled) ChampagneGold else PureAlabaster
                                        )
                                    }
                                }
                            }

                            if (state.scannerPaused) {
                                Button(
                                    onClick = onResumeScan,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampagneGold,
                                        contentColor = ObsidianBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(12.dp)
                                        .height(44.dp)
                                        .testTag("scanner_resume_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Scan Another Device", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(DeepGoldSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = cameraError ?: stringResource(R.string.scanner_camera_permission_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureAlabaster,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (permissionDeniedOnce) {
                                    "Camera permission denied. Enable it in system settings or type the 15-digit IMEI below."
                                } else {
                                    stringResource(R.string.scanner_camera_permission_desc)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftPlatinum,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            if (cameraError == null) {
                                Button(
                                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampagneGold,
                                        contentColor = ObsidianBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("enable_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCodeScanner,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.scanner_enable_camera),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Scanned / Manual IMEI Card + COPY IMEI, SEARCH, CLEAR Actions
            item {
                val is15Digits = ImeiValidator.isExactFifteenDigits(state.imeiInput)
                val isLuhnOk = ImeiValidator.isValidLuhn(state.imeiInput)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Scanned or Manual IMEI",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureAlabaster
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = state.imeiInput,
                            onValueChange = onManualImeiChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.scanner_manual_hint),
                                    color = MutedSilver
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                letterSpacing = 1.2.sp
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { onSearchImei() }
                            ),
                            trailingIcon = {
                                if (state.imeiInput.isNotEmpty()) {
                                    IconButton(onClick = onClear) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = "Clear IMEI",
                                            tint = SoftPlatinum
                                        )
                                    }
                                }
                            },
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when {
                                            state.imeiInput.isEmpty() -> "Requires exactly 15 numeric digits"
                                            !is15Digits -> "Enter ${15 - state.imeiInput.length} more digit(s)"
                                            isLuhnOk -> "Valid 15-digit IMEI (Luhn verified)"
                                            else -> "15 digits entered (checksum warning)"
                                        },
                                        color = when {
                                            state.imeiInput.isEmpty() -> MutedSilver
                                            !is15Digits -> AmberPending
                                            isLuhnOk -> EmeraldActivated
                                            else -> AmberPending
                                        }
                                    )
                                    Text(
                                        text = "${state.imeiInput.length}/15",
                                        fontFamily = MonoFontFamily,
                                        color = if (is15Digits) EmeraldActivated else SoftPlatinum
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ChampagneGold,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = PureAlabaster,
                                unfocusedTextColor = PureAlabaster,
                                cursorColor = ChampagneGold,
                                focusedContainerColor = ObsidianBlack,
                                unfocusedContainerColor = ObsidianBlack
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("imei_manual_input")
                        )

                        // Complete IMEI display strip when present
                        AnimatedVisibility(visible = state.imeiInput.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepGoldSurface,
                                border = BorderStroke(1.dp, GoldBorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "COMPLETE IMEI",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold,
                                        letterSpacing = 1.4.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = state.imeiInput,
                                        fontFamily = MonoFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureAlabaster,
                                        letterSpacing = 1.5.sp,
                                        modifier = Modifier.testTag("complete_imei_display")
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CrimsonContainer,
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp)
                            ) {
                                Text(
                                    text = state.errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrimsonAlert,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Required 3 Action Buttons: COPY IMEI, SEARCH, CLEAR
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (state.imeiInput.isNotEmpty()) onCopyImei(state.imeiInput) },
                                enabled = state.imeiInput.isNotEmpty(),
                                border = BorderStroke(
                                    1.dp,
                                    if (state.imeiInput.isNotEmpty()) ChampagneGold else HairlineBorder
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("copy_imei_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = null,
                                    tint = if (state.imeiInput.isNotEmpty()) RadiantGold else MutedSilver,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.scanner_copy_imei),
                                    color = if (state.imeiInput.isNotEmpty()) RadiantGold else MutedSilver,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            Button(
                                onClick = onSearchImei,
                                enabled = is15Digits && !state.isSearching,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBlack,
                                    disabledContainerColor = SoftGraphite,
                                    disabledContentColor = MutedSilver
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("search_imei_button")
                            ) {
                                if (state.isSearching) {
                                    CircularProgressIndicator(
                                        color = ObsidianBlack,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.scanner_search),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onClear,
                                enabled = state.imeiInput.isNotEmpty() || state.lookupResult != null,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("clear_imei_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.scanner_clear),
                                    color = SoftPlatinum,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Multi-Device Batch Queue
            if (state.scannedQueue.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ElevatedCarbon,
                        border = BorderStroke(1.dp, GoldBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stringResource(R.string.scanner_multi_device)} (${state.scannedQueue.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RadiantGold
                                )
                                Row {
                                    TextButton(onClick = { onCopyImei(state.scannedQueue.joinToString("\n")) }) {
                                        Text("Copy All", color = ChampagneGold)
                                    }
                                    TextButton(onClick = onClearQueue) {
                                        Text("Clear", color = MutedSilver)
                                    }
                                }
                            }
                            state.scannedQueue.forEach { queuedImei ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianBlack,
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { onSelectQueuedImei(queuedImei) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = ImeiValidator.formatImeiDisplay(queuedImei),
                                            fontFamily = MonoFontFamily,
                                            color = PureAlabaster,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { onCopyImei(queuedImei) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy queued IMEI",
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveQueuedImei(queuedImei) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove queued IMEI",
                                                tint = MutedSilver,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // IMEI Activation Checker Report
            if (state.lookupResult != null) {
                item {
                    ImeiActivationResultCard(
                        result = state.lookupResult,
                        onCopyImei = onCopyImei,
                        onRegisterOrUpdate = onRegisterOrUpdate
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraImeiPreview(
    isPaused: Boolean,
    torchEnabled: Boolean,
    onBarcodeDetected: (String) -> Unit,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_CODE_93,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_DATA_MATRIX
            )
            .build()
        BarcodeScanning.getClient(options)
    }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    val pausedRef = remember { mutableStateOf(isPaused) }
    pausedRef.value = isPaused

    DisposableEffect(torchEnabled, boundCamera) {
        boundCamera?.cameraControl?.enableTorch(torchEnabled)
        onDispose { }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                        if (pausedRef.value) {
                            imageProxy.close()
                            return@setAnalyzer
                        }
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            barcodeScanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    barcodes.firstNotNullOfOrNull { it.rawValue }?.let { raw ->
                                        if (ImeiValidator.extractImeiFromBarcode(raw) != null) {
                                            mainExecutor.execute { onBarcodeDetected(raw) }
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    cameraProvider.unbindAll()
                    val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    } else {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    }
                    boundCamera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        imageAnalysis
                    )
                    boundCamera?.cameraControl?.enableTorch(torchEnabled)
                } catch (e: Exception) {
                    Log.w("ImeiScanner", "Camera initialization unavailable", e)
                    onCameraError("Camera preview unavailable on this device. Use manual 15-digit IMEI entry below.")
                }
            },
            mainExecutor
        )

        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
            barcodeScanner.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScannerReticleOverlay(isPaused: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLaser")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val rectWidth = size.width * 0.78f
        val rectHeight = size.height * 0.48f
        val left = (size.width - rectWidth) / 2f
        val top = (size.height - rectHeight) / 2f
        val right = left + rectWidth
        val bottom = top + rectHeight
        val cornerLen = 28.dp.toPx()
        val stroke = 3.dp.toPx()
        val bracketColor = if (isPaused) EmeraldActivated else ChampagneGold

        // Top-Left corner
        drawLine(bracketColor, Offset(left, top), Offset(left + cornerLen, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, top), Offset(left, top + cornerLen), stroke, StrokeCap.Round)
        // Top-Right corner
        drawLine(bracketColor, Offset(right - cornerLen, top), Offset(right, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, top), Offset(right, top + cornerLen), stroke, StrokeCap.Round)
        // Bottom-Left corner
        drawLine(bracketColor, Offset(left, bottom), Offset(left + cornerLen, bottom), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, bottom - cornerLen), Offset(left, bottom), stroke, StrokeCap.Round)
        // Bottom-Right corner
        drawLine(bracketColor, Offset(right - cornerLen, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(right, bottom - cornerLen), Offset(right, bottom), stroke, StrokeCap.Round)

        // Animated gold scanning laser line
        if (!isPaused) {
            val y = size.height * laserProgress
            drawLine(
                color = RadiantGold.copy(alpha = 0.85f),
                start = Offset(left + 12.dp.toPx(), y),
                end = Offset(right - 12.dp.toPx(), y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
