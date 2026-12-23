package id.kodim0322.kdkmp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.kodim0322.kdkmp.R
import id.kodim0322.kdkmp.data.model.DashboardData
import id.kodim0322.kdkmp.data.model.KoramilRekap
import id.kodim0322.kdkmp.ui.components.CleanCard
import id.kodim0322.kdkmp.ui.components.EmptyState
import id.kodim0322.kdkmp.ui.components.IconBadge
import id.kodim0322.kdkmp.ui.components.SectionHeader
import id.kodim0322.kdkmp.ui.components.StatusPill
import id.kodim0322.kdkmp.ui.components.BadgePalette
import id.kodim0322.kdkmp.ui.theme.KdkmpColors

@Composable
fun DashboardScreen(
    data: DashboardData?,
    isLoading: Boolean,
    error: String?,
    lastSynced: String?,
    loggedInKdkmpName: String?,
    loggedInManagerName: String?,
    onOpenLoginDialog: () -> Unit,
    onLogoutManager: () -> Unit,
    onRefresh: () -> Unit,
    onSelectKoramil: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KdkmpColors.SurfaceBg)
    ) {
        // Branded top header
        Surface(color = KdkmpColors.SurfaceBg) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_kdkmp_logo),
                        contentDescription = "Logo KDKMP Siak",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "KDKMP Siak",
                            style = MaterialTheme.typography.titleLarge,
                            color = KdkmpColors.TextPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Kodim 0322/Siak",
                                style = MaterialTheme.typography.bodySmall,
                                color = KdkmpColors.TextSecondary
                            )
                            if (!lastSynced.isNullOrBlank()) {
                                Text(
                                    text = "• Sinkron $lastSynced",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KdkmpColors.Emerald
                                )
                            }
                        }
                    }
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
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sinkronkan Spreadsheet"
                        )
                    }
                }
            }
        }

        if (isLoading && data != null) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = KdkmpColors.Emerald,
                trackColor = KdkmpColors.EmeraldSoft
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CleanCard(
                    containerColor = if (loggedInKdkmpName != null) KdkmpColors.SuccessBg else KdkmpColors.CardBg,
                    borderColor = if (loggedInKdkmpName != null) KdkmpColors.SuccessFg.copy(alpha = 0.3f) else KdkmpColors.Border
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (loggedInKdkmpName != null) Icons.Rounded.VerifiedUser else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                tint = if (loggedInKdkmpName != null) KdkmpColors.SuccessFg else KdkmpColors.Gold
                            )
                            Column {
                                Text(
                                    text = if (loggedInKdkmpName != null) "Login Manager: ${loggedInManagerName ?: "Manager"}" else "Akses Edit Terbatas",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KdkmpColors.TextPrimary
                                )
                                Text(
                                    text = if (loggedInKdkmpName != null) "Unit: $loggedInKdkmpName" else "Login sebagai manager untuk mengedit data KDKMP.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KdkmpColors.TextSecondary
                                )
                            }
                        }
                        if (loggedInKdkmpName != null) {
                            TextButton(onClick = onLogoutManager) {
                                Text("Keluar", color = KdkmpColors.DangerFg, style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Button(
                                onClick = onOpenLoginDialog,
                                colors = ButtonDefaults.buttonColors(containerColor = KdkmpColors.Emerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Login Manager", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            if (error != null) {
                item {
                    CleanCard(
                        containerColor = KdkmpColors.DangerBg,
                        borderColor = KdkmpColors.DangerFg.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = KdkmpColors.DangerFg
                            )
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall,
                                color = KdkmpColors.DangerFg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (data == null && isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = KdkmpColors.Emerald)
                            Text(
                                "Menyinkronkan data spreadsheet...",
                                style = MaterialTheme.typography.bodySmall,
                                color = KdkmpColors.TextSecondary
                            )
                        }
                    }
                }
                return@LazyColumn
            }

            if (data == null) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.CloudOff,
                        title = "Belum ada data",
                        subtitle = "Tekan sinkron untuk memuat data langsung dari Google Sheets.",
                        action = {
                            Button(onClick = onRefresh) {
                                Icon(Icons.Rounded.Sync, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sinkron Sekarang")
                            }
                        }
                    )
                }
                return@LazyColumn
            }

            // Hero Summary Card
            item {
                HeroSummaryCard(data)
            }

            // 2x2 KPI Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Manager Ada",
                            value = data.managerAda,
                            total = data.totalKdkmp,
                            icon = Icons.Rounded.ManageAccounts,
                            tint = KdkmpColors.SuccessFg,
                            bg = KdkmpColors.SuccessBg,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Manager Belum",
                            value = data.managerTidakAda,
                            total = data.totalKdkmp,
                            icon = Icons.Rounded.PersonOff,
                            tint = KdkmpColors.DangerFg,
                            bg = KdkmpColors.DangerBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            label = "Sudah Operasi",
                            value = data.opSudah,
                            total = data.totalKdkmp,
                            icon = Icons.Rounded.CheckCircleOutline,
                            tint = KdkmpColors.Emerald,
                            bg = KdkmpColors.EmeraldSoft,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Siap / Belum",
                            value = data.opSiap,
                            total = data.totalKdkmp,
                            extraLabel = "Belum: ${data.opBelum}",
                            icon = Icons.Rounded.Schedule,
                            tint = KdkmpColors.WarningFg,
                            bg = KdkmpColors.WarningBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Rekap Sarpras
            item {
                CleanCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader(
                            title = "Rekap Sarpras Utama",
                            subtitle = "Total ketersediaan dari ${data.totalKdkmp} unit KDKMP",
                            icon = Icons.Rounded.Inventory2
                        )
                        HorizontalDivider(color = KdkmpColors.Border)
                        SarprasProgressRow("Rak", data.sarprasSummary.rak, data.totalKdkmp, Icons.Rounded.ViewModule)
                        SarprasProgressRow("Mebel", data.sarprasSummary.mebel, data.totalKdkmp, Icons.Rounded.Chair)
                        SarprasProgressRow("CCTV", data.sarprasSummary.cctv, data.totalKdkmp, Icons.Rounded.Videocam)
                        SarprasProgressRow("Mesin Kasir", data.sarprasSummary.mesinKasir, data.totalKdkmp, Icons.Rounded.PointOfSale)
                        SarprasProgressRow("Internet", data.sarprasSummary.internet, data.totalKdkmp, Icons.Rounded.Wifi)
                    }
                }
            }

            // Rekap per Koramil header
            item {
                SectionHeader(
                    title = "Rekap per Koramil",
                    subtitle = "Ketuk wilayah untuk membuka daftar unit",
                    icon = Icons.Rounded.Shield
                )
            }

            items(data.rekapKoramil) { k ->
                KoramilCard(k = k, onClick = { onSelectKoramil(k.koramil) })
            }
        }
    }
}

