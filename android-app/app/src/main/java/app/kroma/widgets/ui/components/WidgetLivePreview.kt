package app.kroma.widgets.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.model.WidgetSize
import app.kroma.widgets.renderer.WidgetCanvasRenderer
import java.io.File

@Composable
fun WidgetLivePreview(
    config: WidgetConfig,
    modifier: Modifier = Modifier,
    showOriginBackdrop: Boolean = false,
    backdropPhotoPath: String = "",
    maxPreviewHeight: Dp = 190.dp
) {
    val context = LocalContext.current

    val renderDims = when (config.size) {
        WidgetSize.PILL -> 520 to 238
        WidgetSize.SMALL -> 380 to 380
        WidgetSize.MEDIUM -> 640 to 300
        WidgetSize.LARGE -> 520 to 520
    }

    val imageBitmap = remember(config) {
        WidgetCanvasRenderer.renderWidgetBitmap(
            context = context,
            config = config,
            widthPx = renderDims.first,
            heightPx = renderDims.second
        ).asImageBitmap()
    }

    val backdropBmp = remember(backdropPhotoPath) {
        if (backdropPhotoPath.isNotBlank() && File(backdropPhotoPath).exists()) {
            runCatching { BitmapFactory.decodeFile(backdropPhotoPath)?.asImageBitmap() }.getOrNull()
        } else null
    }

    Box(
        modifier = if (showOriginBackdrop) {
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF0C1528),
                            Color(0xFF1D2C4E),
                            Color(0xFF121024)
                        )
                    )
                )
                .border(1.dp, Color(0xFF2B3B5E), RoundedCornerShape(24.dp))
        } else {
            modifier
        },
        contentAlignment = Alignment.Center
    ) {
        if (showOriginBackdrop && backdropBmp != null) {
            Image(
                bitmap = backdropBmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.18f))
            )
        }

        val aspect = when (config.size) {
            WidgetSize.PILL -> 2.18f
            WidgetSize.SMALL -> 1f
            WidgetSize.MEDIUM -> 2.13f
            WidgetSize.LARGE -> 1f
        }
        Box(
            modifier = if (showOriginBackdrop) Modifier.padding(18.dp) else Modifier,
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = imageBitmap,
                contentDescription = config.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .heightIn(max = maxPreviewHeight)
                    .aspectRatio(aspect)
            )
        }
    }
}
