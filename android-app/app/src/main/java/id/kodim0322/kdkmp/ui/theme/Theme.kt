package id.kodim0322.kdkmp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KodimLightColors = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0A330E),
    secondary = Color(0xFFB78900),
    onSecondary = Color.White,
    background = Color(0xFFF5F7F5),
    surface = Color.White
)

@Composable
fun KdkmpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KodimLightColors,
        content = content
    )
}
