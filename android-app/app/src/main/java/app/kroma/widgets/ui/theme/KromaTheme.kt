package app.kroma.widgets.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object KromaPalette {
    val BgVoid = Color(0xFF08090C)
    val BentoCard = Color(0xFF11131B)
    val BentoElevated = Color(0xFF181C28)
    val BentoBorder = Color(0xFF252A3B)
    val VoltAccent = Color(0xFFD4FF33)
    val OriginCyan = Color(0xFF38BDF8)
    val CoralAccent = Color(0xFFFF5A36)
    val TextPrimary = Color(0xFFF4F5F8)
    val TextMuted = Color(0xFF8A90A2)
}

private val DarkBentoColorScheme = darkColorScheme(
    primary = KromaPalette.VoltAccent,
    onPrimary = Color(0xFF090A0E),
    secondary = KromaPalette.OriginCyan,
    onSecondary = Color(0xFF090A0E),
    tertiary = KromaPalette.CoralAccent,
    background = KromaPalette.BgVoid,
    onBackground = KromaPalette.TextPrimary,
    surface = KromaPalette.BentoCard,
    onSurface = KromaPalette.TextPrimary,
    surfaceVariant = KromaPalette.BentoElevated,
    onSurfaceVariant = KromaPalette.TextMuted,
    outline = KromaPalette.BentoBorder
)

@Composable
fun KromaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkBentoColorScheme,
        content = content
    )
}
