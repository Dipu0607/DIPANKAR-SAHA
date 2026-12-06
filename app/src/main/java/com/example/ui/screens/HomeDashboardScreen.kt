package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DashboardMetrics
import com.example.model.PhoneRecord
import com.example.model.SearchHistoryRecord
import com.example.model.UiState
import com.example.ui.components.StatusPill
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
import com.example.util.DateAndWarrantyUtils
import com.example.util.ImeiValidator

@Composable
fun HomeDashboardScreen(
    metrics: DashboardMetrics,
    phonesState: UiState<List<PhoneRecord>>,
    historyState: UiState<List<SearchHistoryRecord>>,
    onNavigateToScan: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onAddDeviceClick: () -> Unit,
    onInspectImei: (String) -> Unit,
    onCopyImei: (String) -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Luxury Hero Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.2.dp, GoldBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mobi_world_hero_1796560734113),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            ObsidianBlack.copy(alpha = 0.94f),
                                            ObsidianBlack.copy(alpha = 0.72f),
                                            ObsidianBlack.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "RETAIL COMMAND CENTER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    letterSpacing = 1.6.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "IMEI Activation & Warranty",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureAlabaster
                                )
                                Text(
                                    text = "Live Firestore inventory synced across staff devices.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftPlatinum
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onNavigateToScan,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampagneGold,
                                        contentColor = ObsidianBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("dashboard_scan_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCodeScanner,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.dashboard_quick_scan),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = onAddDeviceClick,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.75f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("dashboard_add_device_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        tint = RadiantGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Register",
                                        color = RadiantGold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error banner if Firestore stream fails
            if (phonesState is UiState.Error) {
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

            // 2x2 KPI Metric Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricKpiCard(
                            title = stringResource(R.string.dashboard_total_phones),
                            value = metrics.totalRegistered.toString(),
                            subtitle = "In Mobi World registry",
                            icon = Icons.Filled.PhoneAndroid,
                            accentColor = ChampagneGold,
                            isLoading = phonesState is UiState.Loading,
                            modifier = Modifier.weight(1f)
                        )
                        MetricKpiCard(
                            title = stringResource(R.string.dashboard_activated_phones),
                            value = metrics.activatedCount.toString(),
                            subtitle = "Verified active",
                            icon = Icons.Filled.CheckCircle,
                            accentColor = EmeraldActivated,
                            isLoading = phonesState is UiState.Loading,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricKpiCard(
                            title = stringResource(R.string.dashboard_not_activated_phones),
                            value = metrics.notActivatedCount.toString(),
                            subtitle = "${metrics.unknownCount} unknown status",
                            icon = Icons.Filled.Schedule,
                            accentColor = AmberPending,
                            isLoading = phonesState is UiState.Loading,
                            modifier = Modifier.weight(1f)
                        )
                        MetricKpiCard(
                            title = stringResource(R.string.dashboard_warranty_tracking),
                            value = metrics.activeWarrantyCount.toString(),
                            subtitle = "${metrics.expiringSoonCount} expiring <= 30d",
                            icon = Icons.Filled.VerifiedUser,
                            accentColor = RadiantGold,
                            isLoading = phonesState is UiState.Loading,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Warranty Tracking Progress Card
            item {
                val trackedTotal = (metrics.activeWarrantyCount + metrics.expiredWarrantyCount).coerceAtLeast(1)
                val activeRatio = metrics.activeWarrantyCount.toFloat() / trackedTotal.toFloat()

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.dashboard_warranty_overview),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureAlabaster
                            )
                            Text(
                                text = "${metrics.activeWarrantyCount} Active",
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { if (metrics.activeWarrantyCount + metrics.expiredWarrantyCount == 0) 0f else activeRatio },
                            color = ChampagneGold,
                            trackColor = SoftGraphite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WarrantyStatMini("Active", metrics.activeWarrantyCount, EmeraldActivated)
                            WarrantyStatMini("Expiring <=30d", metrics.expiringSoonCount, AmberPending)
                            WarrantyStatMini("Expired", metrics.expiredWarrantyCount, CrimsonAlert)
                        }
                    }
                }
            }

            // Recent IMEI Searches Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.dashboard_recent_searches),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureAlabaster
                        )
                    }
                    TextButton(onClick = onNavigateToHistory) {
                        Text("View All", color = ChampagneGold)
                    }
                }
            }

            when (historyState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ChampagneGold, strokeWidth = 2.dp)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = historyState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert
                        )
                    }
                }
                is UiState.Success -> {
                    val recent = historyState.data.take(5)
                    if (recent.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ElevatedCarbon,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.QrCodeScanner,
                                        contentDescription = null,
                                        tint = ChampagneGold.copy(alpha = 0.7f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No IMEI searches recorded yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureAlabaster
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Scan a phone box barcode or enter a 15-digit IMEI to start tracking activation status.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftPlatinum
                                    )
                                }
                            }
                        }
                    } else {
                        items(recent, key = { it.id.ifBlank { "${it.imei}_${it.searchedAt?.seconds}" } }) { entry ->
                            RecentSearchRowCard(
                                entry = entry,
                                onInspect = { onInspectImei(entry.imei) },
                                onCopy = { onCopyImei(entry.imei) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        color = accentColor,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = PureAlabaster
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = RadiantGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WarrantyStatMini(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = SoftPlatinum
        )
    }
}

@Composable
private fun RecentSearchRowCard(
    entry: SearchHistoryRecord,
    onInspect: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInspect)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ImeiValidator.formatImeiDisplay(entry.imei),
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureAlabaster,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${entry.brand} · ${entry.model}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftPlatinum,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = DateAndWarrantyUtils.formatTimestamp(entry.searchedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSilver
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(status = entry.resolvedStatus)
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy IMEI",
                        tint = ChampagneGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
