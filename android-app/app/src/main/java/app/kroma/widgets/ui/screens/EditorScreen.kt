package app.kroma.widgets.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.*
import app.kroma.widgets.renderer.WidgetCanvasRenderer
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.theme.KromaPalette
import app.kroma.widgets.widget.WidgetUpdateHelper

@Composable
fun EditorScreen(
    initialConfig: WidgetConfig,
    configureAppWidgetId: Int? = null,
    onClose: () -> Unit,
    onSavedAndBound: (WidgetConfig) -> Unit
) {
    val context = LocalContext.current
    var cfg by remember(initialConfig.id) { mutableStateOf(initialConfig) }
    var activeTab by remember { mutableIntStateOf(0) }
    var showBackdrop by remember { mutableStateOf(true) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val savedPath = WidgetRepository.importGalleryPhoto(context, uri)
            if (savedPath != null) {
                cfg = cfg.copy(bgMode = BgMode.PHOTO, photoPath = savedPath)
                Toast.makeText(context, "Фото загружено в виджет", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val stickerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val savedPath = WidgetRepository.importStickerPng(context, uri)
            if (savedPath != null) {
                cfg = cfg.copy(templateStyle = "stacked_duo_clock", stickerPath = savedPath)
                Toast.makeText(context, "Стикер / персонаж добавлен сбоку от часов", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Editor Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "← Назад",
                color = KromaPalette.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )

            Text(
                text = "КОНСТРУКТОР KROMA",
                color = KromaPalette.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(KromaPalette.BentoElevated)
                    .clickable { showBackdrop = !showBackdrop }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (showBackdrop) "Фон: Вкл" else "Фон: Выкл",
                    color = KromaPalette.OriginCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Sticky Live Preview + Size Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            WidgetLivePreview(
                config = cfg,
                showOriginBackdrop = showBackdrop,
                maxPreviewHeight = 175.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Widget Sizes including OriginOS 7 Atomic Pill 2x1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WidgetSize.entries.forEach { sz ->
                    val sel = cfg.size == sz
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) KromaPalette.VoltAccent else KromaPalette.BentoCard)
                            .border(1.dp, if (sel) KromaPalette.VoltAccent else KromaPalette.BentoBorder, RoundedCornerShape(12.dp))
                            .clickable { cfg = cfg.copy(size = sz) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${sz.gridLabel} ${if (sz == WidgetSize.PILL) "Atomic" else ""}".trim(),
                            color = if (sel) Color(0xFF090A0E) else KromaPalette.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 Customizer Tabs
        val tabs = listOf("Фон", "Шрифт и Цвет", "Рамка · OS7", "Данные")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(KromaPalette.BentoCard)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, t ->
                val active = activeTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) KromaPalette.BentoElevated else Color.Transparent)
                        .clickable { activeTab = idx }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = t,
                        color = if (active) KromaPalette.VoltAccent else KromaPalette.TextMuted,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Scrollable Customization Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                0 -> BackgroundTabContent(
                    cfg = cfg,
                    onChange = { cfg = it },
                    onPickGalleryPhoto = { photoPicker.launch("image/*") }
                )
                1 -> TypographyColorTabContent(
                    cfg = cfg,
                    onChange = { cfg = it },
                    onPickSideSticker = { stickerPicker.launch("image/*") }
                )
                2 -> FrameOriginTabContent(cfg = cfg, onChange = { cfg = it })
                3 -> DataContentTab(
                    cfg = cfg,
                    onChange = { cfg = it },
                    onPickSideSticker = { stickerPicker.launch("image/*") }
                )
            }
        }

        // Bottom Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KromaPalette.BentoCard)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val saved = WidgetRepository.upsertSavedWidget(context, cfg)
                    WidgetUpdateHelper.refreshAllActiveWidgets(context)
                    Toast.makeText(context, "Сохранено в «Мои виджеты»", Toast.LENGTH_SHORT).show()
                    onSavedAndBound(saved)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Сохранить", color = KromaPalette.TextPrimary, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val saved = WidgetRepository.upsertSavedWidget(context, cfg)
                    if (configureAppWidgetId != null) {
                        onSavedAndBound(saved)
                    } else {
                        val pinned = WidgetUpdateHelper.requestPinToHomeScreen(context, saved)
                        WidgetUpdateHelper.refreshAllActiveWidgets(context)
                        if (!pinned) {
                            Toast.makeText(
                                context,
                                "Сохранено! Добавьте виджет Kroma через меню виджетов OriginOS",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        onSavedAndBound(saved)
                    }
                },
                modifier = Modifier.weight(1.3f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KromaPalette.VoltAccent,
                    contentColor = Color(0xFF090A0E)
                )
            ) {
                Text(
                    text = if (configureAppWidgetId != null) "Применить к виджету" else "На рабочий стол",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun BackgroundTabContent(
    cfg: WidgetConfig,
    onChange: (WidgetConfig) -> Unit,
    onPickGalleryPhoto: () -> Unit
) {
    // Universal Custom Background block available in ANY widget template or style!
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KromaPalette.OriginCyan.copy(alpha = 0.11f))
            .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🖼 Свой фон в это оформление",
            color = KromaPalette.OriginCyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = if (cfg.photoPath.isNotBlank())
                "Активен ваш пользовательский фон (работает и в режиме Фото, и под слоем Liquid Glass)."
            else
                "Загрузите любое фото или обои из галереи в этот виджет в 1 касание.",
            color = KromaPalette.TextMuted,
            fontSize = 11.sp
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onPickGalleryPhoto,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KromaPalette.OriginCyan,
                    contentColor = Color(0xFF08090C)
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (cfg.photoPath.isBlank()) "Выбрать свой фон из галереи" else "Заменить свой фон",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            if (cfg.photoPath.isNotBlank()) {
                OutlinedButton(
                    onClick = { onChange(cfg.copy(photoPath = "", bgMode = BgMode.LIQUID_GLASS)) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Убрать", color = KromaPalette.TextPrimary, fontSize = 12.sp)
                }
            }
        }
        if (cfg.photoPath.isNotBlank() || cfg.bgMode == BgMode.PHOTO) {
            EditorSectionTitle("Затемнение фона под текстом: ${(cfg.bgDimming * 100).toInt()}%")
            Slider(
                value = cfg.bgDimming,
                onValueChange = { onChange(cfg.copy(bgDimming = it)) },
                valueRange = 0f..0.75f
            )
        }
    }

    EditorSectionTitle("Режим поверхности (включая Liquid Glass поверх вашего фона)")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BgMode.entries.forEach { mode ->
            SelectPill(
                label = mode.titleRu,
                selected = cfg.bgMode == mode,
                onClick = { onChange(cfg.copy(bgMode = mode)) }
            )
        }
    }

    EditorSectionTitle("Встроенные арт-фоны (если не выбран свой файл)")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PresetCatalog.artworkOptions.forEach { (artId, title) ->
            SelectPill(
                label = title,
                selected = cfg.photoPath.isBlank() && cfg.bgMode == BgMode.PHOTO && cfg.photoArtworkId == artId,
                onClick = { onChange(cfg.copy(bgMode = BgMode.PHOTO, photoPath = "", photoArtworkId = artId)) }
            )
        }
    }

    if (cfg.bgMode == BgMode.PATTERN) {
        EditorSectionTitle("Bento Текстура")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PresetCatalog.patternOptions.forEach { (patId, title) ->
                SelectPill(
                    label = title,
                    selected = cfg.patternId == patId,
                    onClick = { onChange(cfg.copy(patternId = patId)) }
                )
            }
        }
    }

    EditorSectionTitle("Основной цвет фона")
    ColorSwatchRow(
        selectedHex = cfg.bgColorHex,
        onSelect = { onChange(cfg.copy(bgColorHex = it)) }
    )

    if (cfg.bgMode == BgMode.GRADIENT || cfg.bgMode == BgMode.LIQUID_GLASS) {
        EditorSectionTitle("Второй цвет градиента / преломления")
        ColorSwatchRow(
            selectedHex = cfg.bgColor2Hex,
            onSelect = { onChange(cfg.copy(bgColor2Hex = it)) }
        )

        EditorSectionTitle("Угол градиента: ${cfg.gradientAngle}°")
        Slider(
            value = cfg.gradientAngle.toFloat(),
            onValueChange = { onChange(cfg.copy(gradientAngle = it.toInt())) },
            valueRange = 0f..315f
        )
    }

    EditorSectionTitle("Непрозрачность фона: ${(cfg.bgOpacity * 100).toInt()}%")
    Slider(
        value = cfg.bgOpacity,
        onValueChange = { onChange(cfg.copy(bgOpacity = it)) },
        valueRange = 0.20f..1.0f
    )
}

