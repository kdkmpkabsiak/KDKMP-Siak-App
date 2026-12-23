package id.kodim0322.kdkmp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.DashboardData

@Composable
fun DashboardScreen(
    data: DashboardData?,
    isLoading: Boolean,
    error: String?,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Dashboard KDKMP",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Kodim 0322/Siak Sri Indrapura",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onRefresh, enabled = !isLoading) {
                Text(if (isLoading) "Memuat..." else "Sinkron")
            }
        }

        Spacer(Modifier.height(12.dp))

        if (error != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        if (data == null && isLoading) {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            }
            return
        }

        if (data != null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard("Total KDKMP", data.totalKdkmp.toString(), Modifier.weight(1f))
                        StatCard("Manager Ada", data.managerAda.toString(), Modifier.weight(1f))
                        StatCard("Siap/Sudah", "${data.opSudah + data.opSiap}", Modifier.weight(1f))
                    }
                }

                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Rekap Sarpras", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Rak: ${data.sarprasSummary.rak} | Mebel: ${data.sarprasSummary.mebel} | CCTV: ${data.sarprasSummary.cctv}")
                            Text("Mesin Kasir: ${data.sarprasSummary.mesinKasir} | Internet: ${data.sarprasSummary.internet}")
                        }
                    }
                }

                item {
                    Text(
                        "Rekap per Koramil",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(data.rekapKoramil) { k ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(k.koramil, fontWeight = FontWeight.Bold)
                                Text(
                                    "Manager Ada: ${k.managerAda} | Belum: ${k.managerTidakAda}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    "Op Sudah: ${k.opSudah} | Siap: ${k.opSiap} | Belum: ${k.opBelum}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Badge {
                                Text("${k.jumlahKdkmp} Unit")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
