package app.kroma.widgets.renderer

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.*
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import java.io.File
import kotlin.math.*

enum class IconVisualMode(val titleRu: String) {
    TINTED("Монотон · Акцент"),
    DARK("Тёмный Графит"),
    LINE_ART("Тонкий Контур"),
    PASTEL_MATTE("Матовая Пастель"),
    FROSTED("Матовое Стекло"),
    LIGHT("Светлый Фарфор"),
    NEON("Неон Контур")
}

enum class IconShapeStyle(val titleRu: String, val cornerRatio: Float, val frameless: Boolean = false) {
    SMOOTH_SQUIRCLE("Плавный Squircle", 0.235f),
    ORIGIN_OS7("OriginOS 7", 0.285f),
    CIRCLE("Круглые", 0.50f),
    BENTO("Квадрат Bento", 0.15f),
    FRAMELESS("Без подложки", 0.24f, frameless = true)
}

data class IconPackPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val mode: IconVisualMode,
    val shape: IconShapeStyle,
    val hue: Float,
    val sat: Float,
    val value: Float,
    val uniform: Boolean = true,
    val dotIndicator: Boolean = false
)

data class AppIconItem(
    val id: String,
    val label: String,
    val glyphId: String,
    val brandHex: String,
    val pastelHex: String = "#94A3B8",
    val targetPackage: String = "",
    val fallbackAction: String = "",
    val overrideMode: IconVisualMode? = null,
    val overrideHue: Float? = null,
    val overrideSat: Float? = null,
    val overrideVal: Float? = null,
    val customBgPath: String = ""
)

object IconPackRenderer {

    val curatedPacks: List<IconPackPreset> = listOf(
        IconPackPreset(
            id = "lawnicons_mono",
            title = "Lawnicons Mono",
            subtitle = "Матовый графит и чёткие монохромные глифы",
            badge = "MONO",
            mode = IconVisualMode.TINTED,
            shape = IconShapeStyle.ORIGIN_OS7,
            hue = 220f,
            sat = 0.04f,
            value = 0.96f
        ),
        IconPackPreset(
            id = "arcticons_line",
            title = "Arcticons Line",
            subtitle = "Тонкий белый геометрический контур 1.5px",
            badge = "LINE",
            mode = IconVisualMode.LINE_ART,
            shape = IconShapeStyle.FRAMELESS,
            hue = 0f,
            sat = 0.0f,
            value = 1.0f
        ),
        IconPackPreset(
            id = "whicons_pure",
            title = "Whicons Pure",
            subtitle = "Белоснежные плоские значки на глубоком обсидиане",
            badge = "WHITE",
            mode = IconVisualMode.TINTED,
            shape = IconShapeStyle.SMOOTH_SQUIRCLE,
            hue = 0f,
            sat = 0.0f,
            value = 1.0f
        ),
        IconPackPreset(
            id = "delta_pastel",
            title = "Delta Matte Pastel",
            subtitle = "Приглушённые бархатные пастельные тона",
            badge = "MATTE",
            mode = IconVisualMode.PASTEL_MATTE,
            shape = IconShapeStyle.SMOOTH_SQUIRCLE,
            hue = 195f,
            sat = 0.34f,
            value = 0.90f
        ),
        IconPackPreset(
            id = "nthing_dot",
            title = "N-Thing Dot Mono",
            subtitle = "Угольный монохром с точечным индикатором",
            badge = "DOT",
            mode = IconVisualMode.LINE_ART,
            shape = IconShapeStyle.CIRCLE,
            hue = 0f,
            sat = 0.0f,
            value = 0.96f,
            dotIndicator = true
        ),
        IconPackPreset(
            id = "porcelain_ink",
            title = "Porcelain Ink",
            subtitle = "Светлый матовый фарфор и чёрные чернила",
            badge = "LIGHT",
            mode = IconVisualMode.LIGHT,
            shape = IconShapeStyle.SMOOTH_SQUIRCLE,
            hue = 220f,
            sat = 0.06f,
            value = 0.16f
        ),
        IconPackPreset(
            id = "titanium_frosted",
            title = "Titanium Frosted",
            subtitle = "Дымчатый матовый титан и полупрозрачное стекло",
            badge = "GLASS",
            mode = IconVisualMode.FROSTED,
            shape = IconShapeStyle.ORIGIN_OS7,
            hue = 210f,
            sat = 0.12f,
            value = 0.98f
        )
    )