@Composable
private fun TypographyColorTabContent(
    cfg: WidgetConfig,
    onChange: (WidgetConfig) -> Unit,
    onPickSideSticker: () -> Unit
) {
    if (cfg.category == WidgetCategory.CLOCK || cfg.category == WidgetCategory.ORIGIN || cfg.templateStyle == "stacked_duo_clock") {
        EditorSectionTitle("Расположение двухъярусных часов (6 позиций)")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockLayout.entries.forEach { layout ->
                val isSel = cfg.templateStyle == "stacked_duo_clock" && cfg.clockLayout == layout
                SelectPill(
                    label = layout.titleRu,
                    selected = isSel,
                    onClick = {
                        onChange(
                            cfg.copy(
                                templateStyle = "stacked_duo_clock",
                                clockLayout = layout
                            )
                        )
                    }
                )
            }
        }

        if (cfg.templateStyle == "stacked_duo_clock") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectPill("Курсивный наклон", cfg.clockItalic) {
                    onChange(cfg.copy(clockItalic = !cfg.clockItalic))
                }
                SelectPill("Дата на часах", cfg.showDate) {
                    onChange(cfg.copy(showDate = !cfg.showDate))
                }
            }

            EditorSectionTitle("Прозрачность минут (дуотон-эффект): ${(cfg.duoMinuteOpacity * 100).toInt()}%")
            Slider(
                value = cfg.duoMinuteOpacity,
                onValueChange = { onChange(cfg.copy(duoMinuteOpacity = it)) },
                valueRange = 0.25f..1.0f
            )

            EditorSectionTitle("Персонаж / Декор в свободной зоне")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PresetCatalog.sideDecorOptions.forEach { (decorId, label) ->
                    SelectPill(
                        label = label,
                        selected = cfg.stickerPath.isBlank() && cfg.sideDecorId == decorId,
                        onClick = { onChange(cfg.copy(stickerPath = "", sideDecorId = decorId)) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPickSideSticker,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KromaPalette.OriginCyan,
                        contentColor = Color(0xFF08090C)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Загрузить PNG / Стикер сбоку", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (cfg.stickerPath.isNotBlank()) {
                    OutlinedButton(
                        onClick = { onChange(cfg.copy(stickerPath = "")) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Сброс", color = KromaPalette.TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    EditorSectionTitle("Готовые цветовые палитры")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PresetCatalog.palettes.forEach { pal ->
            SelectPill(
                label = pal.name,
                selected = cfg.accentColorHex.equals(pal.accent, ignoreCase = true) &&
                    cfg.bgColorHex.equals(pal.bg1, ignoreCase = true),
                onClick = {
                    onChange(
                        cfg.copy(
                            bgColorHex = pal.bg1,
                            bgColor2Hex = pal.bg2,
                            textColorHex = pal.text,
                            subtextColorHex = pal.sub,
                            accentColorHex = pal.accent,
                            borderColorHex = pal.border
                        )
                    )
                }
            )
        }
    }

    EditorSectionTitle("Шрифт виджета")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WidgetFont.entries.forEach { f ->
            SelectPill(
                label = f.titleRu,
                selected = cfg.fontFamily == f,
                onClick = { onChange(cfg.copy(fontFamily = f)) }
            )
        }
    }

    EditorSectionTitle("Масштаб шрифта: ${String.format("%.2fx", cfg.fontScale)}")
    Slider(
        value = cfg.fontScale,
        onValueChange = { onChange(cfg.copy(fontScale = it)) },
        valueRange = 0.75f..1.30f
    )

    EditorSectionTitle("Выравнивание и стиль текста")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WidgetAlign.entries.forEach { al ->
            SelectPill(
                label = al.titleRu,
                selected = cfg.textAlign == al,
                onClick = { onChange(cfg.copy(textAlign = al)) }
            )
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectPill("Жирный", cfg.isBold) { onChange(cfg.copy(isBold = !cfg.isBold)) }
        SelectPill("ЗАГЛАВНЫЕ", cfg.isUppercase) { onChange(cfg.copy(isUppercase = !cfg.isUppercase)) }
        SelectPill("Тень текста", cfg.textShadow) { onChange(cfg.copy(textShadow = !cfg.textShadow)) }
    }

    EditorSectionTitle("Акцентный цвет (кольца, стрелки, выделение)")
    ColorSwatchRow(
        selectedHex = cfg.accentColorHex,
        onSelect = { onChange(cfg.copy(accentColorHex = it)) }
    )

    EditorSectionTitle("Основной цвет текста")
    ColorSwatchRow(
        selectedHex = cfg.textColorHex,
        onSelect = { onChange(cfg.copy(textColorHex = it)) }
    )
}

@Composable
private fun FrameOriginTabContent(
    cfg: WidgetConfig,
    onChange: (WidgetConfig) -> Unit
) {
    // 1-Tap OriginOS 7 Preset Button
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(KromaPalette.OriginCyan.copy(alpha = 0.14f))
            .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable {
                onChange(
                    cfg.copy(
                        bgMode = BgMode.LIQUID_GLASS,
                        cardStyle = CardStyle.ORIGIN_SPECULAR,
                        cornerRadiusDp = 28f,
                        bgOpacity = 0.86f
                    )
                )
            }
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = "✦ Применить стандарт OriginOS 7 в 1 касание",
                color = KromaPalette.OriginCyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Устанавливает скругление Atomic Squircle 28dp, поверхность Liquid Glass и двойной световой блик рамки.",
                color = KromaPalette.TextMuted,
                fontSize = 11.sp
            )
        }
    }

    EditorSectionTitle("Стиль рамки и глубины")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CardStyle.entries.forEach { st ->
            SelectPill(
                label = st.titleRu,
                selected = cfg.cardStyle == st,
                onClick = { onChange(cfg.copy(cardStyle = st)) }
            )
        }
    }

    EditorSectionTitle("Радиус углов: ${cfg.cornerRadiusDp.toInt()} dp")
    Slider(
        value = cfg.cornerRadiusDp,
        onValueChange = { onChange(cfg.copy(cornerRadiusDp = it)) },
        valueRange = 0f..44f
    )

    EditorSectionTitle("Толщина обводки: ${String.format("%.1f", cfg.borderWidthDp)} dp")
    Slider(
        value = cfg.borderWidthDp,
        onValueChange = { onChange(cfg.copy(borderWidthDp = it)) },
        valueRange = 0f..5f
    )

    EditorSectionTitle("Цвет рамки")
    ColorSwatchRow(
        selectedHex = cfg.borderColorHex,
        onSelect = { onChange(cfg.copy(borderColorHex = it)) }
    )

    EditorSectionTitle("Внутренний отступ: ${String.format("%.2fx", cfg.paddingScale)}")
    Slider(
        value = cfg.paddingScale,
        onValueChange = { onChange(cfg.copy(paddingScale = it)) },
        valueRange = 0.70f..1.30f
    )
}

