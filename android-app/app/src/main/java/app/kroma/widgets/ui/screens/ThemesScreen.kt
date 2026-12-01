package app.kroma.widgets.ui.screens

import android.app.WallpaperManager
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.BgMode
import app.kroma.widgets.model.PresetCatalog
import app.kroma.widgets.model.ThemePack
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.renderer.WidgetCanvasRenderer
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.theme.KromaPalette
import java.io.File

@Composable
fun ThemesScreen(
    onOpenWidget: (WidgetConfig) -> Unit,
    onThemeSaved: () -> Unit
) {
    val context = LocalContext.current
    var customThemeBgPath by remember { mutableStateOf(WidgetRepository.getCustomThemeBg(context)) }
    var injectBgIntoWidgets by remember { mutableStateOf(true) }

    val bgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val savedPath = WidgetRepository.importGalleryPhoto(context, uri)
            if (savedPath != null) {
                customThemeBgPath = savedPath
                WidgetRepository.setCustomThemeBg(context, savedPath)
                Toast.makeText(context, "Свой фон добавлен для всех оформлений!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "ОФОРМЛЕНИЕ · СВОЙ ФОН + ТЕМЫ")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Universal Custom Background Banner for ANY Theme / Setup
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(KromaPalette.BentoCard)
                        .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                        .padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🖼 Свой фон в любое оформление",
                        color = KromaPalette.OriginCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Выберите любую картинку или обои из галереи — они применятся к превью тем, обоям рабочего стола и (по желанию) внутрь всех виджетов выбранного набора.",
                        color = KromaPalette.TextMuted,
                        fontSize = 11.5.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { bgPicker.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KromaPalette.OriginCyan,
                                contentColor = Color(0xFF08090C)
                            )
                        ) {
                            Text(
                                text = if (customThemeBgPath.isBlank()) "Выбрать свой фон" else "Заменить свой фон",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (customThemeBgPath.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    customThemeBgPath = ""
                                    WidgetRepository.setCustomThemeBg(context, "")
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Сброс", color = KromaPalette.TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Вставлять свой фон и внутрь виджетов набора",
                            color = KromaPalette.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = injectBgIntoWidgets,
                            onCheckedChange = { injectBgIntoWidgets = it }
                        )
                    }
                }
            }

            items(PresetCatalog.themePacks, key = { it.id }) { pack ->
                val transformedWidgets = remember(pack, customThemeBgPath, injectBgIntoWidgets) {
                    if (customThemeBgPath.isNotBlank() && injectBgIntoWidgets) {
                        pack.widgets.map { w ->
                            w.copy(
                                bgMode = BgMode.PHOTO,
                                photoPath = customThemeBgPath,
                                bgDimming = 0.22f
                            )
                        }
                    } else {
                        pack.widgets
                    }
                }

                ThemePackCard(
                    pack = pack,
                    previewWidgets = transformedWidgets,
                    customBackdropPath = customThemeBgPath,
                    onPickCustomBg = { bgPicker.launch("image/*") },
                    onApplyWallpaper = {
                        runCatching {
                            val bmp = if (customThemeBgPath.isNotBlank() && File(customThemeBgPath).exists()) {
                                BitmapFactory.decodeFile(customThemeBgPath)
                            } else {
                                WidgetCanvasRenderer.renderThemeWallpaper(
                                    artworkId = pack.wallpaperArtworkId,
                                    accentHex = pack.accentHex
                                )
                            }
                            if (bmp != null) {
                                WallpaperManager.getInstance(context).setBitmap(bmp)
                                Toast.makeText(context, "Обои оформления установлены на рабочий стол!", Toast.LENGTH_SHORT).show()
                            }
                        }.onFailure {
                            Toast.makeText(context, "Не удалось установить обои: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSavePackWidgets = {
                        transformedWidgets.forEach { w ->
                            WidgetRepository.upsertSavedWidget(context, w)
                        }
                        onThemeSaved()
                        Toast.makeText(
                            context,
                            "Виджеты темы «${pack.title}» сохранены в «Мои виджеты»!",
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
    previewWidgets: List<WidgetConfig>,
    customBackdropPath: String,
    onPickCustomBg: () -> Unit,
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

        val heroWidget = previewWidgets.first()
        Box(modifier = Modifier.clickable { onSelectWidget(heroWidget) }) {
            WidgetLivePreview(
                config = heroWidget,
                showOriginBackdrop = true,
                backdropPhotoPath = customBackdropPath,
                maxPreviewHeight = 155.dp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onPickCustomBg,
                modifier = Modifier.weight(0.9f),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text("🖼 Свой фон", color = KromaPalette.OriginCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onApplyWallpaper,
                modifier = Modifier.weight(0.95f),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Text("Обои экрана", color = KromaPalette.TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onSavePackWidgets,
                modifier = Modifier.weight(1.15f),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF090A0E)
                )
            ) {
                Text("Взять (${previewWidgets.size})", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
