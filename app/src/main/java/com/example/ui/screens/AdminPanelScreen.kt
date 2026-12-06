package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActivationStatus
import com.example.model.PhoneRecord
import com.example.model.UiState
import com.example.ui.components.StatusPill
import com.example.ui.components.WarrantyBadge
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
import com.example.viewmodel.AdminUiState

@Composable
fun AdminPanelScreen(
    adminState: AdminUiState,
    phonesState: UiState<List<PhoneRecord>>,
    staffEmail: String?,
    onBackToHome: () -> Unit,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (ActivationStatus?) -> Unit,
    onAddPhoneClick: () -> Unit,
    onEditPhoneClick: (PhoneRecord) -> Unit,
    onDeletePhoneClick: (PhoneRecord) -> Unit,
    onCopyImei: (String) -> Unit,
    onExportCsvClick: () -> Unit,
    onViewHistoryClick: () -> Unit
) {
    BackHandler(onBack = onBackToHome)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin Header + Role Badge
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.dp, GoldBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.admin_panel_title),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 18.sp),
                                        color = RadiantGold
                                    )
                                    Text(
                                        text = staffEmail ?: "Authenticated Staff Session",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftPlatinum,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = DeepGoldSurface,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = if (adminState.isVerifiedOwnerAdmin) "OWNER ADMIN" else "STAFF ADMIN",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAddPhoneClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_add_phone_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.admin_add_phone),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = onExportCsvClick,
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_export_csv_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = null,
                                    tint = RadiantGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.admin_export_csv),
                                    color = RadiantGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftGraphite,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                IconButton(
                                    onClick = onViewHistoryClick,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("admin_view_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = "View search history",
                                        tint = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Transparent Data Source & API Notice
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepGoldSurface.copy(alpha = 0.7f),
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
                        Text(
                            text = "Manufacturer API Status: Not Connected. All activation dates & warranties are entered and maintained by authorized Mobi World staff with clear source labeling.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlatinum
                        )
                    }
                }
            }

            // Search & Status Filter Controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = adminState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search IMEI, brand, model, or customer...", color = MutedSilver) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChampagneGold,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = PureAlabaster,
                            unfocusedTextColor = PureAlabaster,
                            cursorColor = ChampagneGold,
                            focusedContainerColor = ElevatedCarbon,
                            unfocusedContainerColor = ElevatedCarbon
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = adminState.statusFilter == null,
                            onClick = { onStatusFilterChange(null) },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack,
                                containerColor = SoftGraphite,
                                labelColor = PureAlabaster
                            )
                        )
                        ActivationStatus.entries.forEach { status ->
                            FilterChip(
                                selected = adminState.statusFilter == status,
                                onClick = { onStatusFilterChange(status) },
                                label = { Text(status.displayLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = ObsidianBlack,
                                    containerColor = SoftGraphite,
                                    labelColor = PureAlabaster
                                )
                            )
                        }
                    }
                }
            }

            // Device Records List
            when (phonesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ChampagneGold)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CrimsonContainer,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = phonesState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val q = adminState.searchQuery.trim().lowercase()
                    val filtered = phonesState.data.filter { rec ->
                        val matchesStatus = adminState.statusFilter == null ||
                            rec.resolvedStatus == adminState.statusFilter
                        val matchesQuery = q.isEmpty() ||
                            rec.imei.contains(q) ||
                            rec.brand.lowercase().contains(q) ||
                            rec.model.lowercase().contains(q) ||
                            rec.customerName.orEmpty().lowercase().contains(q)
                        matchesStatus && matchesQuery
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ElevatedCarbon,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = ChampagneGold.copy(alpha = 0.7f),
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (phonesState.data.isEmpty()) {
                                            "No phones registered yet"
                                        } else {
                                            "No devices match your filter"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureAlabaster
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap Add Device to register an IMEI with activation and warranty details.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftPlatinum
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.imei }) { phone ->
                            AdminPhoneRecordCard(
                                record = phone,
                                onEdit = { onEditPhoneClick(phone) },
                                onDelete = { onDeletePhoneClick(phone) },
                                onCopy = { onCopyImei(phone.imei) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun AdminPhoneRecordCard(
    record: PhoneRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_phone_card_${record.imei}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${record.brand} ${record.model}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureAlabaster,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = ImeiValidator.formatImeiDisplay(record.imei),
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = RadiantGold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(status = record.resolvedStatus)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = HairlineBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MiniField("Activation Date", record.activationDate ?: "Not set")
                MiniField("Warranty Start", record.warrantyStartDate ?: "Not set")
                MiniField("Warranty Expiry", record.warrantyExpiryDate ?: "Not set")
            }

            if (!record.warrantyExpiryDate.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                WarrantyBadge(expiryDateIso = record.warrantyExpiryDate)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Source: ${record.informationSource}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldActivated.copy(alpha = 0.9f)
            )
            if (!record.customerName.isNullOrBlank()) {
                Text(
                    text = "Customer: ${record.customerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPlatinum
                )
            }
            if (!record.notes.isNullOrBlank()) {
                Text(
                    text = "Notes: ${record.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy IMEI",
                        tint = ChampagneGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, GoldBorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", color = RadiantGold, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete phone record",
                        tint = CrimsonAlert,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniField(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = MutedSilver
        )
        Text(
            text = value,
            fontFamily = MonoFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = PureAlabaster
        )
    }
}
