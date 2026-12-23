package id.kodim0322.kdkmp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.KdkmpItem

private val KORAMIL_FILTERS = listOf(
    "Semua",
    "Koramil 01",
    "Koramil 02",
    "Koramil 03",
    "Koramil 04",
    "Koramil 05",
    "Koramil 06"
)

@Composable
fun KdkmpListScreen(
    items: List<KdkmpItem>,
    isLoading: Boolean,
    onSelect: (KdkmpItem) -> Unit,
    onRefresh: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedKoramil by remember { mutableStateOf("Semua") }

    val filtered = remember(items, query, selectedKoramil) {
        items.filter { item ->
            val matchKoramil = selectedKoramil == "Semua" ||
                item.koramil.contains(selectedKoramil, ignoreCase = true)
            val matchQuery = query.isBlank() ||
                item.namaKdkmp.contains(query, ignoreCase = true) ||
                item.kecamatan.contains(query, ignoreCase = true) ||
                item.namaManager.contains(query, ignoreCase = true)
            matchKoramil && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Data KDKMP (${filtered.size})",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = onRefresh, enabled = !isLoading) {
                Text(if (isLoading) "..." else "Muat Ulang")
            }
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Cari KDKMP, Kecamatan, atau Manager") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KORAMIL_FILTERS.forEach { koramil ->
                FilterChip(
                    selected = selectedKoramil == koramil,
                    onClick = { selectedKoramil = koramil },
                    label = { Text(koramil) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { "${it.koramil}_${it.namaKdkmp}" }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(item) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${item.no}. ${item.namaKdkmp}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            AssistChip(
                                onClick = { onSelect(item) },
                                label = { Text(item.statusOperasional.ifBlank { "Belum" }) }
                            )
                        }
                        Text(
                            "${item.koramil} • Kec. ${item.kecamatan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.namaManager.isNotBlank()) {
                            Text(
                                "Manager: ${item.namaManager} (${item.statusManager})",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
