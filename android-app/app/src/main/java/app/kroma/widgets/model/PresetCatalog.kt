package app.kroma.widgets.model

object PresetCatalog {

    val colorSwatches = listOf(
        "#090A0F", "#12141C", "#1B1F2C", "#272C3F",
        "#F4F5F8", "#E5E7EB", "#D4FF33", "#FF5A36",
        "#38BDF8", "#60A5FA", "#A855F7", "#EC4899",
        "#10B981", "#F59E0B", "#EF4444", "#14B8A6"
    )

    data class PalettePreset(
        val name: String,
        val bg1: String,
        val bg2: String,
        val text: String,
        val sub: String,
        val accent: String,
        val border: String
    )

    val palettes = listOf(
        PalettePreset("Frosted Bokeh", "#7A808E", "#525866", "#FFFFFF", "#E2E8F0", "#FFFFFF", "#C8D0DE"),
        PalettePreset("Origin Liquid", "#121624", "#1E293B", "#F8FAFC", "#94A3B8", "#38BDF8", "#334155"),
        PalettePreset("Obsidian Volt", "#101218", "#1A1E2B", "#F4F5F8", "#8A90A2", "#D4FF33", "#262B3C"),
        PalettePreset("International Orange", "#0E0E11", "#1B1618", "#F8FAFC", "#9CA3AF", "#FF5A36", "#2E2322"),
        PalettePreset("Nothing Mono", "#09090B", "#18181B", "#FAFAFA", "#A1A1AA", "#EF4444", "#27272A"),
        PalettePreset("Titanium Light", "#F3F4F6", "#E5E7EB", "#111827", "#6B7280", "#FF5A36", "#D1D5DB"),
        PalettePreset("Matcha Studio", "#0F1713", "#1A2921", "#ECFDF5", "#86EFAC", "#34D399", "#23392E"),
        PalettePreset("Ultraviolet", "#130D21", "#261742", "#F5F3FF", "#C4B5FD", "#C084FC", "#3B2463"),
        PalettePreset("Sunset Dune", "#1F1215", "#3B1C22", "#FFF1F2", "#FDA4AF", "#FB923C", "#4C242B")
    )

    val sideDecorOptions = listOf(
        "none" to "Чисто (без декора)",
        "frost_orbs" to "Снежное Боке",
        "holiday_buddy" to "Персонаж · Праздник",
        "winter_crystal" to "Ледяная Сфера",
        "neon_prism" to "Кибер Призма"
    )

    val patternOptions = listOf(
        "bento_grid" to "Bento Сетка",
        "dot_matrix" to "Точечная Матрица",
        "topo_lines" to "Топо-линии",
        "carbon_weave" to "Карбон Диагональ",
        "aurora_glow" to "Аврора Сферы",
        "cyber_circuit" to "Техно Контур"
    )

    val artworkOptions = listOf(
        "frosted_bokeh" to "Морозное Боке",
        "orbital_eclipse" to "Origin Затмение",
        "tokyo_night" to "Неон Токио",
        "desert_monolith" to "Монолит Дюны",
        "nordic_mist" to "Жидкое Стекло",
        "matcha_garden" to "Дзен Геометрия",
        "neon_grid" to "Синтвейв Сетка"
    )

