package id.kodim0322.kdkmp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.VendorItem
import id.kodim0322.kdkmp.ui.components.CleanCard
import id.kodim0322.kdkmp.ui.components.EmptyState
import id.kodim0322.kdkmp.ui.components.IconBadge
import id.kodim0322.kdkmp.ui.components.StatusPill
import id.kodim0322.kdkmp.ui.theme.KdkmpColors

@Composable
fun VendorsScreen(
    vendors: List<VendorItem>,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filtered = remember(vendors, query) {
        if (query.isBlank()) vendors
        else vendors.filter { v ->
            v.kategori.contains(query, ignoreCase = true) ||
                v.vendor.contains(query, ignoreCase = true) ||
                v.pic.contains(query, ignoreCase = true) ||
                v.status.contains(query, ignoreCase = true)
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
                    text = "Kontak Vendor",
                    style = MaterialTheme.typography.headlineSmall,
                    color = KdkmpColors.TextPrimary
                )
                Text(
                    text = "${filtered.size} mitra terdaftar di Data_Vendor",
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

        // Search
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari kategori, vendor, atau PIC...") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = KdkmpColors.TextMuted)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus", tint = KdkmpColors.TextMuted)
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

        if (filtered.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Business,
                title = "Belum ada vendor",
                subtitle = if (query.isNotBlank()) "Tidak ada vendor yang sesuai pencarian." else "Data vendor belum dimuat dari spreadsheet."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { "${it.no}_${it.kategori}_${it.vendor}" }) { v ->
                    CleanCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    IconBadge(
                                        icon = vendorIcon(v.kategori),
                                        tint = KdkmpColors.Emerald,
                                        bgColor = KdkmpColors.EmeraldSoft,
                                        size = 38
                                    )
                                    Column {
                                        Text(
                                            text = v.kategori,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = KdkmpColors.TextPrimary
                                        )
                                        Text(
                                            text = v.vendor.ifBlank { "Belum ditentukan" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KdkmpColors.TextSecondary
                                        )
                                    }
                                }
                                StatusPill(text = v.status.ifBlank { "-" })
                            }

                            HorizontalDivider(color = KdkmpColors.Border)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.PersonOutline,
                                            contentDescription = null,
                                            tint = KdkmpColors.TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "PIC: ${v.pic.ifBlank { "-" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = KdkmpColors.TextPrimary
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Phone,
                                            contentDescription = null,
                                            tint = KdkmpColors.TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = v.noHp.ifBlank { "-" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KdkmpColors.TextSecondary
                                        )
                                    }
                                }

                                if (v.noHp.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilledTonalIconButton(
                                            onClick = {
                                                val clean = v.noHp.replace(Regex("[^+0-9]"), "")
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
                                                }
                                            },
                                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = KdkmpColors.InfoBg,
                                                contentColor = KdkmpColors.InfoFg
                                            ),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Call, "Telepon", modifier = Modifier.size(16.dp))
                                        }
                                        FilledTonalIconButton(
                                            onClick = {
                                                var clean = v.noHp.replace(Regex("[^0-9]"), "")
                                                if (clean.startsWith("0")) clean = "62" + clean.drop(1)
                                                runCatching {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean"))
                                                    )
                                                }
                                            },
                                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = KdkmpColors.SuccessBg,
                                                contentColor = KdkmpColors.SuccessFg
                                            ),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Chat, "WhatsApp", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun vendorIcon(kategori: String): ImageVector {
    val k = kategori.lowercase()
    return when {
        k.contains("rak") -> Icons.Rounded.ViewModule
        k.contains("mebel") || k.contains("furni") -> Icons.Rounded.Chair
        k.contains("cctv") || k.contains("kamera") -> Icons.Rounded.Videocam
        k.contains("kasir") || k.contains("pos") -> Icons.Rounded.PointOfSale
        k.contains("internet") || k.contains("wifi") || k.contains("jaringan") -> Icons.Rounded.Wifi
        k.contains("ac") || k.contains("pendingin") -> Icons.Rounded.AcUnit
        k.contains("listrik") -> Icons.Rounded.Bolt
        k.contains("truck") || k.contains("pickup") || k.contains("armada") -> Icons.Rounded.LocalShipping
        k.contains("lpg") || k.contains("gas") -> Icons.Rounded.PropaneTank
        k.contains("beras") -> Icons.Rounded.Grain
        k.contains("pupuk") -> Icons.Rounded.Eco
        else -> Icons.Rounded.Business
    }
}
