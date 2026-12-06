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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SearchHistoryRecord
import com.example.model.SearchResultStatus
import com.example.model.UiState
import com.example.ui.components.StatusPill
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepGoldSurface
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldActivated
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.HairlineBorder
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

private enum class HistoryFilter(val label: String) {
    ALL("All"),
    FOUND("Found"),
    NOT_FOUND("Not Found")
}

@Composable
fun SearchHistoryScreen(
    historyState: UiState<List<SearchHistoryRecord>>,
    onBackToHome: () -> Unit,
    onInspectImei: (String) -> Unit,
    onCopyImei: (String) -> Unit,
    onDeleteEntry: (String) -> Unit
) {
    BackHandler(onBack = onBackToHome)

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp),
                        color = RadiantGold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.history_staff_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftPlatinum
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Filter by IMEI, brand, or model...", color = MutedSilver) },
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
                    .testTag("history_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilter.entries.forEach { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(item.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack,
                            containerColor = SoftGraphite,
                            labelColor = PureAlabaster
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (historyState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ChampagneGold)
                    }
                }
                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrimsonContainer,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = historyState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val trimmed = query.trim().lowercase()
                    val filtered = historyState.data.filter { rec ->
                        val matchesFilter = when (filter) {
                            HistoryFilter.ALL -> true
                            HistoryFilter.FOUND -> rec.resolvedResult == SearchResultStatus.FOUND
                            HistoryFilter.NOT_FOUND -> rec.resolvedResult == SearchResultStatus.NOT_FOUND
                        }
                        val matchesQuery = trimmed.isEmpty() ||
                            rec.imei.contains(trimmed) ||
                            rec.brand.lowercase().contains(trimmed) ||
                            rec.model.lowercase().contains(trimmed)
                        matchesFilter && matchesQuery
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = null,
                                    tint = ChampagneGold.copy(alpha = 0.65f),
                                    modifier = Modifier.size(42.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No matching search history",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureAlabaster
                                )
                                Text(
                                    text = "Every IMEI search performed by staff is logged here automatically.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftPlatinum
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id.ifBlank { "${it.imei}_${it.searchedAt?.nanoseconds}" } }) { rec ->
                                HistoryLogCard(
                                    record = rec,
                                    onInspect = { onInspectImei(rec.imei) },
                                    onCopy = { onCopyImei(rec.imei) },
                                    onDelete = { if (rec.id.isNotBlank()) onDeleteEntry(rec.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryLogCard(
    record: SearchHistoryRecord,
    onInspect: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val isFound = record.resolvedResult == SearchResultStatus.FOUND
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.dp, if (isFound) GoldBorderSubtle else HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ImeiValidator.formatImeiDisplay(record.imei),
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureAlabaster,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(status = record.resolvedStatus)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.brand} · ${record.model}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftPlatinum,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isFound) EmeraldContainer else SlateContainer
                ) {
                    Text(
                        text = record.resolvedResult.displayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFound) EmeraldActivated else SlateUnknown,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Searched: ${DateAndWarrantyUtils.formatTimestamp(record.searchedAt)}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSilver
            )
            Text(
                text = "Source: ${record.informationSource}",
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneGold.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onInspect,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Re-Check IMEI", color = RadiantGold)
                }
                Row {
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
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete history entry",
                            tint = MutedSilver,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