@Composable
private fun DataContentTab(
    cfg: WidgetConfig,
    onChange: (WidgetConfig) -> Unit,
    onPickSideSticker: () -> Unit
) {
    EditorSectionTitle("Название вашего виджета")
    OutlinedTextField(
        value = cfg.name,
        onValueChange = { onChange(cfg.copy(name = it)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    EditorSectionTitle("Шаблон внутри категории")
    val allStyles = listOf(
        "pure_backdrop" to "Чистый Фон (без текста)",
        "stacked_duo_clock" to "Дуотон Часы (2 яруса)",
        "clock_word_ru" to "Словесные Часы",
        "clock_orbital_rings" to "Орбитальные Кольца",
        "origin_liquid_clock" to "Origin Liquid Часы",
        "origin_music_vinyl" to "Origin Винил Плеер",
        "origin_zen_sphere" to "Origin Сфера Фокус",
        "atomic_capsule" to "Atomic Капсула",
        "origin_vibe_badge" to "Origin Стикер",
        "digital_bento" to "Bento Цифровые",
        "flip_retro" to "Flip Механика",
        "analog_swiss" to "Аналоговые",
        "dot_matrix" to "Dot Matrix",
        "xpanel_command" to "X-Panel Центр",
        "xpanel_equalizer" to "X-Panel LED Спектр",
        "battery_ecosystem" to "Экосистема 4 Заряда",
        "frosted_ring_status" to "Кольцо Стекло + Дата",
        "battery_radial" to "Заряд Кольцо",
        "calendar_month" to "Календарь Месяц",
        "calendar_card" to "Дата + Неделя",
        "calendar_agenda" to "Расписание Таймлайн",
        "calendar_year_dots" to "Матрица 365 Точек",
        "weather_forecast" to "Метео Прогноз",
        "weather_sun_arc" to "Солнечная Дуга",
        "weather_duo_giant" to "Погода Дуотон",
        "photo_polaroid" to "Polaroid Рамка",
        "photo_film_strip" to "Киноплёнка 35mm",
        "photo_vinyl_sleeve" to "Винил Обложка",
        "photo_frame" to "Арт-Рамка",
        "countdown_event" to "Обратный Отсчёт",
        "countdown_ring" to "Кольцо Отсчёта",
        "countdown_board" to "Табло Дни:Часы:Мин",
        "quote_editorial" to "Цитата",
        "quote_terminal" to "Окно Terminal",
        "quote_habit_week" to "Трекер Привычек",
        "notes_checklist" to "Чек-лист"
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        allStyles.forEach { (stId, label) ->
            SelectPill(
                label = label,
                selected = cfg.templateStyle == stId,
                onClick = { onChange(cfg.copy(templateStyle = stId)) }
            )
        }
    }

    if (cfg.templateStyle == "stacked_duo_clock") {
        EditorSectionTitle("Позиция часов внутри виджета")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ClockLayout.entries.forEach { layout ->
                SelectPill(
                    label = layout.titleRu,
                    selected = cfg.clockLayout == layout,
                    onClick = { onChange(cfg.copy(clockLayout = layout)) }
                )
            }
        }
        Button(
            onClick = onPickSideSticker,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KromaPalette.OriginCyan,
                contentColor = Color(0xFF08090C)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Выбрать стикер / персонажа (PNG/Фото) сбоку", fontWeight = FontWeight.Bold)
        }
    }

    // Time & Calendar switches
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SelectPill("Формат 24ч", cfg.use24Hour) { onChange(cfg.copy(use24Hour = !cfg.use24Hour)) }
        SelectPill("Секунды", cfg.showSeconds) { onChange(cfg.copy(showSeconds = !cfg.showSeconds)) }
        SelectPill("Показ даты", cfg.showDate) { onChange(cfg.copy(showDate = !cfg.showDate)) }
        SelectPill("Неделя с ПН", cfg.mondayFirst) { onChange(cfg.copy(mondayFirst = !cfg.mondayFirst)) }
    }

    // Weather controls
    if (cfg.templateStyle.startsWith("weather")) {
        EditorSectionTitle("Город и Погода")
        OutlinedTextField(
            value = cfg.weatherCity,
            onValueChange = { onChange(cfg.copy(weatherCity = it)) },
            label = { Text("Город") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        EditorSectionTitle("Температура: ${cfg.weatherTempC}°C")
        Slider(
            value = cfg.weatherTempC.toFloat(),
            onValueChange = { onChange(cfg.copy(weatherTempC = it.toInt())) },
            valueRange = -35f..42f
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "SUNNY" to "Ясно",
                "PARTLY_CLOUDY" to "Облачно",
                "SNOW" to "Снег",
                "RAIN" to "Дождь",
                "STORM" to "Гроза"
            ).forEach { (cond, lbl) ->
                SelectPill(lbl, cfg.weatherCondition == cond) {
                    onChange(cfg.copy(weatherCondition = cond))
                }
            }
            SelectPill(if (cfg.useCelsius) "Ед: °C" else "Ед: °F", true) {
                onChange(cfg.copy(useCelsius = !cfg.useCelsius))
            }
        }
    }

    // Countdown controls
    if (cfg.templateStyle.startsWith("countdown")) {
        EditorSectionTitle("Событие и Дата (ГГГГ-ММ-ДД)")
        OutlinedTextField(
            value = cfg.eventTitle,
            onValueChange = { onChange(cfg.copy(eventTitle = it)) },
            label = { Text("Название события") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cfg.eventDateIso,
            onValueChange = { onChange(cfg.copy(eventDateIso = it)) },
            label = { Text("Дата (например 2027-01-01)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SelectPill(
            label = if (cfg.countUpMode) "Режим: Счётчик дней после" else "Режим: Обратный отсчёт до",
            selected = cfg.countUpMode,
            onClick = { onChange(cfg.copy(countUpMode = !cfg.countUpMode)) }
        )
    }

    // Photo Polaroid controls
    if (cfg.templateStyle.startsWith("photo")) {
        EditorSectionTitle("Подпись Polaroid / Рамки")
        OutlinedTextField(
            value = cfg.photoCaption,
            onValueChange = { onChange(cfg.copy(photoCaption = it)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SelectPill("Штамп даты плёнки", cfg.showDateStamp) {
            onChange(cfg.copy(showDateStamp = !cfg.showDateStamp))
        }
    }

    // Quote / Vibe / Music / Habit controls
    if (cfg.templateStyle.startsWith("quote") ||
        cfg.templateStyle == "origin_vibe_badge" ||
        cfg.templateStyle == "origin_music_vinyl" ||
        cfg.templateStyle == "origin_zen_sphere"
    ) {
        EditorSectionTitle("Текст цитаты / стикера")
        OutlinedTextField(
            value = cfg.quoteText,
            onValueChange = { onChange(cfg.copy(quoteText = it)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cfg.quoteAuthor,
            onValueChange = { onChange(cfg.copy(quoteAuthor = it)) },
            label = { Text("Автор / Тег") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditorSectionTitle(text: String) {
    Text(
        text = text,
        color = KromaPalette.TextMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
}

@Composable
private fun SelectPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) KromaPalette.VoltAccent else KromaPalette.BentoCard)
            .border(1.dp, if (selected) KromaPalette.VoltAccent else KromaPalette.BentoBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF090A0E) else KromaPalette.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ColorSwatchRow(selectedHex: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PresetCatalog.colorSwatches.forEach { hex ->
            val col = Color(WidgetCanvasRenderer.parseColorSafe(hex))
            val isSel = selectedHex.equals(hex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(col)
                    .border(
                        width = if (isSel) 3.dp else 1.dp,
                        color = if (isSel) KromaPalette.VoltAccent else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}