    val defaultIcons: List<AppIconItem> = listOf(
        AppIconItem("ic_tg", "Telegram", "telegram", "#38BDF8", "#8AB8D0", "org.telegram.messenger"),
        AppIconItem("ic_yt", "YouTube", "youtube", "#EF4444", "#D98A8A", "com.google.android.youtube"),
        AppIconItem("ic_tt", "TikTok", "tiktok", "#EC4899", "#C792B8", "com.zhiliaoapp.musically"),
        AppIconItem("ic_vk", "VK", "vk", "#3B82F6", "#8BA6D6", "com.vkontakte.android"),
        AppIconItem("ic_wa", "WhatsApp", "whatsapp", "#22C55E", "#8CC4A1", "com.whatsapp"),
        AppIconItem("ic_music", "Музыка", "music", "#A855F7", "#B39AD6", "", Intent.ACTION_MAIN),
        AppIconItem("ic_ds", "Discord", "discord", "#818CF8", "#9AA2D9", "com.discord"),
        AppIconItem("ic_gh", "GitHub", "github", "#E2E8F0", "#B4BBC6", "com.github.android"),
        AppIconItem("ic_cam", "Камера", "camera", "#F59E0B", "#D6B482", "", MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
        AppIconItem("ic_gal", "Галерея", "gallery", "#10B981", "#8BC2B2", "", Intent.ACTION_MAIN),
        AppIconItem("ic_phone", "Телефон", "phone", "#22C55E", "#93C49B", "", Intent.ACTION_DIAL),
        AppIconItem("ic_msg", "Сообщения", "messages", "#38BDF8", "#8CB8CF", "", Intent.ACTION_MAIN),
        AppIconItem("ic_web", "Браузер", "browser", "#60A5FA", "#8FAFD9", "com.android.chrome", Intent.ACTION_VIEW),
        AppIconItem("ic_set", "Настройки", "settings", "#94A3B8", "#A5AEBC", "", Settings.ACTION_SETTINGS),
        AppIconItem("ic_map", "Карты", "maps", "#34D399", "#8FC4AC", "com.google.android.apps.maps"),
        AppIconItem("ic_pay", "Кошелёк", "wallet", "#D4FF33", "#C5CCA8", "")
    )

    fun hsvToColor(hue: Float, sat: Float, value: Float): Int {
        return Color.HSVToColor(
            floatArrayOf(
                hue.coerceIn(0f, 360f),
                sat.coerceIn(0f, 1f),
                value.coerceIn(0.12f, 1f)
            )
        )
    }

    fun renderIconBitmap(
        context: Context,
        item: AppIconItem,
        globalMode: IconVisualMode,
        globalHue: Float,
        globalSat: Float,
        globalVal: Float,
        shapeStyle: IconShapeStyle,
        uniformMode: Boolean,
        dotIndicator: Boolean = false,
        sizePx: Int = 256
    ): Bitmap {
        val s = sizePx.coerceIn(96, 512)
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val mode = if (!uniformMode && item.overrideMode != null) item.overrideMode else globalMode
        val hue = if (!uniformMode && item.overrideHue != null) item.overrideHue else globalHue
        val sat = if (!uniformMode && item.overrideSat != null) item.overrideSat else globalSat
        val v = if (!uniformMode && item.overrideVal != null) item.overrideVal else globalVal

        val tintColor = hsvToColor(hue, sat, v)
        val brandColor = WidgetCanvasRenderer.parseColorSafe(item.brandHex, tintColor)
        val pastelColor = WidgetCanvasRenderer.parseColorSafe(item.pastelHex, tintColor)

        val inset = s * 0.035f
        val rect = RectF(inset, inset, s - inset, s - inset)
        val radius = rect.width() * shapeStyle.cornerRatio
        val clip = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }

        val hasCustomBg = item.customBgPath.isNotBlank() && File(item.customBgPath).exists()

        if (!shapeStyle.frameless || hasCustomBg) {
            canvas.save()
            canvas.clipPath(clip)

            if (hasCustomBg) {
                WidgetCanvasRenderer.drawPhotoOrArtwork(canvas, rect, item.customBgPath, "matte_graphite", tintColor)
                canvas.drawRect(rect, Paint().apply { color = Color.argb(85, 0, 0, 0) })
            }

            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            when (mode) {
                IconVisualMode.TINTED -> {
                    val alphaMul = if (hasCustomBg) 0.62f else 1.0f
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.bottom,
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#22252D"), alphaMul),
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#101216"), alphaMul),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)

                    val tintGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            rect.centerX(), rect.top + rect.height() * 0.16f,
                            rect.width() * 0.85f,
                            WidgetCanvasRenderer.applyAlpha(tintColor, 0.18f),
                            Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(rect, tintGlow)
                }

                IconVisualMode.DARK -> {
                    val alphaMul = if (hasCustomBg) 0.65f else 1.0f
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.bottom,
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#1D2027"), alphaMul),
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#0E1015"), alphaMul),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)
                }

                IconVisualMode.LINE_ART -> {
                    val alphaMul = if (hasCustomBg) 0.58f else 1.0f
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.bottom,
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#15171C"), alphaMul),
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#0A0B0E"), alphaMul),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)
                }

                IconVisualMode.PASTEL_MATTE -> {
                    val base = if (uniformMode) pastelColor else tintColor
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#2A2E37"), if (hasCustomBg) 0.65f else 1f),
                        WidgetCanvasRenderer.applyAlpha(Color.parseColor("#1A1D24"), if (hasCustomBg) 0.65f else 1f),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)
                    canvas.drawRect(rect, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = WidgetCanvasRenderer.applyAlpha(base, 0.24f)
                    })
                }

                IconVisualMode.FROSTED -> {
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.right, rect.bottom,
                        Color.argb(if (hasCustomBg) 95 else 150, 255, 255, 255),
                        Color.argb(if (hasCustomBg) 55 else 90, 205, 212, 226),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)
                }

