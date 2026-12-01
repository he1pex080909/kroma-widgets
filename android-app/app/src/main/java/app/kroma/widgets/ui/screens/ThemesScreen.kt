package app.kroma.widgets.ui.screens

import android.app.WallpaperManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.PresetCatalog
import app.kroma.widgets.model.ThemePack
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.renderer.WidgetCanvasRenderer
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.theme.KromaPalette

@Composable
fun ThemesScreen(
    onOpenWidget: (WidgetConfig) -> Unit,
    onThemeSaved: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "ГОТОВЫЕ СЕТАПЫ · ОБОИ + ВИДЖЕТЫ")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(PresetCatalog.themePacks, key = { it.id }) { pack ->
                ThemePackCard(
                    pack = pack,
                    onApplyWallpaper = {
                        runCatching {
                            val bmp = WidgetCanvasRenderer.renderThemeWallpaper(
                                artworkId = pack.wallpaperArtworkId,
                                accentHex = pack.accentHex
                            )
                            WallpaperManager.getInstance(context).setBitmap(bmp)
                            Toast.makeText(context, "Обои «${pack.title}» установлены!", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(context, "Не удалось установить обои: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSavePackWidgets = {
                        pack.widgets.forEach { w ->
                            WidgetRepository.upsertSavedWidget(context, w)
                        }
                        onThemeSaved()
                        Toast.makeText(
                            context,
                            "Все виджеты темы «${pack.title}» добавлены в «Мои виджеты»!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onSelectWidget = onOpenWidget
                )
            }
        }
    }
}

@Composable
private fun ThemePackCard(
    pack: ThemePack,
    onApplyWallpaper: () -> Unit,
    onSavePackWidgets: () -> Unit,
    onSelectWidget: (WidgetConfig) -> Unit
) {
    val accent = Color(WidgetCanvasRenderer.parseColorSafe(pack.accentHex))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KromaPalette.BentoCard)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pack.title,
                    color = KromaPalette.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = pack.subtitle,
                    color = KromaPalette.TextMuted,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = pack.tag,
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Preview first widget in the pack
        val heroWidget = pack.widgets.first()
        Box(modifier = Modifier.clickable { onSelectWidget(heroWidget) }) {
            WidgetLivePreview(
                config = heroWidget,
                showOriginBackdrop = true,
                maxPreviewHeight = 155.dp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onApplyWallpaper,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Обои на экран", color = KromaPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSavePackWidgets,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF090A0E)
                )
            ) {
                Text("Взять набор (${pack.widgets.size})", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
