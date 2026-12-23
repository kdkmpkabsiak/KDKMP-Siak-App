package id.kodim0322.kdkmp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.kodim0322.kdkmp.data.model.KdkmpItem
import id.kodim0322.kdkmp.ui.theme.KdkmpColors

data class BadgePalette(val bg: Color, val fg: Color)

fun statusPalette(status: String): BadgePalette {
    val s = status.trim().lowercase()
    return when {
        s.isBlank() || s == "-" -> BadgePalette(KdkmpColors.NeutralBg, KdkmpColors.NeutralFg)
        s.contains("sudah") || s == "ada" || s.contains("aktif") || s.contains("tersedia") || s.contains("selesai") || s.contains("ok") || s.contains("lengkap") ->
            BadgePalette(KdkmpColors.SuccessBg, KdkmpColors.SuccessFg)
        s.contains("siap") || s.contains("proses") || s.contains("sebagian") || s.contains("tahap") ->
            BadgePalette(KdkmpColors.WarningBg, KdkmpColors.WarningFg)
        s.contains("tidak") || s.contains("belum") || s.contains("kosong") || s.contains("rusak") ->
            BadgePalette(KdkmpColors.DangerBg, KdkmpColors.DangerFg)
        else -> BadgePalette(KdkmpColors.InfoBg, KdkmpColors.InfoFg)
    }
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    palette: BadgePalette = statusPalette(text),
    icon: ImageVector? = null
) {
    val label = text.trim().ifBlank { "Belum" }
    Surface(
        modifier = modifier,
        color = palette.bg,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.fg,
                    modifier = Modifier.size(12.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.fg)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = palette.fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CleanCard(
    modifier: Modifier = Modifier,
    containerColor: Color = KdkmpColors.CardBg,
    borderColor: Color = KdkmpColors.Border,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color = KdkmpColors.Emerald,
    bgColor: Color = KdkmpColors.EmeraldSoft,
    size: Int = 36
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((size * 0.54f).dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KdkmpColors.Emerald,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = KdkmpColors.TextPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.TextSecondary
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(KdkmpColors.NeutralBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = KdkmpColors.TextMuted,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = KdkmpColors.TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = KdkmpColors.TextSecondary
        )
        if (action != null) {
            Spacer(Modifier.height(6.dp))
            action()
        }
    }
}

@Composable
fun QuickOptionChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { opt ->
            val isSelected = selected.equals(opt, ignoreCase = true)
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(opt) },
                label = {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KdkmpColors.EmeraldSoft,
                    selectedLabelColor = KdkmpColors.EmeraldDark
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = KdkmpColors.Border,
                    selectedBorderColor = KdkmpColors.Emerald.copy(alpha = 0.4f)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerLoginDialog(
    kdkmpList: List<id.kodim0322.kdkmp.data.model.KdkmpItem>,
    onDismiss: () -> Unit,
    onLoginSuccess: (kdkmpName: String, managerName: String, koramil: String) -> Unit
) {
    var selectedKoramil by remember { mutableStateOf("Semua") }
    var selectedKdkmp by remember { mutableStateOf<id.kodim0322.kdkmp.data.model.KdkmpItem?>(null) }
    var inputManagerName by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val koramilOptions = listOf("Semua", "Koramil 01", "Koramil 02", "Koramil 03", "Koramil 04", "Koramil 05", "Koramil 06")

    val filteredList = remember(kdkmpList, selectedKoramil) {
        if (selectedKoramil == "Semua") kdkmpList
        else kdkmpList.filter { it.koramil.contains(selectedKoramil, ignoreCase = true) }
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(androidx.compose.material.icons.Icons.Rounded.Lock, contentDescription = null, tint = KdkmpColors.Emerald)
                Text("Login Manager KDKMP", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Pilih unit KDKMP Anda dan masukkan nama Manager untuk mengaktifkan akses edit data pada unit tersebut.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KdkmpColors.TextSecondary
                )

                Text("Pilih Koramil:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                ScrollableTabRow(
                    selectedTabIndex = koramilOptions.indexOf(selectedKoramil).coerceAtLeast(0),
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {}
                ) {
                    koramilOptions.forEach { kor ->
                        Tab(
                            selected = selectedKoramil == kor,
                            onClick = { selectedKoramil = kor; selectedKdkmp = null },
                            text = { Text(kor, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Pilih KDKMP Unit:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedKdkmp?.namaKdkmp ?: "-- Pilih KDKMP Unit --",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KdkmpColors.Emerald,
                            unfocusedBorderColor = KdkmpColors.Border
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        filteredList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.namaKdkmp} (${item.koramil})", style = MaterialTheme.typography.bodySmall) },
                                onClick = {
                                    selectedKdkmp = item
                                    if (item.namaManager.isNotBlank() && item.namaManager != "-") {
                                        inputManagerName = item.namaManager
                                    }
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Text("Nama Manager / Penanggung Jawab:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = inputManagerName,
                    onValueChange = { inputManagerName = it; errorText = null },
                    placeholder = { Text("Contoh: Budi Santoso") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KdkmpColors.Emerald,
                        unfocusedBorderColor = KdkmpColors.Border
                    )
                )

                if (selectedKdkmp != null && selectedKdkmp!!.namaManager.isNotBlank() && selectedKdkmp!!.namaManager != "-") {
                    Text(
                        "Manager di Sheets: ${selectedKdkmp!!.namaManager}",
                        style = MaterialTheme.typography.labelSmall,
                        color = KdkmpColors.Emerald
                    )
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = KdkmpColors.DangerFg
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedKdkmp == null) {
                        errorText = "Silakan pilih unit KDKMP terlebih dahulu."
                        return@Button
                    }
                    if (inputManagerName.isBlank()) {
                        errorText = "Silakan masukkan nama Manager."
                        return@Button
                    }
                    onLoginSuccess(selectedKdkmp!!.namaKdkmp, inputManagerName.trim(), selectedKdkmp!!.koramil)
                },
                colors = ButtonDefaults.buttonColors(containerColor = KdkmpColors.Emerald)
            ) {
                Icon(androidx.compose.material.icons.Icons.Rounded.Check, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Login Manager")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = KdkmpColors.TextSecondary)
            }
        }
    )
}

