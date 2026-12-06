package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.ActivationStatus
import com.example.model.DEFAULT_INFO_SOURCE
import com.example.model.ImeiLookupResult
import com.example.model.PhoneFormInput
import com.example.model.WarrantyState
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepGoldSurface
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldActivated
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MatteCharcoal
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureAlabaster
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SlateContainer
import com.example.ui.theme.SlateUnknown
import com.example.ui.theme.SoftGraphite
import com.example.ui.theme.SoftPlatinum
import com.example.util.DateAndWarrantyUtils
import com.example.util.ImeiValidator

@Composable
fun MobiWorldTopHeader(
    staffEmail: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MatteCharcoal,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_mobi_world_icon_1796560734310),
                        contentDescription = stringResource(R.string.brand_title),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 19.sp),
                        color = RadiantGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp
                        ),
                        color = SoftPlatinum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.auth_sign_out),
                        tint = ChampagneGold
                    )
                }
            }
            if (!staffEmail.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianBlack.copy(alpha = 0.55f))
                        .padding(horizontal = 16.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(EmeraldActivated)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Authorized Staff: $staffEmail",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlatinum,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(color = GoldBorderSubtle.copy(alpha = 0.6f), thickness = 1.dp)
        }
    }
}

@Composable
fun StatusPill(
    status: ActivationStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        ActivationStatus.ACTIVATED -> Triple(EmeraldContainer, EmeraldActivated, Icons.Filled.CheckCircle)
        ActivationStatus.NOT_ACTIVATED -> Triple(AmberContainer, AmberPending, Icons.Filled.Schedule)
        ActivationStatus.UNKNOWN -> Triple(SlateContainer, SlateUnknown, Icons.AutoMirrored.Filled.HelpOutline)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = status.displayLabel,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun WarrantyBadge(
    expiryDateIso: String?,
    modifier: Modifier = Modifier
) {
    val (state, detail) = remember(expiryDateIso) {
        DateAndWarrantyUtils.evaluateWarranty(expiryDateIso)
    }
    val (bg, fg) = when (state) {
        WarrantyState.ACTIVE -> EmeraldContainer to EmeraldActivated
        WarrantyState.EXPIRING_SOON -> AmberContainer to AmberPending
        WarrantyState.EXPIRED -> CrimsonContainer to CrimsonAlert
        WarrantyState.UNSPECIFIED -> SlateContainer to SlateUnknown
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = "${state.displayLabel} · $detail",
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ImeiActivationResultCard(
    result: ImeiLookupResult,
    onCopyImei: (String) -> Unit,
    onRegisterOrUpdate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rec = result.record
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("imei_activation_result_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.checker_result_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = RadiantGold
                    )
                }
                StatusPill(status = result.activationStatus)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Highlighted IMEI readout with Luhn check indicator
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_imei_number),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSilver
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = ImeiValidator.formatImeiDisplay(result.imei),
                            fontFamily = MonoFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureAlabaster
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (result.luhnValid) "15-Digit Checksum Valid (3GPP Luhn)" else "15 Digits (Non-standard checksum)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (result.luhnValid) EmeraldActivated else AmberPending
                        )
                    }
                    IconButton(
                        onClick = { onCopyImei(result.imei) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("result_copy_imei_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy IMEI",
                            tint = ChampagneGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ResultDetailRow(
                label = stringResource(R.string.label_brand),
                value = rec?.brand ?: "Not Registered"
            )
            ResultDetailRow(
                label = stringResource(R.string.label_phone_model),
                value = rec?.model ?: "Not Registered"
            )
            ResultDetailRow(
                label = stringResource(R.string.label_activation_status),
                value = result.activationStatus.displayLabel
            )
            ResultDetailRow(
                label = stringResource(R.string.label_activation_date),
                value = rec?.activationDate?.takeIf { it.isNotBlank() } ?: "Not recorded"
            )
            ResultDetailRow(
                label = stringResource(R.string.label_warranty_start),
                value = rec?.warrantyStartDate?.takeIf { it.isNotBlank() } ?: "Not recorded"
            )
            ResultDetailRow(
                label = stringResource(R.string.label_warranty_expiry),
                value = rec?.warrantyExpiryDate?.takeIf { it.isNotBlank() } ?: "Not recorded"
            )
            ResultDetailRow(
                label = stringResource(R.string.label_search_date),
                value = result.searchDateDisplay,
                showDivider = false
            )

            if (rec != null && !rec.warrantyExpiryDate.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                WarrantyBadge(expiryDateIso = rec.warrantyExpiryDate)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Transparent Information Source Disclosure (Never fake manufacturer API data!)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DeepGoldSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${stringResource(R.string.label_info_source)}: ${result.informationSource}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RadiantGold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (result.found) {
                                "Verified from Mobi World Firestore database. No external manufacturer API is simulated."
                            } else {
                                "No manufacturer API connected and no Mobi World record exists yet. Staff can register or update activation details manually."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlatinum
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onRegisterOrUpdate(result.imei) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("result_register_update_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (result.found) "Update Activation / Warranty" else "Register IMEI in Mobi World",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ResultDetailRow(
    label: String,
    value: String,
    showDivider: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = PureAlabaster,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (showDivider) {
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.65f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhoneRecordEditorDialog(
    initialForm: PhoneFormInput,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (PhoneFormInput) -> Unit
) {
    var form by remember(initialForm) { mutableStateOf(initialForm) }
    val brandPresets = listOf("Apple", "Samsung", "OnePlus", "Xiaomi", "Vivo", "Oppo", "Google", "Realme")
    val sourcePresets = listOf(
        DEFAULT_INFO_SOURCE,
        "Authorized Distributor Record",
        "Manufacturer Portal Verified"
    )

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ChampagneGold,
        unfocusedBorderColor = HairlineBorder,
        focusedLabelColor = RadiantGold,
        unfocusedLabelColor = SoftPlatinum,
        focusedTextColor = PureAlabaster,
        unfocusedTextColor = PureAlabaster,
        cursorColor = ChampagneGold,
        focusedContainerColor = ObsidianBlack,
        unfocusedContainerColor = ObsidianBlack
    )

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ElevatedCarbon,
            border = BorderStroke(1.dp, GoldBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = if (form.isEditing) stringResource(R.string.admin_edit_device) else "Register New Phone Record",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 18.sp),
                    color = RadiantGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter verified retail activation & warranty details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPlatinum
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = form.imei,
                    onValueChange = { if (!form.isEditing) form = form.copy(imei = ImeiValidator.sanitizeDigits(it)) },
                    label = { Text("15-Digit IMEI *") },
                    enabled = !form.isEditing,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        val valid = ImeiValidator.isExactFifteenDigits(form.imei)
                        Text(
                            text = if (valid) {
                                if (ImeiValidator.isValidLuhn(form.imei)) "15/15 digits · Valid Luhn checksum"
                                else "15/15 digits"
                            } else "${form.imei.length}/15 digits required",
                            color = if (valid) EmeraldActivated else MutedSilver
                        )
                    },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_imei_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.brand,
                    onValueChange = { form = form.copy(brand = it.take(60)) },
                    label = { Text("Brand *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_brand_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    brandPresets.forEach { preset ->
                        FilterChip(
                            selected = form.brand.equals(preset, ignoreCase = true),
                            onClick = { form = form.copy(brand = preset) },
                            label = { Text(preset, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGoldSurface,
                                selectedLabelColor = RadiantGold,
                                containerColor = SoftGraphite,
                                labelColor = SoftPlatinum
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.model,
                    onValueChange = { form = form.copy(model = it.take(100)) },
                    label = { Text("Phone Model * (e.g. iPhone 16 Pro Max)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_model_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Activation Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureAlabaster
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActivationStatus.entries.forEach { status ->
                        val selected = form.activationStatus == status
                        FilterChip(
                            selected = selected,
                            onClick = { form = form.copy(activationStatus = status) },
                            label = {
                                Text(
                                    text = status.displayLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = SoftGraphite,
                                labelColor = PureAlabaster
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Activation & Warranty Dates (YYYY-MM-DD)",
                        style = MaterialTheme.typography.labelMedium,
                        color = RadiantGold
                    )
                    TextButton(
                        onClick = {
                            val today = DateAndWarrantyUtils.todayIso()
                            val months = form.warrantyMonths.toIntOrNull()?.coerceIn(1, 60) ?: 12
                            val expiry = DateAndWarrantyUtils.addMonthsToIsoDate(today, months).orEmpty()
                            form = form.copy(
                                activationDate = today,
                                warrantyStartDate = today,
                                warrantyExpiryDate = expiry,
                                warrantyMonths = months.toString()
                            )
                        }
                    ) {
                        Text("Use Today + 12M", color = ChampagneGold)
                    }
                }

                OutlinedTextField(
                    value = form.activationDate,
                    onValueChange = { form = form.copy(activationDate = it.take(10)) },
                    label = { Text("Activation Date (YYYY-MM-DD)") },
                    placeholder = { Text("e.g. 2026-12-06", color = MutedSilver) },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_activation_date_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = form.warrantyStartDate,
                        onValueChange = { form = form.copy(warrantyStartDate = it.take(10)) },
                        label = { Text("Warranty Start") },
                        placeholder = { Text("YYYY-MM-DD", color = MutedSilver) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = form.warrantyExpiryDate,
                        onValueChange = { form = form.copy(warrantyExpiryDate = it.take(10)) },
                        label = { Text("Warranty Expiry") },
                        placeholder = { Text("YYYY-MM-DD", color = MutedSilver) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quick Expiry:", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    listOf(6, 12, 24).forEach { m ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SoftGraphite,
                            border = BorderStroke(1.dp, GoldBorderSubtle),
                            modifier = Modifier.clickable {
                                val base = form.warrantyStartDate.ifBlank {
                                    form.activationDate.ifBlank { DateAndWarrantyUtils.todayIso() }
                                }
                                val expiry = DateAndWarrantyUtils.addMonthsToIsoDate(base, m)
                                if (expiry != null) {
                                    form = form.copy(
                                        warrantyStartDate = base,
                                        warrantyExpiryDate = expiry,
                                        warrantyMonths = m.toString()
                                    )
                                }
                            }
                        ) {
                            Text(
                                text = "+${m}M",
                                style = MaterialTheme.typography.labelMedium,
                                color = RadiantGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Information Source Label",
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftPlatinum
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sourcePresets.forEach { src ->
                        FilterChip(
                            selected = form.informationSource == src,
                            onClick = { form = form.copy(informationSource = src) },
                            label = { Text(src, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepGoldSurface,
                                selectedLabelColor = RadiantGold,
                                containerColor = SoftGraphite,
                                labelColor = SoftPlatinum
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.customerName,
                    onValueChange = { form = form.copy(customerName = it.take(100)) },
                    label = { Text("Customer Name / Reference (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = form.notes,
                    onValueChange = { form = form.copy(notes = it.take(500)) },
                    label = { Text("Invoice / Staff Notes (Optional)") },
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CrimsonContainer,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        border = BorderStroke(1.dp, HairlineBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Cancel", color = PureAlabaster)
                    }
                    Button(
                        onClick = { onSave(form) },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBlack
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("editor_save_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = ObsidianBlack,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = if (form.isEditing) "Update" else "Save Record",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmDialog(
    imei: String,
    modelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedCarbon,
        titleContentColor = PureAlabaster,
        textContentColor = SoftPlatinum,
        title = { Text(stringResource(R.string.admin_delete_confirm_title)) },
        text = {
            Text("Permanently delete $modelLabel (IMEI $imei) from Mobi World Firestore?")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonAlert,
                    contentColor = Color.White
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SoftPlatinum)
            }
        }
    )
}
