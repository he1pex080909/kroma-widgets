package app.kroma.widgets.ui.screens

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.renderer.IconPackPreset
import app.kroma.widgets.renderer.IconPackRenderer
import app.kroma.widgets.renderer.IconShapeStyle
import app.kroma.widgets.renderer.IconVisualMode
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.theme.KromaPalette
import java.io.File

@Composable
fun IconsStudioScreen() {
    val context = LocalContext.current

    var icons by remember { mutableStateOf(IconPackRenderer.defaultIcons) }
    var selectedIconId by remember { mutableStateOf(icons.first().id) }
    var activePackId by remember { mutableStateOf("lawnicons_mono") }

    var uniformMode by remember { mutableStateOf(true) }
    var globalMode by remember { mutableStateOf(IconVisualMode.TINTED) }
    var globalHue by remember { mutableFloatStateOf(220f) }
    var globalSat by remember { mutableFloatStateOf(0.04f) }
    var globalVal by remember { mutableFloatStateOf(0.96f) }
    var shapeStyle by remember { mutableStateOf(IconShapeStyle.ORIGIN_OS7) }
    var dotIndicator by remember { mutableStateOf(false) }
    var largeHideLabels by remember { mutableStateOf(false) }

    var previewWallpaperPath by remember { mutableStateOf(WidgetRepository.getCustomThemeBg(context)) }

    val selectedItem = icons.firstOrNull { it.id == selectedIconId } ?: icons.first()

    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val saved = WidgetRepository.importGalleryPhoto(context, uri)
            if (saved != null) {
                previewWallpaperPath = saved
                WidgetRepository.setCustomThemeBg(context, saved)
            }
        }
    }

    val iconBgPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val saved = WidgetRepository.importGalleryPhoto(context, uri)
            if (saved != null) {
                icons = icons.map { ic ->
                    if (uniformMode || ic.id == selectedIconId) ic.copy(customBgPath = saved) else ic
                }
                Toast.makeText(context, "Свой фон применён к иконкам!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun applyIconPack(pack: IconPackPreset) {
        activePackId = pack.id
        uniformMode = pack.uniform
        globalMode = pack.mode
        shapeStyle = pack.shape
        globalHue = pack.hue
        globalSat = pack.sat
        globalVal = pack.value
        dotIndicator = pack.dotIndicator
    }

    fun updateActiveStyle(
        newMode: IconVisualMode? = null,
        newHue: Float? = null,
        newSat: Float? = null,
        newVal: Float? = null
    ) {
        activePackId = "custom"
        if (uniformMode) {
            if (newMode != null) globalMode = newMode
            if (newHue != null) globalHue = newHue
            if (newSat != null) globalSat = newSat
            if (newVal != null) globalVal = newVal
        } else {
            icons = icons.map { ic ->
                if (ic.id == selectedIconId) {
                    ic.copy(
                        overrideMode = newMode ?: ic.overrideMode ?: globalMode,
                        overrideHue = newHue ?: ic.overrideHue ?: globalHue,
                        overrideSat = newSat ?: ic.overrideSat ?: globalSat,
                        overrideVal = newVal ?: ic.overrideVal ?: globalVal
                    )
                } else ic
            }
        }
    }

    val activeMode = if (uniformMode) globalMode else (selectedItem.overrideMode ?: globalMode)
    val activeHue = if (uniformMode) globalHue else (selectedItem.overrideHue ?: globalHue)
    val activeSat = if (uniformMode) globalSat else (selectedItem.overrideSat ?: globalSat)
    val activeVal = if (uniformMode) globalVal else (selectedItem.overrideVal ?: globalVal)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "ПАКИ И ПЕРЕКРАС ИКОНОК")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Curated Icon Packs Row (Lawnicons, Arcticons, Whicons, Delta, N-Thing, Porcelain, Titanium)
            SectionCap("ГОТОВЫЕ ПАКИ ИКОНОК (В 1 КАСАНИЕ)")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconPackRenderer.curatedPacks.forEach { pack ->
                    val selected = activePackId == pack.id
                    Column(
                        modifier = Modifier
                            .width(172.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) KromaPalette.VoltAccent.copy(alpha = 0.14f)
                                else KromaPalette.BentoCard
                            )
                            .border(
                                1.dp,
                                if (selected) KromaPalette.VoltAccent else KromaPalette.BentoBorder,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { applyIconPack(pack) }
                            .padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pack.title,
                                color = KromaPalette.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pack.badge,
                                color = if (selected) KromaPalette.VoltAccent else KromaPalette.TextMuted,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Text(
                            text = pack.subtitle,
                            color = KromaPalette.TextMuted,
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 13.sp
                        )
                    }
                }
            }

            // Live Home Screen Icon Grid Preview
            val bgBmp = remember(previewWallpaperPath) {
                if (previewWallpaperPath.isNotBlank() && File(previewWallpaperPath).exists()) {
                    runCatching { BitmapFactory.decodeFile(previewWallpaperPath)?.asImageBitmap() }.getOrNull()
                } else null
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF282B33), Color(0xFF181A20), Color(0xFF0E1014))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            ) {
                if (bgBmp != null) {
                    Image(
                        bitmap = bgBmp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.22f)))
                }

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val rows = icons.take(12).chunked(4)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowItems.forEach { item ->
                                val isSel = item.id == selectedIconId
                                val bmp = remember(item, globalMode, globalHue, globalSat, globalVal, shapeStyle, uniformMode, dotIndicator) {
                                    IconPackRenderer.renderIconBitmap(
                                        context = context,
                                        item = item,
                                        globalMode = globalMode,
                                        globalHue = globalHue,
                                        globalSat = globalSat,
                                        globalVal = globalVal,
                                        shapeStyle = shapeStyle,
                                        uniformMode = uniformMode,
                                        dotIndicator = dotIndicator,
                                        sizePx = 192
                                    ).asImageBitmap()
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(68.dp)
                                        .clickable { selectedIconId = item.id }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (largeHideLabels) 60.dp else 54.dp)
                                            .then(
                                                if (isSel) Modifier.border(
                                                    2.dp,
                                                    KromaPalette.VoltAccent,
                                                    RoundedCornerShape(16.dp)
                                                ) else Modifier
                                            )
                                            .padding(if (isSel) 2.dp else 0.dp)
                                    ) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = item.label,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    if (!largeHideLabels) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.label,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Uniform vs Per-Icon Multi-Style Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KromaPalette.BentoCard)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    true to "Одинаковый стиль (все)",
                    false to "Разные стили (по одной)"
                ).forEach { (isUni, title) ->
                    val active = uniformMode == isUni
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) KromaPalette.VoltAccent else Color.Transparent)
                            .clickable { uniformMode = isUni }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (active) Color(0xFF08090D) else KromaPalette.TextMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (!uniformMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(KromaPalette.OriginCyan.copy(alpha = 0.12f))
                        .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Выбрана: ${selectedItem.label}",
                            color = KromaPalette.TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Тапните любую иконку выше для отдельного стиля",
                            color = KromaPalette.TextMuted,
                            fontSize = 10.5.sp
                        )
                    }
                    TextButton(
                        onClick = {
                            val modes = IconVisualMode.entries
                            icons = icons.mapIndexed { idx, ic ->
                                ic.copy(
                                    overrideMode = modes[idx % modes.size],
                                    overrideHue = (idx * 37f) % 360f,
                                    overrideSat = if (idx % 3 == 0) 0.06f else 0.55f,
                                    overrideVal = 0.96f
                                )
                            }
                            activePackId = "custom"
                        }
                    ) {
                        Text("Авто-микс", color = KromaPalette.OriginCyan, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
                    }
                }
            }

            // 7 Icon Visual Modes
            SectionCap("РЕЖИМ ПЕРЕКРАСА И ПОВЕРХНОСТИ")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconVisualMode.entries.forEach { m ->
                    val sel = activeMode == m
                    FilterChip(
                        selected = sel,
                        onClick = { updateActiveStyle(newMode = m) },
                        label = { Text(m.titleRu, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            // Hue, Saturation & Brightness Sliders + Monochrome / Matte Swatches
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(KromaPalette.BentoCard)
                    .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val previewTint = Color(IconPackRenderer.hsvToColor(activeHue, activeSat, activeVal))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Оттенок (Hue): ${activeHue.toInt()}°",
                        color = KromaPalette.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(previewTint)
                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFF3B30),
                                    Color(0xFFFFCC00),
                                    Color(0xFF34C759),
                                    Color(0xFF32ADE6),
                                    Color(0xFF5856D6),
                                    Color(0xFFFF2D55),
                                    Color(0xFFFF3B30)
                                )
                            )
                        )
                )
                Slider(
                    value = activeHue,
                    onValueChange = { updateActiveStyle(newHue = it) },
                    valueRange = 0f..360f
                )

                Text(
                    text = "Насыщенность (0% = чистый монохром): ${(activeSat * 100).toInt()}%",
                    color = KromaPalette.TextMuted,
                    fontSize = 11.5.sp
                )
                Slider(
                    value = activeSat,
                    onValueChange = { updateActiveStyle(newSat = it) },
                    valueRange = 0f..1f
                )

                Text(
                    text = "Яркость: ${(activeVal * 100).toInt()}%",
                    color = KromaPalette.TextMuted,
                    fontSize = 11.5.sp
                )
                Slider(
                    value = activeVal,
                    onValueChange = { updateActiveStyle(newVal = it) },
                    valueRange = 0.16f..1f
                )

                // Quick Monochrome + Matte Swatches
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("Чистый Белый", 0f, 0.0f),
                        Triple("Серебро Моно", 220f, 0.06f),
                        Triple("Тёплый Камень", 35f, 0.14f),
                        Triple("Матовый Шалфей", 145f, 0.28f),
                        Triple("Северный Туман", 210f, 0.26f),
                        Triple("Volt", 74f, 0.85f),
                        Triple("Оранж", 14f, 0.82f)
                    ).forEach { (name, h, s) ->
                        OutlinedButton(
                            onClick = { updateActiveStyle(newHue = h, newSat = s, newVal = 0.96f) },
                            shape = RoundedCornerShape(99.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(name, fontSize = 11.sp, color = KromaPalette.TextPrimary)
                        }
                    }
                }
            }

            // Shape, Labels & Custom Background
            SectionCap("ФОРМА, БЕЗ ПОДЛОЖКИ И СВОЙ ФОН")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconShapeStyle.entries.forEach { st ->
                    FilterChip(
                        selected = shapeStyle == st,
                        onClick = { shapeStyle = st },
                        label = { Text(st.titleRu, fontSize = 11.5.sp) }
                    )
                }
                FilterChip(
                    selected = largeHideLabels,
                    onClick = { largeHideLabels = !largeHideLabels },
                    label = { Text("Крупные (без текста)", fontSize = 11.5.sp) }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { wallpaperPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🖼 Свой фон экрана", fontSize = 11.5.sp, color = KromaPalette.TextPrimary)
                }
                OutlinedButton(
                    onClick = { iconBgPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🎨 Фон внутрь иконок", fontSize = 11.5.sp, color = KromaPalette.OriginCyan)
                }
            }

            // Scan installed apps on user's Android phone
            OutlinedButton(
                onClick = {
                    val installed = IconPackRenderer.queryInstalledApps(context, limit = 16)
                    if (installed.isNotEmpty()) {
                        icons = installed
                        selectedIconId = installed.first().id
                        Toast.makeText(context, "Загружено ${installed.size} установленных приложений!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Показаны встроенные приложения", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("📱 Подгрузить установленные приложения с телефона", fontSize = 12.sp, color = KromaPalette.TextPrimary)
            }

            // Pin Recolored Shortcut to OriginOS 7 Home Screen
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        val bmp = IconPackRenderer.renderIconBitmap(
                            context = context,
                            item = selectedItem,
                            globalMode = globalMode,
                            globalHue = globalHue,
                            globalSat = globalSat,
                            globalVal = globalVal,
                            shapeStyle = shapeStyle,
                            uniformMode = uniformMode,
                            dotIndicator = dotIndicator,
                            sizePx = 256
                        )
                        val ok = IconPackRenderer.pinShortcutToLauncher(context, selectedItem, bmp, largeHideLabels)
                        Toast.makeText(
                            context,
                            if (ok) "Ярлык «${selectedItem.label}» отправлен на рабочий стол!"
                            else "Лаунчер не подтвердил закрепление ярлыка",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KromaPalette.VoltAccent,
                        contentColor = Color(0xFF090A0E)
                    )
                ) {
                    Text("Добавить «${selectedItem.label}» на экран", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionCap(text: String) {
    Text(
        text = text,
        color = KromaPalette.TextMuted,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp
    )
}
