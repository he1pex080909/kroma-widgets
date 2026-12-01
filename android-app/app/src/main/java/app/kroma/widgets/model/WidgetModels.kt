package app.kroma.widgets.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class WidgetCategory(val titleRu: String, val badge: String) {
    ORIGIN("OriginOS 7", "ORIGIN"),
    CLOCK("Часы", "TIME"),
    XPANEL("X-Panel", "SYS"),
    CALENDAR("Календарь", "CAL"),
    WEATHER("Погода", "WTHR"),
    PHOTO("Фото", "IMG"),
    COUNTDOWN("Отсчёт", "DAYS"),
    QUOTE("Цитаты и Заметки", "NOTE")
}

enum class WidgetSize(val titleRu: String, val gridLabel: String, val aspect: Float) {
    PILL("Atomic Капсула", "2×1", 2.18f),
    SMALL("Маленький", "2×2", 1.0f),
    MEDIUM("Средний", "4×2", 2.12f),
    LARGE("Большой", "4×4", 1.0f)
}

enum class BgMode(val titleRu: String) {
    LIQUID_GLASS("Liquid Glass"),
    SOLID("Цвет"),
    GRADIENT("Градиент"),
    PATTERN("Текстура"),
    PHOTO("Фото")
}

enum class WidgetFont(val titleRu: String) {
    MODERN_SANS("Modern Sans"),
    TECH_MONO("Tech Mono"),
    EDITORIAL_SERIF("Editorial Serif"),
    GEOMETRIC_BOLD("Geometric Bold"),
    CONDENSED("Condensed"),
    ROUNDED("Soft Rounded"),
    DOT_MATRIX("Dot Matrix"),
    SCRIPT("Hand Script")
}

enum class WidgetAlign(val titleRu: String) {
    LEFT("Слева"),
    CENTER("По центру"),
    RIGHT("Справа")
}

enum class ClockLayout(val titleRu: String) {
    STACKED_LEFT("Слева 2 яруса"),
    STACKED_RIGHT("Справа 2 яруса"),
    STACKED_CENTER("Центр 2 яруса"),
    CORNER_SPLIT("По углам"),
    TOP_INLINE("Сверху в ряд"),
    BOTTOM_INLINE("Снизу в ряд")
}

enum class CardStyle(val titleRu: String) {
    ORIGIN_SPECULAR("OriginOS Блик"),
    BENTO_HAIRLINE("Bento Рамка"),
    FLAT("Плоский"),
    NEON_GLOW("Неон Свечение"),
    INNER_FRAME("Двойной Контур")
}