@Composable
private fun HeroSummaryCard(data: DashboardData) {
    val total = data.totalKdkmp.coerceAtLeast(1)
    val sudahPct = (data.opSudah.toFloat() / total).coerceIn(0f, 1f)
    val siapPct = (data.opSiap.toFloat() / total).coerceIn(0f, 1f)
    val combinedPct = ((data.opSudah + data.opSiap) * 100 / total)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(KdkmpColors.Emerald, KdkmpColors.EmeraldDark)
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "TOTAL UNIT KDKMP",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${data.totalKdkmp}",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 44.sp
                    )
                }
                Surface(
                    color = KdkmpColors.Gold.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFFF3D585),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "$combinedPct% Siap/Jalan",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFCE7AD)
                        )
                    }
                }
            }

            // Segmented horizontal bar
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    if (sudahPct > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(sudahPct)
                                .background(Color(0xFF4ADE80))
                        )
                    }
                    if (siapPct > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(siapPct)
                                .background(Color(0xFFFACC15))
                        )
                    }
                    val rem = (1f - sudahPct - siapPct).coerceAtLeast(0.001f)
                    Box(modifier = Modifier.fillMaxHeight().weight(rem))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendDot(Color(0xFF4ADE80), "Sudah: ${data.opSudah}")
                    LegendDot(Color(0xFFFACC15), "Siap: ${data.opSiap}")
                    LegendDot(Color.White.copy(alpha = 0.45f), "Belum: ${data.opBelum}")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.88f)
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: Int,
    total: Int,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    extraLabel: String? = null
) {
    val pct = if (total > 0) (value * 100 / total) else 0
    CleanCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(icon = icon, tint = tint, bgColor = bg, size = 34)
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = KdkmpColors.TextMuted
                )
            }
            Column {
                Text(
                    text = value.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = KdkmpColors.TextPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = KdkmpColors.TextSecondary
                )
                if (extraLabel != null) {
                    Text(
                        text = extraLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = KdkmpColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun SarprasProgressRow(
    label: String,
    count: Int,
    total: Int,
    icon: ImageVector
) {
    val progress = if (total > 0) (count.toFloat() / total).coerceIn(0f, 1f) else 0f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KdkmpColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = KdkmpColors.TextPrimary
                )
            }
            Text(
                text = "$count / $total",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = KdkmpColors.Emerald
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = KdkmpColors.Emerald,
            trackColor = KdkmpColors.EmeraldSoft
        )
    }
}

@Composable
private fun KoramilCard(k: KoramilRekap, onClick: () -> Unit) {
    val total = k.jumlahKdkmp.coerceAtLeast(1)
    val mgrPct = (k.managerAda.toFloat() / total).coerceIn(0f, 1f)
    CleanCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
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
                        icon = Icons.Rounded.LocationOn,
                        tint = KdkmpColors.Emerald,
                        bgColor = KdkmpColors.EmeraldSoft,
                        size = 36
                    )
                    Column {
                        Text(
                            text = k.koramil,
                            style = MaterialTheme.typography.titleMedium,
                            color = KdkmpColors.TextPrimary
                        )
                        Text(
                            text = "Manager: ${k.managerAda}/${k.jumlahKdkmp} ada",
                            style = MaterialTheme.typography.bodySmall,
                            color = KdkmpColors.TextSecondary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = "${k.jumlahKdkmp} Unit",
                        palette = BadgePalette(KdkmpColors.NeutralBg, KdkmpColors.TextPrimary)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = KdkmpColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { mgrPct },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = KdkmpColors.Emerald,
                trackColor = KdkmpColors.NeutralBg
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = "Sudah ${k.opSudah}",
                    palette = BadgePalette(KdkmpColors.SuccessBg, KdkmpColors.SuccessFg)
                )
                StatusPill(
                    text = "Siap ${k.opSiap}",
                    palette = BadgePalette(KdkmpColors.WarningBg, KdkmpColors.WarningFg)
                )
                StatusPill(
                    text = "Belum ${k.opBelum}",
                    palette = BadgePalette(KdkmpColors.DangerBg, KdkmpColors.DangerFg)
                )
            }
        }
    }
}
