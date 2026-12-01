/*
 * KROMA Widgets Studio
 * Digital Signature & Author Metadata: created by he1pex
 */
package app.kroma.widgets.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.ui.theme.KromaPalette

@Composable
fun KromaBrandMark(size: Dp = 36.dp) {
    Canvas(
        modifier = Modifier
            .size(size)
            .background(Color(0xFF10121A), RoundedCornerShape(size * 0.28f))
            .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(size * 0.28f))
    ) {
        val w = this.size.width
        val h = this.size.height

        // Left vertical Bento stem of "K"
        drawRoundRect(
            color = KromaPalette.TextPrimary,
            topLeft = Offset(w * 0.19f, h * 0.18f),
            size = Size(w * 0.24f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(
            color = Color(0xFF090A0E),
            radius = w * 0.045f,
            center = Offset(w * 0.31f, h * 0.30f)
        )

        // Upper-right Bento K arm (Volt)
        val upper = Path().apply {
            moveTo(w * 0.60f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.40f)
            lineTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.33f)
            close()
        }
        drawPath(upper, KromaPalette.VoltAccent)

        // Lower-right Bento K leg (Coral)
        val lower = Path().apply {
            moveTo(w * 0.50f, h * 0.52f)
            lineTo(w * 0.82f, h * 0.60f)
            lineTo(w * 0.82f, h * 0.82f)
            lineTo(w * 0.60f, h * 0.82f)
            lineTo(w * 0.50f, h * 0.67f)
            close()
        }
        drawPath(lower, KromaPalette.CoralAccent)
    }
}

@Composable
fun KromaTopHeader(
    subtitle: String = "ORIGIN OS 7 · BENTO STUDIO",
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            KromaBrandMark(size = 38.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "KROMA",
                        color = KromaPalette.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(KromaPalette.OriginCyan.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                            .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ORIGIN 7",
                            color = KromaPalette.OriginCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = subtitle,
                    color = KromaPalette.TextMuted,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp
                )
            }
        }
        trailing?.invoke()
    }
}
