package id.kodim0322.kdkmp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.VendorItem

@Composable
fun VendorsScreen(
    vendors: List<VendorItem>,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Kontak Vendor",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = onRefresh, enabled = !isLoading) {
                Text(if (isLoading) "..." else "Muat Ulang")
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vendors) { v ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(v.kategori, fontWeight = FontWeight.Bold)
                        Text(v.vendor.ifBlank { "-" })
                        Text(
                            "PIC: ${v.pic.ifBlank { "-" }} • HP: ${v.noHp.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "Status: ${v.status}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