data class WidgetConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Bento Виджет",
    val category: WidgetCategory = WidgetCategory.CLOCK,
    val templateStyle: String = "digital_bento",
    val size: WidgetSize = WidgetSize.MEDIUM,

    // Background
    val bgMode: BgMode = BgMode.SOLID,
    val bgColorHex: String = "#12141C",
    val bgColor2Hex: String = "#1E2436",
    val gradientAngle: Int = 135,
    val patternId: String = "bento_grid",
    val photoPath: String = "",
    val photoArtworkId: String = "tokyo_night",
    val bgOpacity: Float = 1.0f,
    val bgDimming: Float = 0.2f,

    // Typography & Colors
    val fontFamily: WidgetFont = WidgetFont.MODERN_SANS,
    val fontScale: Float = 1.0f,
    val isBold: Boolean = true,
    val isUppercase: Boolean = false,
    val textAlign: WidgetAlign = WidgetAlign.LEFT,
    val textShadow: Boolean = false,
    val textColorHex: String = "#F4F5F8",
    val subtextColorHex: String = "#8A90A2",
    val accentColorHex: String = "#D4FF33",

    // Geometry & Frame (28dp matches OriginOS 7 Atomic Squircle)
    val cornerRadiusDp: Float = 28f,
    val borderWidthDp: Float = 1.4f,
    val borderColorHex: String = "#282D3E",
    val cardStyle: CardStyle = CardStyle.ORIGIN_SPECULAR,
    val paddingScale: Float = 1.0f,

    // Content Options
    val clockLayout: ClockLayout = ClockLayout.STACKED_LEFT,
    val clockItalic: Boolean = true,
    val duoMinuteOpacity: Float = 0.48f,
    val stickerPath: String = "",
    val sideDecorId: String = "frost_orbs",
    val use24Hour: Boolean = true,
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val mondayFirst: Boolean = true,
    val weatherCity: String = "Москва",
    val weatherTempC: Int = -4,
    val weatherCondition: String = "SNOW",
    val useCelsius: Boolean = true,
    val eventTitle: String = "Новый год",
    val eventDateIso: String = "2027-01-01",
    val countUpMode: Boolean = false,
    val photoCaption: String = "ORIGIN // LIGHT & SHADOW",
    val showDateStamp: Boolean = true,
    val quoteText: String = "Простота — это высшая степень продуманности каждой детали.",
    val quoteAuthor: String = "KROMA · ORIGIN STUDIO",
    val checklistItems: List<String> = listOf(
        "1|Активировать профиль OriginOS 7",
        "1|Применить Liquid Glass блики",
        "0|Закрепить Atomic Капсулу 2×1",
        "0|Настроить X-Panel 4×2"
    ),
    val showDeviceInfo: Boolean = true
) {
    fun toJson(): JSONObject {
        val obj = JSONObject()
        obj.put("id", id)
        obj.put("name", name)
        obj.put("category", category.name)
        obj.put("templateStyle", templateStyle)
        obj.put("size", size.name)
        obj.put("bgMode", bgMode.name)
        obj.put("bgColorHex", bgColorHex)
        obj.put("bgColor2Hex", bgColor2Hex)
        obj.put("gradientAngle", gradientAngle)
        obj.put("patternId", patternId)
        obj.put("photoPath", photoPath)
        obj.put("photoArtworkId", photoArtworkId)
        obj.put("bgOpacity", bgOpacity.toDouble())
        obj.put("bgDimming", bgDimming.toDouble())
        obj.put("fontFamily", fontFamily.name)
        obj.put("fontScale", fontScale.toDouble())
        obj.put("isBold", isBold)
        obj.put("isUppercase", isUppercase)
        obj.put("textAlign", textAlign.name)
        obj.put("textShadow", textShadow)
        obj.put("textColorHex", textColorHex)
        obj.put("subtextColorHex", subtextColorHex)
        obj.put("accentColorHex", accentColorHex)
        obj.put("cornerRadiusDp", cornerRadiusDp.toDouble())
        obj.put("borderWidthDp", borderWidthDp.toDouble())
        obj.put("borderColorHex", borderColorHex)
        obj.put("cardStyle", cardStyle.name)
        obj.put("paddingScale", paddingScale.toDouble())
        obj.put("clockLayout", clockLayout.name)
        obj.put("clockItalic", clockItalic)
        obj.put("duoMinuteOpacity", duoMinuteOpacity.toDouble())
        obj.put("stickerPath", stickerPath)
        obj.put("sideDecorId", sideDecorId)
        obj.put("use24Hour", use24Hour)
        obj.put("showSeconds", showSeconds)
        obj.put("showDate", showDate)
        obj.put("mondayFirst", mondayFirst)
        obj.put("weatherCity", weatherCity)
        obj.put("weatherTempC", weatherTempC)
        obj.put("weatherCondition", weatherCondition)
        obj.put("useCelsius", useCelsius)
        obj.put("eventTitle", eventTitle)
        obj.put("eventDateIso", eventDateIso)
        obj.put("countUpMode", countUpMode)
        obj.put("photoCaption", photoCaption)
        obj.put("showDateStamp", showDateStamp)
        obj.put("quoteText", quoteText)
        obj.put("quoteAuthor", quoteAuthor)
        val arr = JSONArray()
        checklistItems.forEach { arr.put(it) }
        obj.put("checklistItems", arr)
        obj.put("showDeviceInfo", showDeviceInfo)
        return obj
    }

    companion object {
        fun fromJson(obj: JSONObject): WidgetConfig {
            val items = mutableListOf<String>()
            val arr = obj.optJSONArray("checklistItems")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    items.add(arr.optString(i))
                }
            } else {
                items.addAll(
                    listOf(
                        "1|Активировать профиль OriginOS 7",
                        "0|Настроить X-Panel 4×2"
                    )
                )
            }
            return WidgetConfig(
                id = obj.optString("id", UUID.randomUUID().toString()),
                name = obj.optString("name", "Bento Виджет"),
                category = runCatching { WidgetCategory.valueOf(obj.optString("category", "CLOCK")) }.getOrDefault(WidgetCategory.CLOCK),
                templateStyle = obj.optString("templateStyle", "digital_bento"),
                size = runCatching { WidgetSize.valueOf(obj.optString("size", "MEDIUM")) }.getOrDefault(WidgetSize.MEDIUM),
                bgMode = runCatching { BgMode.valueOf(obj.optString("bgMode", "SOLID")) }.getOrDefault(BgMode.SOLID),
                bgColorHex = obj.optString("bgColorHex", "#12141C"),
                bgColor2Hex = obj.optString("bgColor2Hex", "#1E2436"),
                gradientAngle = obj.optInt("gradientAngle", 135),
                patternId = obj.optString("patternId", "bento_grid"),
                photoPath = obj.optString("photoPath", ""),
                photoArtworkId = obj.optString("photoArtworkId", "tokyo_night"),
                bgOpacity = obj.optDouble("bgOpacity", 1.0).toFloat(),
                bgDimming = obj.optDouble("bgDimming", 0.2).toFloat(),
                fontFamily = runCatching { WidgetFont.valueOf(obj.optString("fontFamily", "MODERN_SANS")) }.getOrDefault(WidgetFont.MODERN_SANS),
                fontScale = obj.optDouble("fontScale", 1.0).toFloat(),
                isBold = obj.optBoolean("isBold", true),
                isUppercase = obj.optBoolean("isUppercase", false),
                textAlign = runCatching { WidgetAlign.valueOf(obj.optString("textAlign", "LEFT")) }.getOrDefault(WidgetAlign.LEFT),
                textShadow = obj.optBoolean("textShadow", false),
                textColorHex = obj.optString("textColorHex", "#F4F5F8"),
                subtextColorHex = obj.optString("subtextColorHex", "#8A90A2"),
                accentColorHex = obj.optString("accentColorHex", "#D4FF33"),
                cornerRadiusDp = obj.optDouble("cornerRadiusDp", 28.0).toFloat(),
                borderWidthDp = obj.optDouble("borderWidthDp", 1.4).toFloat(),
                borderColorHex = obj.optString("borderColorHex", "#282D3E"),
                cardStyle = runCatching { CardStyle.valueOf(obj.optString("cardStyle", "ORIGIN_SPECULAR")) }.getOrDefault(CardStyle.ORIGIN_SPECULAR),
                paddingScale = obj.optDouble("paddingScale", 1.0).toFloat(),
                clockLayout = runCatching { ClockLayout.valueOf(obj.optString("clockLayout", "STACKED_LEFT")) }.getOrDefault(ClockLayout.STACKED_LEFT),
                clockItalic = obj.optBoolean("clockItalic", true),
                duoMinuteOpacity = obj.optDouble("duoMinuteOpacity", 0.48).toFloat(),
                stickerPath = obj.optString("stickerPath", ""),
                sideDecorId = obj.optString("sideDecorId", "frost_orbs"),
                use24Hour = obj.optBoolean("use24Hour", true),
                showSeconds = obj.optBoolean("showSeconds", false),
                showDate = obj.optBoolean("showDate", true),
                mondayFirst = obj.optBoolean("mondayFirst", true),
                weatherCity = obj.optString("weatherCity", "Москва"),
                weatherTempC = obj.optInt("weatherTempC", -4),
                weatherCondition = obj.optString("weatherCondition", "SNOW"),
                useCelsius = obj.optBoolean("useCelsius", true),
                eventTitle = obj.optString("eventTitle", "Новый год"),
                eventDateIso = obj.optString("eventDateIso", "2027-01-01"),
                countUpMode = obj.optBoolean("countUpMode", false),
                photoCaption = obj.optString("photoCaption", "ORIGIN // LIGHT & SHADOW"),
                showDateStamp = obj.optBoolean("showDateStamp", true),
                quoteText = obj.optString("quoteText", "Простота — это высшая степень продуманности каждой детали."),
                quoteAuthor = obj.optString("quoteAuthor", "KROMA · ORIGIN STUDIO"),
                checklistItems = items,
                showDeviceInfo = obj.optBoolean("showDeviceInfo", true)
            )
        }
    }
}

data class ThemePack(
    val id: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String,
    val wallpaperArtworkId: String,
    val widgets: List<WidgetConfig>
)
