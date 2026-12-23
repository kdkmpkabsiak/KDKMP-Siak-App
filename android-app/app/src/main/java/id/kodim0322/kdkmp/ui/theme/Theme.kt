package id.kodim0322.kdkmp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object KdkmpColors {
    val EmeraldDark = Color(0xFF063A22)
    val Emerald = Color(0xFF0D5C38)
    val EmeraldSoft = Color(0xFFE6F2EC)
    val Gold = Color(0xFFC59624)
    val GoldSoft = Color(0xFFFBF3DC)
    val SurfaceBg = Color(0xFFF6F8F7)
    val CardBg = Color(0xFFFFFFFF)
    val Border = Color(0xFFE2E8E5)
    val TextPrimary = Color(0xFF14211B)
    val TextSecondary = Color(0xFF5A6B63)
    val TextMuted = Color(0xFF83938B)

    // Semantic status colors
    val SuccessBg = Color(0xFFE6F4EC)
    val SuccessFg = Color(0xFF0E6A3E)
    val WarningBg = Color(0xFFFFF4DE)
    val WarningFg = Color(0xFF9A6700)
    val DangerBg = Color(0xFFFCEBEC)
    val DangerFg = Color(0xFFB42318)
    val NeutralBg = Color(0xFFEEF2F0)
    val NeutralFg = Color(0xFF4F5E57)
    val InfoBg = Color(0xFFE8F1FB)
    val InfoFg = Color(0xFF175CD3)
}

private val KodimLightColors = lightColorScheme(
    primary = KdkmpColors.Emerald,
    onPrimary = Color.White,
    primaryContainer = KdkmpColors.EmeraldSoft,
    onPrimaryContainer = KdkmpColors.EmeraldDark,
    secondary = KdkmpColors.Gold,
    onSecondary = Color.White,
    secondaryContainer = KdkmpColors.GoldSoft,
    onSecondaryContainer = Color(0xFF5E4300),
    background = KdkmpColors.SurfaceBg,
    onBackground = KdkmpColors.TextPrimary,
    surface = KdkmpColors.CardBg,
    onSurface = KdkmpColors.TextPrimary,
    surfaceVariant = Color(0xFFECF0EE),
    onSurfaceVariant = KdkmpColors.TextSecondary,
    outline = Color(0xFFC9D3CE),
    outlineVariant = KdkmpColors.Border,
    error = Color(0xFFB42318),
    onError = Color.White,
    errorContainer = KdkmpColors.DangerBg,
    onErrorContainer = Color(0xFF7A1710)
)

private val KdkmpTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp
    )
)

private val KdkmpShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KdkmpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KodimLightColors,
        typography = KdkmpTypography,
        shapes = KdkmpShapes,
        content = content
    )
}