                IconVisualMode.LIGHT -> {
                    bgPaint.shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.bottom,
                        Color.argb(if (hasCustomBg) 205 else 255, 244, 243, 239),
                        Color.argb(if (hasCustomBg) 190 else 255, 226, 224, 217),
                        Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(rect, bgPaint)
                }

                IconVisualMode.NEON -> {
                    bgPaint.color = Color.argb(if (hasCustomBg) 150 else 235, 9, 11, 17)
                    canvas.drawRect(rect, bgPaint)
                }
            }
            canvas.restore()

            // Subtle border rim
            val borderColor = when (mode) {
                IconVisualMode.TINTED -> WidgetCanvasRenderer.applyAlpha(tintColor, 0.34f)
                IconVisualMode.DARK -> Color.argb(42, 255, 255, 255)
                IconVisualMode.LINE_ART -> Color.argb(52, 255, 255, 255)
                IconVisualMode.PASTEL_MATTE -> WidgetCanvasRenderer.applyAlpha(pastelColor, 0.42f)
                IconVisualMode.FROSTED -> Color.argb(175, 255, 255, 255)
                IconVisualMode.LIGHT -> Color.argb(48, 17, 18, 21)
                IconVisualMode.NEON -> tintColor
            }
            canvas.drawRoundRect(rect, radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (mode == IconVisualMode.NEON) s * 0.024f else s * 0.013f
                color = borderColor
            })
        }

        // Foreground glyph color
        val glyphColor = when (mode) {
            IconVisualMode.TINTED -> tintColor
            IconVisualMode.DARK -> if (uniformMode) brandColor else tintColor
            IconVisualMode.LINE_ART -> tintColor
            IconVisualMode.PASTEL_MATTE -> if (uniformMode) pastelColor else tintColor
            IconVisualMode.FROSTED -> Color.WHITE
            IconVisualMode.LIGHT -> if (v < 0.35f) tintColor else Color.parseColor("#141519")
            IconVisualMode.NEON -> tintColor
        }

        // Dot indicator for N-Thing Dot Mono pack
        if (dotIndicator) {
            canvas.drawCircle(
                rect.right - s * 0.16f,
                rect.top + s * 0.16f,
                s * 0.032f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EF4444") }
            )
        }

        // Installed app fallback
        if (item.glyphId == "installed_app" && item.targetPackage.isNotBlank()) {
            val appDrawable = runCatching { context.packageManager.getApplicationIcon(item.targetPackage) }.getOrNull()
            if (appDrawable != null) {
                val pad = (s * 0.22f).toInt()
                appDrawable.setBounds(pad, pad, s - pad, s - pad)
                val cm = ColorMatrix().apply { setSaturation(0f) }
                val rF = Color.red(glyphColor) / 255f
                val gF = Color.green(glyphColor) / 255f
                val bF = Color.blue(glyphColor) / 255f
                cm.postConcat(
                    ColorMatrix(
                        floatArrayOf(
                            rF, 0f, 0f, 0f, 0f,
                            0f, gF, 0f, 0f, 0f,
                            0f, 0f, bF, 0f, 0f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
                appDrawable.colorFilter = ColorMatrixColorFilter(cm)
                appDrawable.draw(canvas)
                return bmp
            }
        }

        val thinLine = (mode == IconVisualMode.LINE_ART)
        drawVectorGlyph(canvas, rect, item.glyphId, glyphColor, s, thinLine)
        return bmp
    }

    private fun drawVectorGlyph(
        canvas: Canvas,
        rect: RectF,
        glyphId: String,
        color: Int,
        s: Int,
        thinLine: Boolean
    ) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val r = rect.width() * 0.255f

        val strokeW = if (thinLine) s * 0.032f else s * 0.056f
        val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = if (thinLine) Paint.Style.STROKE else Paint.Style.FILL
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            this.color = color
        }
        val strokeP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            this.color = color
        }

        when (glyphId) {
            "telegram" -> {
                val path = Path().apply {
                    moveTo(cx - r * 0.95f, cy + r * 0.04f)
                    lineTo(cx + r * 0.92f, cy - r * 0.78f)
                    lineTo(cx + r * 0.34f, cy + r * 0.88f)
                    lineTo(cx - r * 0.12f, cy + r * 0.30f)
                    close()
                }
                canvas.drawPath(path, fillP)
            }
            "youtube" -> {
                val box = RectF(cx - r * 1.02f, cy - r * 0.72f, cx + r * 1.02f, cy + r * 0.72f)
                canvas.drawRoundRect(box, r * 0.36f, r * 0.36f, strokeP)
                val tri = Path().apply {
                    moveTo(cx - r * 0.25f, cy - r * 0.34f)
                    lineTo(cx + r * 0.42f, cy)
                    lineTo(cx - r * 0.25f, cy + r * 0.34f)
                    close()
                }
                canvas.drawPath(tri, fillP)
            }
            "tiktok" -> {
                val stemX = cx + r * 0.08f
                canvas.drawLine(stemX, cy - r * 0.85f, stemX, cy + r * 0.45f, strokeP)
                canvas.drawArc(RectF(stemX - r * 0.90f, cy + r * 0.02f, stemX, cy + r * 0.92f), 0f, 300f, false, strokeP)
                canvas.drawArc(RectF(stemX, cy - r * 0.85f, stemX + r * 0.75f, cy - r * 0.10f), 180f, -95f, false, strokeP)
            }
            "vk" -> {
                val box = RectF(cx - r * 0.95f, cy - r * 0.95f, cx + r * 0.95f, cy + r * 0.95f)
                canvas.drawRoundRect(box, r * 0.42f, r * 0.42f, strokeP)
                val vPath = Path().apply {
                    moveTo(cx - r * 0.52f, cy - r * 0.32f)
                    lineTo(cx - r * 0.08f, cy + r * 0.42f)
                    lineTo(cx + r * 0.48f, cy - r * 0.32f)
                }
                canvas.drawPath(vPath, strokeP)
            }
            "whatsapp" -> {
                canvas.drawCircle(cx, cy - r * 0.04f, r * 0.88f, strokeP)
                canvas.drawArc(RectF(cx - r * 0.46f, cy - r * 0.46f, cx + r * 0.46f, cy + r * 0.46f), 110f, 120f, false, strokeP)
            }
            "music" -> {
                canvas.drawLine(cx - r * 0.42f, cy + r * 0.48f, cx - r * 0.42f, cy - r * 0.68f, strokeP)
                canvas.drawLine(cx + r * 0.55f, cy + r * 0.32f, cx + r * 0.55f, cy - r * 0.82f, strokeP)
                canvas.drawLine(cx - r * 0.42f, cy - r * 0.68f, cx + r * 0.55f, cy - r * 0.82f, strokeP)
                canvas.drawCircle(cx - r * 0.60f, cy + r * 0.52f, r * 0.26f, fillP)
                canvas.drawCircle(cx + r * 0.37f, cy + r * 0.36f, r * 0.26f, fillP)
            }
            "discord" -> {
                val visor = RectF(cx - r * 0.96f, cy - r * 0.68f, cx + r * 0.96f, cy + r * 0.68f)
                canvas.drawRoundRect(visor, r * 0.48f, r * 0.48f, strokeP)
                canvas.drawCircle(cx - r * 0.34f, cy, r * 0.16f, fillP)
                canvas.drawCircle(cx + r * 0.34f, cy, r * 0.16f, fillP)
            }
            "github" -> {
                canvas.drawCircle(cx, cy - r * 0.05f, r * 0.86f, strokeP)
                canvas.drawLine(cx, cy + r * 0.82f, cx, cy + r * 0.34f, strokeP)
                canvas.drawCircle(cx - r * 0.28f, cy - r * 0.14f, r * 0.12f, fillP)
                canvas.drawCircle(cx + r * 0.28f, cy - r * 0.14f, r * 0.12f, fillP)
            }
            "camera" -> {
                val body = RectF(cx - r * 1.0f, cy - r * 0.64f, cx + r * 1.0f, cy + r * 0.76f)
                canvas.drawRoundRect(body, r * 0.28f, r * 0.28f, strokeP)
                canvas.drawCircle(cx, cy + r * 0.06f, r * 0.38f, strokeP)
                canvas.drawCircle(cx + r * 0.62f, cy - r * 0.32f, r * 0.10f, fillP)
            }
            "gallery" -> {
                val frame = RectF(cx - r * 0.94f, cy - r * 0.78f, cx + r * 0.94f, cy + r * 0.78f)
                canvas.drawRoundRect(frame, r * 0.28f, r * 0.28f, strokeP)
                val mtn = Path().apply {
                    moveTo(cx - r * 0.72f, cy + r * 0.54f)
                    lineTo(cx - r * 0.16f, cy - r * 0.12f)
                    lineTo(cx + r * 0.22f, cy + r * 0.28f)
                    lineTo(cx + r * 0.52f, cy - r * 0.04f)
                    lineTo(cx + r * 0.76f, cy + r * 0.54f)
                }
                canvas.drawPath(mtn, strokeP)
                canvas.drawCircle(cx - r * 0.42f, cy - r * 0.34f, r * 0.14f, fillP)
            }
            "phone" -> {
                canvas.drawArc(RectF(cx - r * 0.88f, cy - r * 0.88f, cx + r * 0.88f, cy + r * 0.88f), 115f, 110f, false, Paint(strokeP).apply {
                    strokeWidth = if (thinLine) s * 0.042f else s * 0.082f
                })
            }
            "messages" -> {
                val bubble = RectF(cx - r * 0.98f, cy - r * 0.78f, cx + r * 0.98f, cy + r * 0.58f)
                canvas.drawRoundRect(bubble, r * 0.52f, r * 0.52f, if (thinLine) strokeP else fillP)
                if (thinLine) {
                    canvas.drawLine(cx - r * 0.42f, cy - r * 0.10f, cx + r * 0.42f, cy - r * 0.10f, strokeP)
                }
            }
            "browser" -> {
                canvas.drawCircle(cx, cy, r * 0.92f, strokeP)
                val needle = Path().apply {
                    moveTo(cx + r * 0.46f, cy - r * 0.46f)
                    lineTo(cx + r * 0.14f, cy + r * 0.14f)
                    lineTo(cx - r * 0.46f, cy + r * 0.46f)
                    lineTo(cx - r * 0.14f, cy - r * 0.14f)
                    close()
                }
                canvas.drawPath(needle, fillP)
            }
            "settings" -> {
                canvas.drawCircle(cx, cy, r * 0.42f, strokeP)
                for (i in 0 until 8) {
                    val a = Math.toRadians((i * 45).toDouble())
                    canvas.drawLine(
                        cx + cos(a).toFloat() * r * 0.55f,
                        cy + sin(a).toFloat() * r * 0.55f,
                        cx + cos(a).toFloat() * r * 0.92f,
                        cy + sin(a).toFloat() * r * 0.92f,
                        strokeP
                    )
                }
            }
            "maps" -> {
                canvas.drawCircle(cx, cy - r * 0.22f, r * 0.58f, strokeP)
                canvas.drawCircle(cx, cy - r * 0.22f, r * 0.18f, fillP)
                val pin = Path().apply {
                    moveTo(cx - r * 0.46f, cy + r * 0.12f)
                    lineTo(cx, cy + r * 0.95f)
                    lineTo(cx + r * 0.46f, cy + r * 0.12f)
                }
                canvas.drawPath(pin, strokeP)
            }
            else -> {
                // Wallet / Card glyph
                val card = RectF(cx - r * 1.0f, cy - r * 0.66f, cx + r * 1.0f, cy + r * 0.66f)
                canvas.drawRoundRect(card, r * 0.28f, r * 0.28f, strokeP)
                canvas.drawLine(cx - r * 0.96f, cy - r * 0.18f, cx + r * 0.96f, cy - r * 0.18f, strokeP)
                canvas.drawCircle(cx + r * 0.52f, cy + r * 0.22f, r * 0.14f, fillP)
            }
        }
    }

    fun resolveLaunchIntent(context: Context, item: AppIconItem): Intent {
        val pm = context.packageManager
        if (item.targetPackage.isNotBlank()) {
            val pkgIntent = pm.getLaunchIntentForPackage(item.targetPackage)
            if (pkgIntent != null) return pkgIntent
        }
        if (item.fallbackAction.isNotBlank()) {
            val actionIntent = if (item.fallbackAction == Intent.ACTION_VIEW) {
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
            } else {
                Intent(item.fallbackAction)
            }
            actionIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return actionIntent
        }
        return Intent(context, app.kroma.widgets.MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
        }
    }

    fun pinShortcutToLauncher(context: Context, item: AppIconItem, iconBitmap: Bitmap, hideLabel: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val sm = context.getSystemService(ShortcutManager::class.java) ?: return false
        if (!sm.isRequestPinShortcutSupported) return false

        val launchIntent = resolveLaunchIntent(context, item)
        if (launchIntent.action == null) {
            launchIntent.action = Intent.ACTION_MAIN
        }

        val shortLabel = if (hideLabel) " " else item.label
        val shortcut = ShortcutInfo.Builder(context, "kroma_icon_${item.id}_${System.currentTimeMillis()}")
            .setShortLabel(shortLabel)
            .setLongLabel(item.label)
            .setIcon(Icon.createWithBitmap(iconBitmap))
            .setIntent(launchIntent)
            .build()

        val callback = PendingIntent.getBroadcast(
            context,
            item.id.hashCode(),
            Intent("app.kroma.widgets.SHORTCUT_PINNED"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return sm.requestPinShortcut(shortcut, callback.intentSender)
    }

    fun queryInstalledApps(context: Context, limit: Int = 24): List<AppIconItem> {
        return runCatching {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, 0)
            resolved
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString()?.take(14) ?: pkg
                    AppIconItem(
                        id = "pkg_${pkg.hashCode()}",
                        label = label,
                        glyphId = "installed_app",
                        brandHex = "#38BDF8",
                        targetPackage = pkg
                    )
                }
                .distinctBy { it.targetPackage }
                .take(limit)
        }.getOrDefault(emptyList())
    }
}
