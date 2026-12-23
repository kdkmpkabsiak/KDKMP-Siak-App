package id.kodim0322.kdkmp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
