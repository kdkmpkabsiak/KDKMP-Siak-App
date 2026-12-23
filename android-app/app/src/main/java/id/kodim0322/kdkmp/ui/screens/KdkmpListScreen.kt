package id.kodim0322.kdkmp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.KdkmpItem
import id.kodim0322.kdkmp.ui.components.CleanCard
import id.kodim0322.kdkmp.ui.components.EmptyState
import id.kodim0322.kdkmp.ui.components.StatusPill
import id.kodim0322.kdkmp.ui.theme.KdkmpColors

@Composable
fun KdkmpListScreen(
    items: List<KdkmpItem>,
    isLoading: Boolean,
    initialKoramilFilter: String = "Semua",
    onKoramilFilterChange: (String) -> Unit = {},
    onSelect: (KdkmpItem) -> Unit,
    onRefresh: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedKoramil by remember(initialKoramilFilter) { mutableStateOf(initialKoramilFilter) }
    var selectedStatus by remember { mutableStateOf("Semua") }

    val koramilOptions = remember(items) {
        val dynamic = items.map { it.koramil.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        if (dynamic.isEmpty()) {
            listOf("Semua", "Koramil 01", "Koramil 02", "Koramil 03", "Koramil 04", "Koramil 05", "Koramil 06")
        } else {
            listOf("Semua") + dynamic
        }
    }

    val statusOptions = listOf("Semua", "Sudah", "Siap", "Belum")

    val filtered = remember(items, query, selectedKoramil, selectedStatus) {
        items.filter { item ->
            val matchKoramil = selectedKoramil == "Semua" ||
                item.koramil.equals(selectedKoramil, ignoreCase = true) ||
                item.koramil.contains(selectedKoramil, ignoreCase = true)
            val opLower = item.statusOperasional.trim().lowercase()
            val matchStatus = when (selectedStatus) {
                "Sudah" -> opLower.contains("sudah")
                "Siap" -> opLower.contains("siap")
                "Belum" -> opLower.isBlank() || opLower.contains("belum")
                else -> true
            }
            val matchQuery = query.isBlank() ||
                item.namaKdkmp.contains(query, ignoreCase = true) ||
                item.kecamatan.contains(query, ignoreCase = true) ||
                item.namaManager.contains(query, ignoreCase = true) ||
                item.koramil.contains(query, ignoreCase = true)
            matchKoramil && matchStatus && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KdkmpColors.SurfaceBg)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Data KDKMP",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KdkmpColors.TextPrimary
                )
                Text(
                    text = "Menampilkan ${filtered.size} dari ${items.size} unit",
                    style = MaterialTheme.typography.bodySmall,
                    color = KdkmpColors.TextSecondary
                )
            }
            FilledTonalIconButton(
                onClick = onRefresh,
                enabled = !isLoading,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = KdkmpColors.CardBg,
                    contentColor = KdkmpColors.Emerald
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = KdkmpColors.Emerald
                    )
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat Ulang")
                }
            }
        }

        if (isLoading && items.isNotEmpty()) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = KdkmpColors.Emerald,
                trackColor = KdkmpColors.EmeraldSoft
            )
        }

        // Search input
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari KDKMP, kecamatan, manager...") },
            leadingIcon = {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = KdkmpColors.TextMuted
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = KdkmpColors.TextMuted
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = KdkmpColors.CardBg,
                unfocusedContainerColor = KdkmpColors.CardBg,
                focusedBorderColor = KdkmpColors.Emerald,
                unfocusedBorderColor = KdkmpColors.Border
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))

        // Koramil chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            koramilOptions.forEach { koramil ->
                val selected = selectedKoramil.equals(koramil, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedKoramil = koramil
                        onKoramilFilterChange(koramil)
                    },
                    label = { Text(koramil, maxLines = 1) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KdkmpColors.Emerald,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = KdkmpColors.Border,
                        selectedBorderColor = KdkmpColors.Emerald
                    )
                )
            }
        }

        // Operational status chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            statusOptions.forEach { status ->
                val selected = selectedStatus == status
                FilterChip(
                    selected = selected,
                    onClick = { selectedStatus = status },
                    label = {
                        Text(
                            text = if (status == "Semua") "Semua Status" else status,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    } else null,
                    shape = RoundedCornerShape(999.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KdkmpColors.EmeraldSoft,
                        selectedLabelColor = KdkmpColors.EmeraldDark,
                        selectedLeadingIconColor = KdkmpColors.EmeraldDark
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = KdkmpColors.Border,
                        selectedBorderColor = KdkmpColors.Emerald.copy(alpha = 0.4f)
                    )
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        if (filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Storefront,
                title = "Unit tidak ditemukan",
                subtitle = if (query.isNotBlank() || selectedKoramil != "Semua" || selectedStatus != "Semua") {
                    "Coba ubah kata kunci pencarian atau reset filter wilayah/status."
                } else {
                    "Belum ada data KDKMP yang dimuat dari spreadsheet."
                },
                action = if (query.isNotBlank() || selectedKoramil != "Semua" || selectedStatus != "Semua") {
                    {
                        OutlinedButton(onClick = {
                            query = ""
                            selectedKoramil = "Semua"
                            selectedStatus = "Semua"
                            onKoramilFilterChange("Semua")
                        }) {
                            Text("Reset Filter")
                        }
                    }
                } else null
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { "${it.koramil}_${it.namaKdkmp}_${it.no}" }) { item ->
                    KdkmpItemCard(item = item, onClick = { onSelect(item) })
                }
            }
        }
    }
}

@Composable
private fun KdkmpItemCard(item: KdkmpItem, onClick: () -> Unit) {
    CleanCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Number badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KdkmpColors.EmeraldSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.no.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = KdkmpColors.EmeraldDark
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.namaKdkmp,
                        style = MaterialTheme.typography.titleMedium,
                        color = KdkmpColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    StatusPill(text = item.statusOperasional.ifBlank { "Belum" })
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = KdkmpColors.TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = buildString {
                            append(item.koramil)
                            if (item.kecamatan.isNotBlank()) {
                                append(" • Kec. ")
                                append(item.kecamatan)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Person,
                        contentDescription = null,
                        tint = KdkmpColors.TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = item.namaManager.ifBlank { "Belum ada manager" },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.namaManager.isNotBlank()) KdkmpColors.TextPrimary else KdkmpColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.statusManager.isNotBlank()) {
                        StatusPill(text = item.statusManager)
                    }
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = KdkmpColors.TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