    val templates: List<WidgetConfig> = listOf(
        // 0. ORIGIN OS 7 SIGNATURE ATOMIC WIDGETS
        WidgetConfig(
            id = "preset_origin_liquid_clock",
            name = "OriginOS 7 · Liquid Часы",
            category = WidgetCategory.ORIGIN,
            templateStyle = "origin_liquid_clock",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#141A29",
            bgColor2Hex = "#1E293B",
            bgOpacity = 0.86f,
            accentColorHex = "#38BDF8",
            textColorHex = "#F8FAFC",
            subtextColorHex = "#94A3B8",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD
        ),
        WidgetConfig(
            id = "preset_origin_atomic_pill",
            name = "Atomic Капсула 2×1",
            category = WidgetCategory.ORIGIN,
            templateStyle = "atomic_capsule",
            size = WidgetSize.PILL,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#111522",
            bgColor2Hex = "#1D2438",
            bgOpacity = 0.90f,
            accentColorHex = "#D4FF33",
            cornerRadiusDp = 38f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.MODERN_SANS
        ),
        WidgetConfig(
            id = "preset_origin_vibe",
            name = "Origin Text Vibe · Стикер",
            category = WidgetCategory.ORIGIN,
            templateStyle = "origin_vibe_badge",
            size = WidgetSize.SMALL,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#161326",
            bgColor2Hex = "#2A1F47",
            bgOpacity = 0.88f,
            accentColorHex = "#D4FF33",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            quoteText = "FLOW STATE",
            quoteAuthor = "ORIGIN 7"
        ),

        // 1. CLOCK TEMPLATES (INCLUDING STACKED DUOTONE MULTI-POSITION LAYOUTS)
        WidgetConfig(
            id = "preset_clock_stacked_left",
            name = "Дуотон Часы · Слева",
            category = WidgetCategory.CLOCK,
            templateStyle = "stacked_duo_clock",
            size = WidgetSize.MEDIUM,
            clockLayout = ClockLayout.STACKED_LEFT,
            clockItalic = true,
            duoMinuteOpacity = 0.48f,
            sideDecorId = "holiday_buddy",
            bgMode = BgMode.PHOTO,
            photoArtworkId = "frosted_bokeh",
            bgDimming = 0.04f,
            bgColorHex = "#7A808E",
            bgColor2Hex = "#525866",
            textColorHex = "#FFFFFF",
            subtextColorHex = "#E2E8F0",
            accentColorHex = "#FFFFFF",
            borderColorHex = "#D8DEE9",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD,
            showDate = false
        ),
        WidgetConfig(
            id = "preset_clock_stacked_right",
            name = "Дуотон Часы · Справа",
            category = WidgetCategory.CLOCK,
            templateStyle = "stacked_duo_clock",
            size = WidgetSize.MEDIUM,
            clockLayout = ClockLayout.STACKED_RIGHT,
            clockItalic = true,
            duoMinuteOpacity = 0.48f,
            sideDecorId = "holiday_buddy",
            bgMode = BgMode.PHOTO,
            photoArtworkId = "frosted_bokeh",
            bgDimming = 0.04f,
            bgColorHex = "#7A808E",
            bgColor2Hex = "#525866",
            textColorHex = "#FFFFFF",
            subtextColorHex = "#E2E8F0",
            accentColorHex = "#FFFFFF",
            borderColorHex = "#D8DEE9",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD,
            showDate = false
        ),
        WidgetConfig(
            id = "preset_clock_stacked_center",
            name = "Дуотон Часы · По центру",
            category = WidgetCategory.CLOCK,
            templateStyle = "stacked_duo_clock",
            size = WidgetSize.SMALL,
            clockLayout = ClockLayout.STACKED_CENTER,
            clockItalic = true,
            duoMinuteOpacity = 0.45f,
            sideDecorId = "none",
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#141A29",
            bgColor2Hex = "#24324D",
            bgOpacity = 0.86f,
            textColorHex = "#FFFFFF",
            subtextColorHex = "#CBD5E1",
            accentColorHex = "#38BDF8",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD,
            showDate = true
        ),
        WidgetConfig(
            id = "preset_clock_corner_split",
            name = "Часы Каскад · По углам",
            category = WidgetCategory.CLOCK,
            templateStyle = "stacked_duo_clock",
            size = WidgetSize.MEDIUM,
            clockLayout = ClockLayout.CORNER_SPLIT,
            clockItalic = true,
            duoMinuteOpacity = 0.50f,
            sideDecorId = "neon_prism",
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#10131C",
            bgColor2Hex = "#1E2436",
            bgOpacity = 0.90f,
            textColorHex = "#F8FAFC",
            subtextColorHex = "#94A3B8",
            accentColorHex = "#D4FF33",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD,
            showDate = true
        ),
        WidgetConfig(
            id = "preset_clock_bottom_banner",
            name = "Баннер · Часы Снизу/Сверху",
            category = WidgetCategory.CLOCK,
            templateStyle = "stacked_duo_clock",
            size = WidgetSize.MEDIUM,
            clockLayout = ClockLayout.BOTTOM_INLINE,
            clockItalic = true,
            duoMinuteOpacity = 0.52f,
            sideDecorId = "frost_orbs",
            bgMode = BgMode.PHOTO,
            photoArtworkId = "tokyo_night",
            bgDimming = 0.18f,
            textColorHex = "#FFFFFF",
            subtextColorHex = "#E2E8F0",
            accentColorHex = "#38BDF8",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.GEOMETRIC_BOLD,
            showDate = true
        ),
        WidgetConfig(
            id = "preset_clock_bento",
            name = "Bento Цифровые",
            category = WidgetCategory.CLOCK,
            templateStyle = "digital_bento",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.SOLID,
            bgColorHex = "#11131A",
            accentColorHex = "#D4FF33",
            borderColorHex = "#262A38",
            cardStyle = CardStyle.BENTO_HAIRLINE,
            fontFamily = WidgetFont.GEOMETRIC_BOLD
        ),
        WidgetConfig(
            id = "preset_clock_flip",
            name = "Механический Flip",
            category = WidgetCategory.CLOCK,
            templateStyle = "flip_retro",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.SOLID,
            bgColorHex = "#0B0C10",
            accentColorHex = "#FF5A36",
            borderColorHex = "#222532",
            cardStyle = CardStyle.BENTO_HAIRLINE,
            fontFamily = WidgetFont.CONDENSED,
            showSeconds = true
        ),
        WidgetConfig(
            id = "preset_clock_analog",
            name = "Швейцарский Хронограф",
            category = WidgetCategory.CLOCK,
            templateStyle = "analog_swiss",
            size = WidgetSize.SMALL,
            bgMode = BgMode.GRADIENT,
            bgColorHex = "#12151E",
            bgColor2Hex = "#090A0F",
            accentColorHex = "#FF5A36",
            borderColorHex = "#2A2F42"
        ),
        WidgetConfig(
            id = "preset_clock_dot",
            name = "Dot-Matrix OS",
            category = WidgetCategory.CLOCK,
            templateStyle = "dot_matrix",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.PATTERN,
            patternId = "dot_matrix",
            bgColorHex = "#09090B",
            accentColorHex = "#EF4444",
            borderColorHex = "#27272A",
            fontFamily = WidgetFont.DOT_MATRIX,
            showSeconds = true
        ),

        // 2. X-PANEL & BATTERY TEMPLATES
        WidgetConfig(
            id = "preset_xpanel_command",
            name = "X-Panel Командный",
            category = WidgetCategory.XPANEL,
            templateStyle = "xpanel_command",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#101219",
            bgColor2Hex = "#1B2030",
            accentColorHex = "#D4FF33",
            borderColorHex = "#25293A",
            cardStyle = CardStyle.ORIGIN_SPECULAR,
            fontFamily = WidgetFont.TECH_MONO
        ),
        WidgetConfig(
            id = "preset_xpanel_large",
            name = "X-Panel Полный Центр",
            category = WidgetCategory.XPANEL,
            templateStyle = "xpanel_command",
            size = WidgetSize.LARGE,
            bgMode = BgMode.PATTERN,
            patternId = "bento_grid",
            bgColorHex = "#0D0F15",
            accentColorHex = "#38BDF8",
            borderColorHex = "#222A3D",
            fontFamily = WidgetFont.TECH_MONO
        ),
        WidgetConfig(
            id = "preset_battery_radial",
            name = "Заряд Кольцо Pro",
            category = WidgetCategory.XPANEL,
            templateStyle = "battery_radial",
            size = WidgetSize.SMALL,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#11141D",
            bgColor2Hex = "#19212E",
            accentColorHex = "#D4FF33",
            borderColorHex = "#273042"
        ),
        WidgetConfig(
            id = "preset_frosted_ring_date",
            name = "Кольцо Стекло + Дата",
            category = WidgetCategory.XPANEL,
            templateStyle = "frosted_ring_status",
            size = WidgetSize.SMALL,
            bgMode = BgMode.PHOTO,
            photoArtworkId = "frosted_bokeh",
            bgDimming = 0.04f,
            bgColorHex = "#7A808E",
            bgColor2Hex = "#525866",
            textColorHex = "#FFFFFF",
            subtextColorHex = "#F1F5F9",
            accentColorHex = "#FFFFFF",
            borderColorHex = "#D8DEE9",
            cornerRadiusDp = 28f,
            cardStyle = CardStyle.ORIGIN_SPECULAR
        ),

        // 3. CALENDAR TEMPLATES
        WidgetConfig(
            id = "preset_calendar_month",
            name = "Сетка Месяца Bento",
            category = WidgetCategory.CALENDAR,
            templateStyle = "calendar_month",
            size = WidgetSize.LARGE,
            bgMode = BgMode.SOLID,
            bgColorHex = "#11131B",
            accentColorHex = "#FF5A36",
            borderColorHex = "#262B3C",
            fontFamily = WidgetFont.MODERN_SANS
        ),
        WidgetConfig(
            id = "preset_calendar_card",
            name = "Дата + Полоса Недели",
            category = WidgetCategory.CALENDAR,
            templateStyle = "calendar_card",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.GRADIENT,
            bgColorHex = "#141722",
            bgColor2Hex = "#0C0E14",
            accentColorHex = "#D4FF33",
            borderColorHex = "#282E42"
        ),
        WidgetConfig(
            id = "preset_calendar_mini",
            name = "Календарь Плитка",
            category = WidgetCategory.CALENDAR,
            templateStyle = "calendar_card",
            size = WidgetSize.SMALL,
            bgMode = BgMode.SOLID,
            bgColorHex = "#F4F5F8",
            textColorHex = "#0F1117",
            subtextColorHex = "#64748B",
            accentColorHex = "#FF5A36",
            borderColorHex = "#E2E8F0"
        ),

        // 4. WEATHER TEMPLATES
        WidgetConfig(
            id = "preset_weather_forecast",
            name = "Метео Станция Liquid",
            category = WidgetCategory.WEATHER,
            templateStyle = "weather_forecast",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.LIQUID_GLASS,
            bgColorHex = "#0D1526",
            bgColor2Hex = "#172542",
            accentColorHex = "#38BDF8",
            textColorHex = "#F0F9FF",
            subtextColorHex = "#93C5FD",
            borderColorHex = "#1E3A5F",
            weatherCity = "Москва",
            weatherTempC = -3,
            weatherCondition = "SNOW"
        ),
        WidgetConfig(
            id = "preset_weather_minimal",
            name = "Погода + Часы",
            category = WidgetCategory.WEATHER,
            templateStyle = "weather_minimal",
            size = WidgetSize.SMALL,
            bgMode = BgMode.SOLID,
            bgColorHex = "#12141C",
            accentColorHex = "#F59E0B",
            weatherCity = "Санкт-Петербург",
            weatherTempC = -1,
            weatherCondition = "PARTLY_CLOUDY"
        ),

        // 5. PHOTO & POLAROID TEMPLATES
        WidgetConfig(
            id = "preset_photo_polaroid",
            name = "Polaroid Darkroom",
            category = WidgetCategory.PHOTO,
            templateStyle = "photo_polaroid",
            size = WidgetSize.LARGE,
            bgMode = BgMode.SOLID,
            bgColorHex = "#161821",
            textColorHex = "#F4F5F8",
            subtextColorHex = "#8A90A2",
            accentColorHex = "#FF5A36",
            borderColorHex = "#2A2E3F",
            photoArtworkId = "tokyo_night",
            photoCaption = "TOKYO // SHIBUYA 02:14",
            fontFamily = WidgetFont.TECH_MONO
        ),
        WidgetConfig(
            id = "preset_photo_polaroid_light",
            name = "Polaroid Классика",
            category = WidgetCategory.PHOTO,
            templateStyle = "photo_polaroid",
            size = WidgetSize.SMALL,
            bgMode = BgMode.SOLID,
            bgColorHex = "#F5F4F0",
            textColorHex = "#18181B",
            subtextColorHex = "#71717A",
            accentColorHex = "#FF5A36",
            borderColorHex = "#E4E4E7",
            photoArtworkId = "desert_monolith",
            photoCaption = "DUNE EXPEDITION",
            fontFamily = WidgetFont.SCRIPT
        ),
        WidgetConfig(
            id = "preset_photo_frame",
            name = "Арт-Рамка + Капсула",
            category = WidgetCategory.PHOTO,
            templateStyle = "photo_frame",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.PHOTO,
            photoArtworkId = "orbital_eclipse",
            accentColorHex = "#D4FF33",
            borderColorHex = "#2D3246",
            photoCaption = "ORIGIN STUDIO"
        ),

        // 6. COUNTDOWN TEMPLATES
        WidgetConfig(
            id = "preset_countdown_event",
            name = "Таймер События Pro",
            category = WidgetCategory.COUNTDOWN,
            templateStyle = "countdown_event",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.PATTERN,
            patternId = "carbon_weave",
            bgColorHex = "#11131A",
            accentColorHex = "#D4FF33",
            borderColorHex = "#272C3F",
            eventTitle = "Новый 2027 Год",
            eventDateIso = "2027-01-01"
        ),
        WidgetConfig(
            id = "preset_countdown_small",
            name = "Дни До Отпуска",
            category = WidgetCategory.COUNTDOWN,
            templateStyle = "countdown_event",
            size = WidgetSize.SMALL,
            bgMode = BgMode.GRADIENT,
            bgColorHex = "#1D1322",
            bgColor2Hex = "#311828",
            accentColorHex = "#FB923C",
            borderColorHex = "#462336",
            eventTitle = "Поездка в Токио",
            eventDateIso = "2027-04-15"
        ),

        // 7. QUOTE & CHECKLIST TEMPLATES
        WidgetConfig(
            id = "preset_quote_editorial",
            name = "Цитата Редакции",
            category = WidgetCategory.QUOTE,
            templateStyle = "quote_editorial",
            size = WidgetSize.MEDIUM,
            bgMode = BgMode.SOLID,
            bgColorHex = "#101218",
            accentColorHex = "#D4FF33",
            borderColorHex = "#242838",
            fontFamily = WidgetFont.EDITORIAL_SERIF,
            quoteText = "Детали — это не просто детали. Они и создают дизайн.",
            quoteAuthor = "ЧАРЛЬЗ ИМЗ"
        ),
        WidgetConfig(
            id = "preset_notes_checklist",
            name = "Фокус Чек-лист Bento",
            category = WidgetCategory.QUOTE,
            templateStyle = "notes_checklist",
            size = WidgetSize.LARGE,
            bgMode = BgMode.SOLID,
            bgColorHex = "#11131B",
            accentColorHex = "#10B981",
            borderColorHex = "#242938",
            fontFamily = WidgetFont.MODERN_SANS
        )
    )

    private fun byId(id: String): WidgetConfig =
        templates.firstOrNull { it.id == id } ?: templates.first()

    val themePacks: List<ThemePack> = listOf(
        ThemePack(
            id = "theme_frosted_bokeh",
            title = "Frosted Bokeh · Стекло",
            subtitle = "Двухъярусные наклонные часы 17/37 (слева и справа) + кольцо заряда на морозном стекле",
            tag = "GLASS DUO",
            primaryHex = "#6E7482",
            secondaryHex = "#4D5361",
            accentHex = "#FFFFFF",
            wallpaperArtworkId = "frosted_bokeh",
            widgets = listOf(
                byId("preset_clock_stacked_left").copy(id = "tfb_1", name = "Дуотон Часы · Слева"),
                byId("preset_frosted_ring_date").copy(id = "tfb_2", name = "Кольцо Стекло + Дата"),
                byId("preset_clock_stacked_right").copy(id = "tfb_3", name = "Дуотон Часы · Справа")
            )
        ),
        ThemePack(
            id = "theme_origin_os7_liquid",
            title = "OriginOS 7 · Liquid Shadow",
            subtitle = "Стеклянное преломление Light & Shadow, радиус 28dp и Atomic-капсула",
            tag = "ORIGIN OS 7",
            primaryHex = "#0D1322",
            secondaryHex = "#1B2845",
            accentHex = "#38BDF8",
            wallpaperArtworkId = "nordic_mist",
            widgets = listOf(
                byId("preset_origin_liquid_clock").copy(id = "to7_1", name = "Origin Liquid Часы"),
                byId("preset_origin_atomic_pill").copy(id = "to7_2", name = "Atomic Капсула 2×1"),
                byId("preset_xpanel_command").copy(id = "to7_3", name = "Origin X-Panel", accentColorHex = "#38BDF8")
            )
        ),
        ThemePack(
            id = "theme_obsidian_volt",
            title = "Obsidian Volt Bento",
            subtitle = "Фирменный тёмный Bento-сетап с контрастным лаймовым акцентом",
            tag = "BENTO PRO",
            primaryHex = "#0D0F15",
            secondaryHex = "#181C28",
            accentHex = "#D4FF33",
            wallpaperArtworkId = "orbital_eclipse",
            widgets = listOf(
                byId("preset_clock_bento").copy(id = "tv_1", name = "Volt Часы"),
                byId("preset_xpanel_command").copy(id = "tv_2", name = "Volt X-Panel"),
                byId("preset_calendar_card").copy(id = "tv_3", name = "Volt Календарь")
            )
        ),
        ThemePack(
            id = "theme_nothing_dot",
            title = "Dot-Matrix Mono",
            subtitle = "Индустриальная монохромная эстетика с красным индикатором",
            tag = "MONOCHROME",
            primaryHex = "#09090B",
            secondaryHex = "#18181B",
            accentHex = "#EF4444",
            wallpaperArtworkId = "tokyo_night",
            widgets = listOf(
                byId("preset_clock_dot").copy(id = "tn_1", name = "Dot Часы"),
                byId("preset_battery_radial").copy(id = "tn_2", name = "Dot Заряд", accentColorHex = "#EF4444", bgColorHex = "#09090B", bgColor2Hex = "#18181B"),
                byId("preset_countdown_event").copy(id = "tn_3", name = "Dot Отсчёт", accentColorHex = "#EF4444", bgColorHex = "#09090B")
            )
        ),
        ThemePack(
            id = "theme_dune_orange",
            title = "Dune Monolith",
            subtitle = "Тёплый графит с инженерным оранжевым акцентом",
            tag = "INDUSTRIAL",
            primaryHex = "#121010",
            secondaryHex = "#241C1A",
            accentHex = "#FF5A36",
            wallpaperArtworkId = "desert_monolith",
            widgets = listOf(
                byId("preset_clock_flip").copy(id = "td_1", name = "Dune Flip Часы"),
                byId("preset_calendar_month").copy(id = "td_2", name = "Dune Месяц"),
                byId("preset_photo_polaroid").copy(id = "td_3", name = "Dune Polaroid", photoArtworkId = "desert_monolith")
            )
        )
    )
}
