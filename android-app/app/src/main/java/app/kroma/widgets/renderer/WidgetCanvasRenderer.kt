package app.kroma.widgets.renderer

import android.content.Context
import android.graphics.*
import app.kroma.widgets.data.DeviceStatusReader
import app.kroma.widgets.data.DeviceTelemetry
import app.kroma.widgets.model.*
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.*

object WidgetCanvasRenderer {

    private val ruLocale = Locale("ru", "RU")

    fun parseColorSafe(hex: String, fallback: Int = Color.WHITE): Int {
        return runCatching {
            val clean = if (hex.startsWith("#")) hex else "#$hex"
            Color.parseColor(clean)
        }.getOrDefault(fallback)
    }

    fun applyAlpha(color: Int, factor: Float): Int {
        val a = (Color.alpha(color) * factor.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun resolveTypeface(font: WidgetFont, bold: Boolean): Typeface {
        val style = if (bold) Typeface.BOLD else Typeface.NORMAL
        return when (font) {
            WidgetFont.MODERN_SANS -> Typeface.create("sans-serif-medium", style)
            WidgetFont.TECH_MONO -> Typeface.create(Typeface.MONOSPACE, style)
            WidgetFont.EDITORIAL_SERIF -> Typeface.create(Typeface.SERIF, style)
            WidgetFont.GEOMETRIC_BOLD -> Typeface.create("sans-serif-black", Typeface.BOLD)
            WidgetFont.CONDENSED -> Typeface.create("sans-serif-condensed", style)
            WidgetFont.ROUNDED -> Typeface.create("sans-serif", style)
            WidgetFont.DOT_MATRIX -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            WidgetFont.SCRIPT -> Typeface.create("cursive", if (bold) Typeface.BOLD_ITALIC else Typeface.ITALIC)
        }
    }

    private fun formatCase(text: String, cfg: WidgetConfig): String {
        return if (cfg.isUppercase) text.uppercase(ruLocale) else text
    }

    fun renderWidgetBitmap(
        context: Context,
        config: WidgetConfig,
        widthPx: Int,
        heightPx: Int,
        telemetryOverride: DeviceTelemetry? = null
    ): Bitmap {
        val w = widthPx.coerceIn(160, 960)
        val h = heightPx.coerceIn(90, 960)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val unit = min(w, h) / (if (config.size == WidgetSize.PILL) 125f else 220f)
        val pad = (if (config.size == WidgetSize.PILL) 14f else 18f) * unit * config.paddingScale
        val inset = max(1.5f * unit, config.borderWidthDp * unit * 0.65f)
        val cardRect = RectF(inset, inset, w - inset, h - inset)
        val radius = (config.cornerRadiusDp * unit * 1.35f).coerceAtMost(min(cardRect.width(), cardRect.height()) / 2f)

        val clipPath = Path().apply {
            addRoundRect(cardRect, radius, radius, Path.Direction.CW)
        }

        if (config.cardStyle == CardStyle.NEON_GLOW) {
            val accent = parseColorSafe(config.accentColorHex, Color.GREEN)
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 4.5f * unit
                color = applyAlpha(accent, 0.34f)
                maskFilter = BlurMaskFilter(7f * unit, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.drawRoundRect(cardRect, radius, radius, glowPaint)
        }

        canvas.save()
        canvas.clipPath(clipPath)
        drawBackground(canvas, cardRect, config, unit)
        canvas.restore()

        drawCardFrame(canvas, cardRect, radius, config, unit)

        val contentRect = RectF(
            cardRect.left + pad,
            cardRect.top + pad,
            cardRect.right - pad,
            cardRect.bottom - pad
        )

        val now = LocalDateTime.now()
        val telemetry = telemetryOverride ?: DeviceStatusReader.read(context)

        canvas.save()
        canvas.clipPath(clipPath)
        when (config.templateStyle) {
            "stacked_duo_clock" -> drawStackedDuoClock(canvas, contentRect, cardRect, config, now, telemetry, unit)
            "frosted_ring_status" -> drawFrostedRingStatus(canvas, contentRect, config, now, telemetry, unit)
            "origin_liquid_clock" -> drawOriginLiquidClock(canvas, contentRect, config, now, telemetry, unit)
            "atomic_capsule" -> drawAtomicCapsule(canvas, contentRect, config, now, telemetry, unit)
            "origin_vibe_badge" -> drawOriginVibeBadge(canvas, contentRect, config, now, unit)
            "flip_retro" -> drawFlipClock(canvas, contentRect, config, now, unit)
            "analog_swiss" -> drawAnalogClock(canvas, contentRect, config, now, unit)
            "dot_matrix" -> drawDotMatrixClock(canvas, contentRect, config, now, unit)
            "xpanel_command" -> drawXPanel(canvas, contentRect, config, now, telemetry, unit)
            "battery_radial" -> drawBatteryRadial(canvas, contentRect, config, telemetry, unit)
            "calendar_month" -> drawCalendarMonth(canvas, contentRect, config, now.toLocalDate(), unit)
            "calendar_card" -> drawCalendarCard(canvas, contentRect, config, now.toLocalDate(), unit)
            "weather_forecast" -> drawWeatherForecast(canvas, contentRect, config, now, unit)
            "weather_minimal" -> drawWeatherMinimal(canvas, contentRect, config, now, unit)
            "photo_polaroid" -> drawPhotoPolaroid(canvas, cardRect, config, now.toLocalDate(), unit)
            "photo_frame" -> drawPhotoFrame(canvas, contentRect, config, now, unit)
            "countdown_event" -> drawCountdown(canvas, contentRect, config, now.toLocalDate(), unit)
            "quote_editorial" -> drawQuoteEditorial(canvas, contentRect, config, unit)
            "notes_checklist" -> drawNotesChecklist(canvas, contentRect, config, unit)
            else -> {
                if (config.size == WidgetSize.PILL) {
                    drawAtomicCapsule(canvas, contentRect, config, now, telemetry, unit)
                } else {
                    drawDigitalBentoClock(canvas, contentRect, config, now, telemetry, unit)
                }
            }
        }
        canvas.restore()

        return bmp
    }

    private fun drawBackground(canvas: Canvas, rect: RectF, cfg: WidgetConfig, unit: Float) {
        val bg1 = applyAlpha(parseColorSafe(cfg.bgColorHex, Color.parseColor("#12141C")), cfg.bgOpacity)
        val bg2 = applyAlpha(parseColorSafe(cfg.bgColor2Hex, Color.parseColor("#1E2436")), cfg.bgOpacity)
        val accent = parseColorSafe(cfg.accentColorHex, Color.parseColor("#D4FF33"))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (cfg.bgMode) {
            BgMode.SOLID -> {
                paint.color = bg1
                canvas.drawRect(rect, paint)
            }
            BgMode.GRADIENT -> {
                val rad = Math.toRadians(cfg.gradientAngle.toDouble())
                val cx = rect.centerX()
                val cy = rect.centerY()
                val halfDiag = hypot(rect.width(), rect.height()) / 2f
                paint.shader = LinearGradient(
                    cx - cos(rad).toFloat() * halfDiag,
                    cy - sin(rad).toFloat() * halfDiag,
                    cx + cos(rad).toFloat() * halfDiag,
                    cy + sin(rad).toFloat() * halfDiag,
                    bg1, bg2, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)
            }
            BgMode.LIQUID_GLASS -> {
                // OriginOS 7 Light & Shadow multi-layered Liquid Glass surface
                val glassAlpha = cfg.bgOpacity.coerceIn(0.25f, 0.92f)
                paint.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    applyAlpha(parseColorSafe(cfg.bgColorHex), glassAlpha),
                    applyAlpha(parseColorSafe(cfg.bgColor2Hex), glassAlpha * 0.80f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, paint)

                // Ambient light bloom from top-right (OriginOS 7 Light & Shadow effect)
                val bloom = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        rect.left + rect.width() * 0.82f,
                        rect.top + rect.height() * 0.18f,
                        max(rect.width(), rect.height()) * 0.65f,
                        applyAlpha(accent, 0.24f),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, bloom)

                // Refractive top sheen curve
                val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        rect.left, rect.top, rect.left, rect.top + rect.height() * 0.48f,
                        Color.argb(54, 255, 255, 255),
                        Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, sheen)
            }
            BgMode.PATTERN -> {
                paint.color = bg1
                canvas.drawRect(rect, paint)
                drawProceduralPattern(canvas, rect, cfg.patternId, accent, unit)
            }
            BgMode.PHOTO -> {
                drawPhotoOrArtwork(canvas, rect, cfg.photoPath, cfg.photoArtworkId, accent)
                if (cfg.bgDimming > 0.01f) {
                    canvas.drawRect(rect, Paint().apply {
                        color = applyAlpha(Color.BLACK, cfg.bgDimming)
                    })
                }
            }
        }
    }

    private fun drawProceduralPattern(
        canvas: Canvas,
        rect: RectF,
        patternId: String,
        accent: Int,
        unit: Float
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (patternId) {
            "dot_matrix" -> {
                p.color = Color.argb(34, 255, 255, 255)
                val step = 12f * unit
                var y = rect.top + step / 2f
                while (y < rect.bottom) {
                    var x = rect.left + step / 2f
                    while (x < rect.right) {
                        canvas.drawCircle(x, y, 1.3f * unit, p)
                        x += step
                    }
                    y += step
                }
            }
            "topo_lines" -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.2f * unit
                p.color = applyAlpha(accent, 0.16f)
                for (i in 1..6) {
                    val r = i * 28f * unit
                    canvas.drawOval(
                        RectF(rect.right - r * 1.4f, rect.top - r * 0.8f, rect.right + r * 0.8f, rect.top + r * 1.2f),
                        p
                    )
                }
            }
            "carbon_weave" -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.2f * unit
                p.color = Color.argb(22, 255, 255, 255)
                val step = 14f * unit
                var offset = -rect.height()
                while (offset < rect.width() + rect.height()) {
                    canvas.drawLine(
                        rect.left + offset, rect.top,
                        rect.left + offset - rect.height(), rect.bottom,
                        p
                    )
                    offset += step
                }
            }
            "aurora_glow" -> {
                val glow1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        rect.right * 0.85f, rect.top + rect.height() * 0.2f,
                        rect.width() * 0.65f,
                        applyAlpha(accent, 0.30f), Color.TRANSPARENT, Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(rect, glow1)
            }
            "cyber_circuit" -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.3f * unit
                p.color = applyAlpha(accent, 0.20f)
                canvas.drawLine(rect.left + 20f * unit, rect.top, rect.left + 20f * unit, rect.bottom * 0.45f, p)
                canvas.drawLine(rect.left + 20f * unit, rect.bottom * 0.45f, rect.right * 0.4f, rect.bottom * 0.45f, p)
                p.style = Paint.Style.FILL
                canvas.drawCircle(rect.right * 0.4f, rect.bottom * 0.45f, 3f * unit, p)
            }
            else -> {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1f * unit
                p.color = Color.argb(20, 255, 255, 255)
                val step = 28f * unit
                var x = rect.left + step
                while (x < rect.right) {
                    canvas.drawLine(x, rect.top, x, rect.bottom, p)
                    x += step
                }
                var y = rect.top + step
                while (y < rect.bottom) {
                    canvas.drawLine(rect.left, y, rect.right, y, p)
                    y += step
                }
            }
        }
    }

    fun drawPhotoOrArtwork(
        canvas: Canvas,
        rect: RectF,
        photoPath: String,
        artworkId: String,
        accent: Int
    ) {
        if (photoPath.isNotBlank()) {
            val file = File(photoPath)
            if (file.exists()) {
                val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                if (bmp != null) {
                    val scale = max(rect.width() / bmp.width.toFloat(), rect.height() / bmp.height.toFloat())
                    val dx = rect.centerX() - (bmp.width * scale) / 2f
                    val dy = rect.centerY() - (bmp.height * scale) / 2f
                    val matrix = Matrix().apply {
                        postScale(scale, scale)
                        postTranslate(dx, dy)
                    }
                    canvas.drawBitmap(bmp, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    return
                }
            }
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (artworkId) {
            "frosted_bokeh" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        Color.parseColor("#949AA8"),
                        Color.parseColor("#6E7482"),
                        Color.parseColor("#838997")
                    ),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                // Soft ambient frost mist
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.25f,
                    rect.top + rect.height() * 0.30f,
                    max(rect.width(), rect.height()) * 0.7f,
                    Color.argb(95, 255, 255, 255),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                // Out-of-focus snow bokeh circles matching the screenshot aesthetic
                val bokehSpots = listOf(
                    Triple(0.10f, 0.24f, 0.085f),
                    Triple(0.22f, 0.76f, 0.11f),
                    Triple(0.38f, 0.18f, 0.06f),
                    Triple(0.52f, 0.68f, 0.095f),
                    Triple(0.64f, 0.26f, 0.12f),
                    Triple(0.82f, 0.20f, 0.075f),
                    Triple(0.88f, 0.74f, 0.105f),
                    Triple(0.46f, 0.42f, 0.05f),
                    Triple(0.15f, 0.54f, 0.045f),
                    Triple(0.73f, 0.82f, 0.06f)
                )
                val minDim = min(rect.width(), rect.height())
                bokehSpots.forEachIndexed { idx, (fx, fy, fr) ->
                    val cx = rect.left + rect.width() * fx
                    val cy = rect.top + rect.height() * fy
                    val r = max(8f, minDim * fr)
                    val alphaCenter = if (idx % 2 == 0) 115 else 75
                    val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            cx, cy, r,
                            Color.argb(alphaCenter, 255, 255, 255),
                            Color.TRANSPARENT,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawCircle(cx, cy, r, bp)
                }
            }
            "desert_monolith" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    Color.parseColor("#2A1815"), Color.parseColor("#0F0C10"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = null
                p.color = Color.parseColor("#FF5A36")
                canvas.drawCircle(rect.centerX() + rect.width() * 0.16f, rect.top + rect.height() * 0.34f, rect.height() * 0.22f, p)
                val dune = Path().apply {
                    moveTo(rect.left, rect.bottom)
                    lineTo(rect.left, rect.top + rect.height() * 0.65f)
                    quadTo(rect.centerX() * 0.7f, rect.top + rect.height() * 0.48f, rect.right, rect.top + rect.height() * 0.72f)
                    lineTo(rect.right, rect.bottom)
                    close()
                }
                p.color = Color.parseColor("#1B1214")
                canvas.drawPath(dune, p)
                p.color = Color.parseColor("#09090C")
                val mw = rect.width() * 0.14f
                canvas.drawRect(rect.centerX() - mw, rect.top + rect.height() * 0.26f, rect.centerX(), rect.top + rect.height() * 0.75f, p)
            }
            "orbital_eclipse" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    Color.parseColor("#090B11"), Color.parseColor("#171E30"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.centerX(), rect.centerY(), min(rect.width(), rect.height()) * 0.45f,
                    applyAlpha(accent, 0.75f), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(rect.centerX(), rect.centerY(), min(rect.width(), rect.height()) * 0.44f, p)
                p.shader = null
                p.color = Color.parseColor("#0B0D14")
                canvas.drawCircle(rect.centerX() - rect.width() * 0.04f, rect.centerY() + rect.height() * 0.02f, min(rect.width(), rect.height()) * 0.27f, p)
            }
            "nordic_mist" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    Color.parseColor("#0A1324"), Color.parseColor("#1B3358"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.28f, rect.top + rect.height() * 0.30f,
                    rect.width() * 0.65f,
                    Color.argb(135, 56, 189, 248), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.78f, rect.top + rect.height() * 0.72f,
                    rect.width() * 0.55f,
                    Color.argb(95, 168, 85, 247), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matcha_garden" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    Color.parseColor("#0D1912"), Color.parseColor("#1B3325"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = null
                p.style = Paint.Style.STROKE
                p.strokeWidth = 2f
                p.color = Color.argb(70, 134, 239, 172)
                for (i in 1..5) {
                    canvas.drawCircle(rect.centerX(), rect.bottom, i * rect.height() * 0.16f, p)
                }
            }
            "neon_grid" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    Color.parseColor("#120924"), Color.parseColor("#2E1042"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = null
                p.color = Color.parseColor("#F43F5E")
                canvas.drawCircle(rect.centerX(), rect.top + rect.height() * 0.42f, min(rect.width(), rect.height()) * 0.22f, p)
                p.color = Color.parseColor("#160B28")
                canvas.drawRect(rect.left, rect.top + rect.height() * 0.52f, rect.right, rect.bottom, p)
            }
            else -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    Color.parseColor("#0A0C14"), Color.parseColor("#191D32"), Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.right * 0.75f, rect.top + rect.height() * 0.35f,
                    rect.width() * 0.45f,
                    Color.argb(110, 239, 68, 68), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = null
                p.color = Color.parseColor("#07080D")
                val heights = floatArrayOf(0.42f, 0.62f, 0.50f, 0.72f, 0.38f, 0.58f)
                val bw = rect.width() / heights.size
                heights.forEachIndexed { idx, hf ->
                    val left = rect.left + idx * bw + 3f
                    val top = rect.bottom - rect.height() * hf
                    canvas.drawRect(left, top, left + bw - 6f, rect.bottom, p)
                }
            }
        }
    }

    private fun drawCardFrame(canvas: Canvas, rect: RectF, radius: Float, cfg: WidgetConfig, unit: Float) {
        if (cfg.cardStyle == CardStyle.ORIGIN_SPECULAR) {
            // OriginOS 7 Light & Shadow refractive dual-rim border
            val accent = parseColorSafe(cfg.accentColorHex)
            val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = max(1.4f, cfg.borderWidthDp) * unit
                shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(
                        Color.argb(175, 255, 255, 255),
                        Color.argb(38, 255, 255, 255),
                        applyAlpha(accent, 0.55f)
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(rect, radius, radius, rimPaint)
            return
        }

        if (cfg.borderWidthDp <= 0.05f && cfg.cardStyle == CardStyle.FLAT) return

        val borderColor = if (cfg.cardStyle == CardStyle.NEON_GLOW) {
            parseColorSafe(cfg.accentColorHex)
        } else {
            parseColorSafe(cfg.borderColorHex, Color.parseColor("#262A38"))
        }

        if (cfg.borderWidthDp > 0.05f) {
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = cfg.borderWidthDp * unit
                color = borderColor
            }
            canvas.drawRoundRect(rect, radius, radius, stroke)
        }

        if (cfg.cardStyle == CardStyle.INNER_FRAME) {
            val inset = 6f * unit
            val innerRect = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
            val innerRadius = (radius - inset).coerceAtLeast(4f)
            canvas.drawRoundRect(innerRect, innerRadius, innerRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1f * unit
                color = applyAlpha(parseColorSafe(cfg.accentColorHex), 0.35f)
            })
        }
    }

    private fun createTextPaint(cfg: WidgetConfig, sizePx: Float, color: Int, forceBold: Boolean? = null): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = sizePx * cfg.fontScale
            this.color = color
            typeface = resolveTypeface(cfg.fontFamily, forceBold ?: cfg.isBold)
            if (cfg.textShadow) {
                setShadowLayer(6f, 0f, 3f, Color.argb(150, 0, 0, 0))
            }
        }
    }

    private fun alignedX(rect: RectF, cfg: WidgetConfig, paint: Paint): Float {
        return when (cfg.textAlign) {
            WidgetAlign.LEFT -> {
                paint.textAlign = Paint.Align.LEFT
                rect.left
            }
            WidgetAlign.CENTER -> {
                paint.textAlign = Paint.Align.CENTER
                rect.centerX()
            }
            WidgetAlign.RIGHT -> {
                paint.textAlign = Paint.Align.RIGHT
                rect.right
            }
        }
    }

    // 0. STACKED DUOTONE MULTI-POSITION CLOCK (SCREENSHOT STYLE + MIRRORED / CENTER / CORNERS / INLINE)
    private fun drawStackedDuoClock(
        canvas: Canvas,
        rect: RectF,
        cardRect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        telemetry: DeviceTelemetry,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex, Color.WHITE)
        val accentCol = parseColorSafe(cfg.accentColorHex, Color.WHITE)
        val subCol = parseColorSafe(cfg.subtextColorHex, Color.LTGRAY)

        val hourVal = if (cfg.use24Hour) now.hour else ((now.hour + 11) % 12 + 1)
        val hh = String.format("%02d", hourVal)
        val mm = String.format("%02d", now.minute)

        val minAlpha = cfg.duoMinuteOpacity.coerceIn(0.22f, 1.0f)
        // Use accent if distinct from default volt on dark cards, otherwise frosted textCol
        val minuteBase = if (cfg.accentColorHex.equals(cfg.textColorHex, ignoreCase = true)) {
            textCol
        } else {
            accentCol
        }
        val minuteCol = applyAlpha(minuteBase, minAlpha)

        fun makeDuoPaint(sizePx: Float, color: Int, align: Paint.Align = Paint.Align.CENTER): Paint {
            return Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = sizePx * cfg.fontScale
                this.color = color
                typeface = resolveTypeface(cfg.fontFamily, true)
                textAlign = align
                if (cfg.clockItalic) {
                    textSkewX = -0.21f
                }
                setShadowLayer(8f * unit, 0f, 3f * unit, Color.argb(58, 0, 0, 0))
            }
        }

        val isWide = rect.width() > rect.height() * 1.35f

        when (cfg.clockLayout) {
            ClockLayout.STACKED_LEFT, ClockLayout.STACKED_RIGHT -> {
                val onLeft = cfg.clockLayout == ClockLayout.STACKED_LEFT
                val clockZone = if (isWide) {
                    if (onLeft) RectF(rect.left, rect.top, rect.left + rect.width() * 0.48f, rect.bottom)
                    else RectF(rect.left + rect.width() * 0.52f, rect.top, rect.right, rect.bottom)
                } else {
                    if (onLeft) RectF(rect.left, rect.top, rect.left + rect.width() * 0.64f, rect.bottom)
                    else RectF(rect.left + rect.width() * 0.36f, rect.top, rect.right, rect.bottom)
                }

                val sideZone = if (onLeft) {
                    RectF(cardRect.left + cardRect.width() * 0.48f, cardRect.top + 4f * unit, cardRect.right - 6f * unit, cardRect.bottom)
                } else {
                    RectF(cardRect.left + 6f * unit, cardRect.top + 4f * unit, cardRect.left + cardRect.width() * 0.52f, cardRect.bottom)
                }

                // Draw side sticker / illustration in the opposite zone first
                drawSideDecorOrSticker(canvas, sideZone, cfg, unit, mirrorFlip = !onLeft)

                val numSize = min(clockZone.height() * 0.78f, clockZone.width() * 0.94f)
                val hhPaint = makeDuoPaint(numSize, textCol, Paint.Align.CENTER)
                val mmPaint = makeDuoPaint(numSize, minuteCol, Paint.Align.CENTER)

                val textW = max(hhPaint.measureText(hh), mmPaint.measureText(mm))
                val cx = if (isWide) {
                    if (onLeft) rect.left + textW * 0.54f + 6f * unit
                    else rect.right - textW * 0.54f - 6f * unit
                } else {
                    clockZone.centerX()
                }
                val topBaseline = clockZone.centerY() - numSize * 0.03f
                val botBaseline = clockZone.centerY() + numSize * 0.65f
                val slantShift = if (cfg.clockItalic) numSize * 0.07f else 0f

                // Draw semi-transparent minutes first, then crisp hours overlapping on top (exact screenshot layering)
                canvas.drawText(mm, cx - slantShift * 0.5f, botBaseline, mmPaint)
                canvas.drawText(hh, cx + slantShift * 0.5f, topBaseline, hhPaint)

                if (cfg.showDate) {
                    val dateStr = now.format(DateTimeFormatter.ofPattern("EEE d MMM", ruLocale)).lowercase(ruLocale)
                    val dp = createTextPaint(cfg, 11.5f * unit, subCol, true).apply {
                        textAlign = if (onLeft) Paint.Align.RIGHT else Paint.Align.LEFT
                        if (cfg.clockItalic) textSkewX = -0.14f
                    }
                    val dx = if (onLeft) rect.right - 2f * unit else rect.left + 2f * unit
                    canvas.drawText(dateStr, dx, rect.top + 13f * unit, dp)
                }
            }

            ClockLayout.STACKED_CENTER -> {
                if (cfg.stickerPath.isNotBlank() || cfg.sideDecorId != "none") {
                    val subtleZone = RectF(cardRect.right - cardRect.width() * 0.34f, cardRect.top + 6f * unit, cardRect.right - 4f * unit, cardRect.bottom)
                    if (isWide) drawSideDecorOrSticker(canvas, subtleZone, cfg, unit, mirrorFlip = false)
                }

                val numSize = min(rect.height() * (if (cfg.showDate) 0.58f else 0.66f), rect.width() * 0.62f)
                val hhPaint = makeDuoPaint(numSize, textCol, Paint.Align.CENTER)
                val mmPaint = makeDuoPaint(numSize, minuteCol, Paint.Align.CENTER)

                val centerShiftY = if (cfg.showDate) -6f * unit else 0f
                val topBaseline = rect.centerY() - numSize * 0.05f + centerShiftY
                val botBaseline = rect.centerY() + numSize * 0.64f + centerShiftY

                canvas.drawText(mm, rect.centerX(), botBaseline, mmPaint)
                canvas.drawText(hh, rect.centerX(), topBaseline, hhPaint)

                if (cfg.showDate) {
                    val dateStr = now.format(DateTimeFormatter.ofPattern("EEE · d MMM", ruLocale)).uppercase(ruLocale)
                    val dp = createTextPaint(cfg, 10.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER }
                    canvas.drawText(dateStr, rect.centerX(), rect.bottom - 2f * unit, dp)
                }
            }

            ClockLayout.CORNER_SPLIT -> {
                // Diagonal Cascade: HH top-left (or top-right), MM bottom-right (or bottom-left)
                val reverseDiag = cfg.textAlign == WidgetAlign.RIGHT
                val numSize = min(rect.height() * 0.64f, rect.width() * 0.46f)
                val hhPaint = makeDuoPaint(numSize, textCol, if (reverseDiag) Paint.Align.RIGHT else Paint.Align.LEFT)
                val mmPaint = makeDuoPaint(numSize, minuteCol, if (reverseDiag) Paint.Align.LEFT else Paint.Align.RIGHT)

                val padX = 6f * unit
                val hhX = if (reverseDiag) rect.right - padX else rect.left + padX
                val mmX = if (reverseDiag) rect.left + padX else rect.right - padX

                canvas.drawText(mm, mmX, rect.bottom - 4f * unit, mmPaint)
                canvas.drawText(hh, hhX, rect.top + numSize * 0.78f, hhPaint)

                // Subtle connecting accent slash or date badge in opposite corner
                if (cfg.showDate) {
                    val dateStr = "${now.format(DateTimeFormatter.ofPattern("EEE d", ruLocale)).lowercase(ruLocale)} · ${telemetry.batteryPct}%"
                    val dp = createTextPaint(cfg, 11.5f * unit, subCol, true).apply {
                        textAlign = if (reverseDiag) Paint.Align.RIGHT else Paint.Align.LEFT
                        if (cfg.clockItalic) textSkewX = -0.15f
                    }
                    val dx = if (reverseDiag) rect.right - padX else rect.left + padX
                    canvas.drawText(dateStr, dx, rect.bottom - 6f * unit, dp)
                }
            }

            ClockLayout.TOP_INLINE, ClockLayout.BOTTOM_INLINE -> {
                val atTop = cfg.clockLayout == ClockLayout.TOP_INLINE
                val decorZone = if (atTop) {
                    RectF(cardRect.right - cardRect.width() * 0.42f, cardRect.top + cardRect.height() * 0.22f, cardRect.right - 6f * unit, cardRect.bottom)
                } else {
                    RectF(cardRect.right - cardRect.width() * 0.42f, cardRect.top + 4f * unit, cardRect.right - 6f * unit, cardRect.bottom - cardRect.height() * 0.22f)
                }
                drawSideDecorOrSticker(canvas, decorZone, cfg, unit, mirrorFlip = false)

                val numSize = min(rect.height() * 0.56f, rect.width() * 0.36f)
                val hhPaint = makeDuoPaint(numSize, textCol, Paint.Align.LEFT)
                val mmPaint = makeDuoPaint(numSize, minuteCol, Paint.Align.LEFT)

                val hhW = hhPaint.measureText(hh)
                val mmW = mmPaint.measureText(mm)
                val overlap = numSize * 0.08f
                val totalW = hhW + mmW - overlap

                val startX = when (cfg.textAlign) {
                    WidgetAlign.LEFT -> rect.left + 4f * unit
                    WidgetAlign.CENTER -> rect.centerX() - totalW / 2f
                    WidgetAlign.RIGHT -> rect.right - totalW - 4f * unit
                }
                val baselineY = if (atTop) rect.top + numSize * 0.80f else rect.bottom - 4f * unit

                canvas.drawText(mm, startX + hhW - overlap, baselineY, mmPaint)
                canvas.drawText(hh, startX, baselineY, hhPaint)

                if (cfg.showDate) {
                    val dateStr = now.format(DateTimeFormatter.ofPattern("EEEE, d MMM", ruLocale)).uppercase(ruLocale)
                    val dp = createTextPaint(cfg, 11f * unit, subCol, true)
                    val dx = alignedX(rect, cfg, dp)
                    val dy = if (atTop) rect.bottom - 6f * unit else rect.top + 14f * unit
                    canvas.drawText(dateStr, dx, dy, dp)
                }
            }
        }
    }

    private fun drawSideDecorOrSticker(
        canvas: Canvas,
        zone: RectF,
        cfg: WidgetConfig,
        unit: Float,
        mirrorFlip: Boolean
    ) {
        if (zone.width() < 20f || zone.height() < 20f) return

        // 1. User-imported custom PNG/photo sticker takes priority
        if (cfg.stickerPath.isNotBlank()) {
            val file = File(cfg.stickerPath)
            if (file.exists()) {
                val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                if (bmp != null) {
                    val scale = min(zone.width() / bmp.width.toFloat(), zone.height() / bmp.height.toFloat()) * 0.96f
                    val dw = bmp.width * scale
                    val dh = bmp.height * scale
                    val dx = zone.centerX() - dw / 2f
                    val dy = zone.bottom - dh
                    val m = Matrix().apply {
                        postScale(scale, scale)
                        postTranslate(dx, dy)
                    }
                    canvas.drawBitmap(bmp, m, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    return
                }
            }
        }

        // 2. Built-in procedural side illustrations
        val accent = parseColorSafe(cfg.accentColorHex, Color.WHITE)
        canvas.save()
        if (mirrorFlip) {
            canvas.scale(-1f, 1f, zone.centerX(), zone.centerY())
        }

        when (cfg.sideDecorId) {
            "holiday_buddy" -> {
                // Playful 3D-shaded festive capsule character + candy cane inspired by the screenshot!
                val h = zone.height()
                val cx = zone.centerX() - zone.width() * 0.08f
                val bodyW = min(zone.width() * 0.46f, h * 0.46f)
                val bodyH = h * 0.64f
                val bodyLeft = cx - bodyW / 2f
                val bodyBottom = zone.bottom - 2f * unit
                val bodyTop = bodyBottom - bodyH

                // Candy cane on the right of the character
                val caneX = bodyLeft + bodyW + bodyW * 0.28f
                val caneTop = zone.top + h * 0.12f
                val caneHookR = bodyW * 0.22f
                val caneStroke = max(5f * unit, bodyW * 0.14f)
                val canePath = Path().apply {
                    moveTo(caneX, bodyBottom)
                    lineTo(caneX, caneTop + caneHookR)
                    arcTo(RectF(caneX, caneTop, caneX + caneHookR * 2f, caneTop + caneHookR * 2f), 180f, 180f, false)
                }
                canvas.drawPath(canePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = caneStroke
                    strokeCap = Paint.Cap.ROUND
                    color = Color.parseColor("#F8FAFC")
                })
                canvas.drawPath(canePath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = caneStroke
                    strokeCap = Paint.Cap.BUTT
                    color = Color.parseColor("#DC2626")
                    pathEffect = DashPathEffect(floatArrayOf(caneStroke * 0.95f, caneStroke * 0.95f), 0f)
                })

                // Warm golden capsule body
                val bodyRect = RectF(bodyLeft, bodyTop, bodyLeft + bodyW, bodyBottom)
                val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        bodyRect.left, bodyRect.top, bodyRect.right, bodyRect.top,
                        intArrayOf(Color.parseColor("#FDE047"), Color.parseColor("#EAB308"), Color.parseColor("#CA8A04")),
                        floatArrayOf(0f, 0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(bodyRect, bodyW / 2f, bodyW / 2f, bodyPaint)

                // Denim overalls on lower body
                val denimRect = RectF(bodyRect.left, bodyRect.top + bodyH * 0.56f, bodyRect.right, bodyRect.bottom)
                val clipBody = Path().apply { addRoundRect(bodyRect, bodyW / 2f, bodyW / 2f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(clipBody)
                canvas.drawRect(denimRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1D4ED8") })
                // Goggle strap
                val strapY = bodyRect.top + bodyH * 0.30f
                canvas.drawRect(bodyRect.left, strapY - 3.5f * unit, bodyRect.right, strapY + 3.5f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1E293B")
                })
                canvas.restore()

                // Cyclops silver goggle + expressive eye
                val eyeY = bodyRect.top + bodyH * 0.30f
                val eyeR = bodyW * 0.25f
                canvas.drawCircle(cx, eyeY, eyeR + 3f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1") })
                canvas.drawCircle(cx, eyeY, eyeR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                canvas.drawCircle(cx, eyeY, eyeR * 0.50f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#78350F") })
                canvas.drawCircle(cx, eyeY, eyeR * 0.26f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#090A0F") })
                canvas.drawCircle(cx - eyeR * 0.16f, eyeY - eyeR * 0.16f, eyeR * 0.12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })

                // Cheerful smile
                val smileRect = RectF(cx - bodyW * 0.22f, eyeY + eyeR + 2f * unit, cx + bodyW * 0.22f, eyeY + eyeR + 13f * unit)
                canvas.drawArc(smileRect, 10f, 160f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.4f * unit
                    strokeCap = Paint.Cap.ROUND
                    color = Color.parseColor("#422006")
                })

                // Cozy Red Santa Hat + white brim & pom-pom
                val hatPath = Path().apply {
                    moveTo(bodyRect.left - 3f * unit, bodyRect.top + bodyH * 0.14f)
                    quadTo(cx, zone.top - 4f * unit, bodyRect.left - bodyW * 0.32f, bodyRect.top + bodyH * 0.38f)
                    lineTo(bodyRect.right + 3f * unit, bodyRect.top + bodyH * 0.14f)
                    close()
                }
                canvas.drawPath(hatPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DC2626") })
                val brimRect = RectF(bodyRect.left - 4f * unit, bodyRect.top + bodyH * 0.08f, bodyRect.right + 4f * unit, bodyRect.top + bodyH * 0.20f)
                canvas.drawRoundRect(brimRect, 6f * unit, 6f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
                canvas.drawCircle(bodyRect.left - bodyW * 0.30f, bodyRect.top + bodyH * 0.39f, 6.5f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }

            "winter_crystal" -> {
                val r = min(zone.width(), zone.height()) * 0.38f
                val cx = zone.centerX()
                val cy = zone.centerY()
                canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx - r * 0.3f, cy - r * 0.3f, r * 1.3f,
                        Color.argb(210, 255, 255, 255),
                        applyAlpha(accent, 0.22f),
                        Shader.TileMode.CLAMP
                    )
                })
                canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.6f * unit
                    color = Color.argb(160, 255, 255, 255)
                })
                canvas.drawOval(RectF(cx - r * 1.32f, cy - r * 0.34f, cx + r * 1.32f, cy + r * 0.34f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.8f * unit
                    color = applyAlpha(accent, 0.65f)
                })
            }

            "neon_prism" -> {
                val r = min(zone.width(), zone.height()) * 0.36f
                val cx = zone.centerX()
                val cy = zone.centerY()
                for (i in 0..2) {
                    val rr = r * (1f - i * 0.24f)
                    canvas.drawRoundRect(
                        RectF(cx - rr, cy - rr, cx + rr, cy + rr),
                        rr * 0.38f, rr * 0.38f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            style = Paint.Style.STROKE
                            strokeWidth = 2f * unit
                            color = applyAlpha(accent, 0.75f - i * 0.2f)
                        }
                    )
                }
            }

            "frost_orbs" -> {
                val r = min(zone.width(), zone.height()) * 0.30f
                val cx = zone.centerX()
                val cy = zone.centerY()
                canvas.drawCircle(cx + r * 0.25f, cy - r * 0.2f, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(cx, cy - r * 0.3f, r * 1.2f, Color.argb(135, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                })
                canvas.drawCircle(cx - r * 0.45f, cy + r * 0.4f, r * 0.65f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(cx - r * 0.45f, cy + r * 0.4f, r * 0.7f, Color.argb(95, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                })
            }
        }
        canvas.restore()
    }

    // 0D. FROSTED RING + SCRIPT DATE + BATTERY % (COMPANION 2x2 WIDGET FROM SCREENSHOT)
    private fun drawFrostedRingStatus(
        canvas: Canvas,
        rect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        telemetry: DeviceTelemetry,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex, Color.WHITE)
        val subCol = parseColorSafe(cfg.subtextColorHex, Color.WHITE)
        val accentCol = parseColorSafe(cfg.accentColorHex, Color.WHITE)

        val ringR = min(rect.width(), rect.height()) * 0.22f
        val ringStroke = max(6f * unit, ringR * 0.34f)
        val cx = rect.left + ringR + 4f * unit
        val cy = rect.top + ringR + 4f * unit
        val oval = RectF(cx - ringR, cy - ringR, cx + ringR, cy + ringR)

        canvas.drawArc(oval, 0f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = ringStroke
            color = applyAlpha(subCol, 0.22f)
        })
        val sweep = 360f * (telemetry.batteryPct / 100f).coerceIn(0.08f, 0.94f)
        canvas.drawArc(oval, -60f, sweep, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = ringStroke
            strokeCap = Paint.Cap.ROUND
            color = accentCol
        })

        // Script / italic lowercase weekday + day above bold battery percentage (exact screenshot layout)
        val dayLabel = now.format(DateTimeFormatter.ofPattern("EEE dd", ruLocale)).lowercase(ruLocale).replace(".", "")
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subCol
            textSize = 15.5f * unit * cfg.fontScale
            typeface = Typeface.create("serif", Typeface.ITALIC)
            textSkewX = -0.14f
            setShadowLayer(4f * unit, 0f, 2f * unit, Color.argb(45, 0, 0, 0))
        }
        val pctPaint = createTextPaint(cfg, 34f * unit, textCol, true).apply {
            setShadowLayer(6f * unit, 0f, 2f * unit, Color.argb(55, 0, 0, 0))
        }

        val pctY = rect.bottom - 4f * unit
        val dateY = pctY - pctPaint.textSize * 0.94f
        canvas.drawText(dayLabel, rect.left + 2f * unit, dateY, datePaint)
        canvas.drawText("${telemetry.batteryPct}%", rect.left + 2f * unit, pctY, pctPaint)
    }

    // 0A. ORIGIN OS 7 LIQUID CLOCK
    private fun drawOriginLiquidClock(
        canvas: Canvas,
        rect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        telemetry: DeviceTelemetry,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        // OriginOS Super Island style capsule header
        val islandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(115, 8, 10, 16)
        }
        val islandW = min(rect.width() * 0.62f, 155f * unit)
        val islandH = 22f * unit
        val islandRect = RectF(rect.left, rect.top, rect.left + islandW, rect.top + islandH)
        canvas.drawRoundRect(islandRect, islandH / 2f, islandH / 2f, islandPaint)
        canvas.drawCircle(islandRect.left + 11f * unit, islandRect.centerY(), 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentCol
        })
        val islText = createTextPaint(cfg, 10f * unit, textCol, true)
        canvas.drawText("ORIGIN 7 · ${telemetry.batteryPct}%", islandRect.left + 21f * unit, islandRect.centerY() + 3.6f * unit, islText)

        // Layered Liquid Glass large clock numerals
        val timeStr = now.format(DateTimeFormatter.ofPattern(if (cfg.use24Hour) "HH:mm" else "hh:mm"))
        val bigSize = when (cfg.size) {
            WidgetSize.PILL -> 34f
            WidgetSize.SMALL -> 46f
            WidgetSize.MEDIUM -> 64f
            WidgetSize.LARGE -> 76f
        } * unit
        val timePaint = createTextPaint(cfg, bigSize, textCol, true).apply {
            shader = LinearGradient(
                rect.left, rect.centerY() - bigSize * 0.5f,
                rect.left, rect.centerY() + bigSize * 0.4f,
                Color.WHITE, applyAlpha(textCol, 0.72f), Shader.TileMode.CLAMP
            )
        }
        val m = timePaint.measureText(timeStr)
        if (m > rect.width() * 0.96f) timePaint.textSize *= (rect.width() * 0.94f / m)
        val tx = alignedX(rect, cfg, timePaint)
        canvas.drawText(timeStr, tx, rect.centerY() + timePaint.textSize * 0.36f, timePaint)

        if (cfg.showDate && cfg.size != WidgetSize.PILL) {
            val dateStr = now.format(DateTimeFormatter.ofPattern("EEEE · d MMMM", ruLocale)).uppercase(ruLocale)
            val dp = createTextPaint(cfg, 11.5f * unit, subCol, true)
            val dx = alignedX(rect, cfg, dp)
            canvas.drawText(dateStr, dx, rect.bottom - 3f * unit, dp)
        }
    }

    // 0B. ORIGIN OS 7 ATOMIC CAPSULE (2x1 PILL)
    private fun drawAtomicCapsule(
        canvas: Canvas,
        rect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        telemetry: DeviceTelemetry,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        // Left circular Atomic gauge
        val r = rect.height() * 0.42f
        val cx = rect.left + r + 4f * unit
        val cy = rect.centerY()
        drawArcGauge(canvas, cx, cy, r, telemetry.batteryPct / 100f, accentCol, subCol, 5.5f * unit)
        val bp = createTextPaint(cfg, 11f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText("${telemetry.batteryPct}", cx, cy + 4f * unit, bp)

        // Right time + date
        val textLeft = cx + r + 14f * unit
        val tp = createTextPaint(cfg, 26f * unit, textCol, true)
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), textLeft, cy + 2f * unit, tp)

        val dp = createTextPaint(cfg, 10.5f * unit, accentCol, true)
        val dayShort = now.format(DateTimeFormatter.ofPattern("EEE, d MMM", ruLocale)).uppercase(ruLocale)
        canvas.drawText(dayShort, textLeft, cy + 17f * unit, dp)
    }

    // 0C. ORIGIN OS 7 TEXT VIBE / STICKER CARD
    private fun drawOriginVibeBadge(
        canvas: Canvas,
        rect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        // Tilted sticker pill
        canvas.save()
        canvas.rotate(-4f, rect.centerX(), rect.top + 18f * unit)
        val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol }
        val spText = createTextPaint(cfg, 11f * unit, Color.parseColor("#090A0F"), true).apply {
            textAlign = Paint.Align.CENTER
        }
        val tag = cfg.quoteAuthor.ifBlank { "ORIGIN 7" }.uppercase(ruLocale)
        val sw = spText.measureText(tag) + 20f * unit
        val sRect = RectF(rect.left, rect.top + 4f * unit, rect.left + sw, rect.top + 26f * unit)
        canvas.drawRoundRect(sRect, 11f * unit, 11f * unit, stickerPaint)
        canvas.drawText(tag, sRect.centerX(), sRect.centerY() + 4f * unit, spText)
        canvas.restore()

        val vibeTitle = cfg.quoteText.ifBlank { "FLOW STATE" }.uppercase(ruLocale)
        val words = vibeTitle.split(" ")
        val bigP = createTextPaint(cfg, 26f * unit, textCol, true)
        var y = rect.centerY() + 4f * unit
        words.take(2).forEach { w ->
            canvas.drawText(w, rect.left, y, bigP)
            y += 26f * unit
        }

        val footerP = createTextPaint(cfg, 11f * unit, accentCol, true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rect.right, rect.bottom - 2f * unit, footerP)
    }

    // 1. DIGITAL BENTO CLOCK
    private fun drawDigitalBentoClock(
        canvas: Canvas,
        rect: RectF,
        cfg: WidgetConfig,
        now: LocalDateTime,
        telemetry: DeviceTelemetry,
        unit: Float
    ) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val dayStr = formatCase(now.format(DateTimeFormatter.ofPattern("EEEE", ruLocale)), cfg)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(accentCol, 0.16f) }
        val badgeTextPaint = createTextPaint(cfg, 12f * unit, accentCol, true)
        val badgeLabel = dayStr.uppercase(ruLocale)
        val bw = badgeTextPaint.measureText(badgeLabel) + 18f * unit
        val bh = 22f * unit
        val pillLeft = when (cfg.textAlign) {
            WidgetAlign.LEFT -> rect.left
            WidgetAlign.CENTER -> rect.centerX() - bw / 2f
            WidgetAlign.RIGHT -> rect.right - bw
        }
        val pillRect = RectF(pillLeft, rect.top, pillLeft + bw, rect.top + bh)
        canvas.drawRoundRect(pillRect, bh / 2f, bh / 2f, pillPaint)
        badgeTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(badgeLabel, pillRect.centerX(), pillRect.centerY() + 4.2f * unit, badgeTextPaint)

        if (cfg.textAlign == WidgetAlign.LEFT && cfg.size != WidgetSize.SMALL) {
            val batPaint = createTextPaint(cfg, 12f * unit, subCol, false).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("⚡ ${telemetry.batteryPct}%", rect.right, rect.top + 15f * unit, batPaint)
        }

        val pattern = when {
            cfg.use24Hour && cfg.showSeconds -> "HH:mm:ss"
            cfg.use24Hour -> "HH:mm"
            cfg.showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        val timeStr = now.format(DateTimeFormatter.ofPattern(pattern))
        val baseTimeSize = when (cfg.size) {
            WidgetSize.PILL -> 34f
            WidgetSize.SMALL -> if (cfg.showSeconds) 34f else 46f
            WidgetSize.MEDIUM -> if (cfg.showSeconds) 46f else 62f
            WidgetSize.LARGE -> if (cfg.showSeconds) 52f else 72f
        } * unit
        val timePaint = createTextPaint(cfg, baseTimeSize, textCol, true)
        val measured = timePaint.measureText(timeStr)
        if (measured > rect.width() * 0.96f) {
            timePaint.textSize *= (rect.width() * 0.94f / measured)
        }
        val tx = alignedX(rect, cfg, timePaint)
        canvas.drawText(timeStr, tx, rect.centerY() + timePaint.textSize * 0.34f, timePaint)

        if (cfg.showDate) {
            val dateStr = formatCase(now.format(DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)), cfg)
            val datePaint = createTextPaint(cfg, 13.5f * unit, subCol, false)
            val dx = alignedX(rect, cfg, datePaint)
            canvas.drawText(dateStr, dx, rect.bottom - 8f * unit, datePaint)
        }

        val barRect = RectF(rect.left, rect.bottom - 2.8f * unit, rect.right, rect.bottom)
        canvas.drawRoundRect(barRect, 2f * unit, 2f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(subCol, 0.18f) })
        val progress = (now.hour * 60 + now.minute) / 1440f
        val fillRect = RectF(rect.left, barRect.top, rect.left + barRect.width() * progress.coerceIn(0.08f, 1f), barRect.bottom)
        canvas.drawRoundRect(fillRect, 2f * unit, 2f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
    }

    // 2. FLIP CLOCK
    private fun drawFlipClock(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val gap = 10f * unit
        val flapBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(175, 22, 25, 35) }
        val flapBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f * unit
            color = Color.argb(70, 255, 255, 255)
        }

        val hourVal = if (cfg.use24Hour) now.hour else ((now.hour + 11) % 12 + 1)
        val hh = String.format("%02d", hourVal)
        val mm = String.format("%02d", now.minute)

        val cardsCount = if (cfg.showSeconds && cfg.size != WidgetSize.SMALL) 3 else 2
        val cardW = (rect.width() - gap * (cardsCount - 1)) / cardsCount
        val cardH = min(rect.height() * 0.84f, cardW * 1.05f)
        val topY = rect.centerY() - cardH / 2f

        val values = if (cardsCount == 3) listOf(hh, mm, String.format("%02d", now.second)) else listOf(hh, mm)
        val labels = if (cardsCount == 3) listOf("HR", "MIN", "SEC") else listOf("HR", "MIN")

        values.forEachIndexed { i, v ->
            val left = rect.left + i * (cardW + gap)
            val cRect = RectF(left, topY, left + cardW, topY + cardH)
            canvas.drawRoundRect(cRect, 14f * unit, 14f * unit, flapBg)
            canvas.drawRoundRect(cRect, 14f * unit, 14f * unit, flapBorder)

            val numColor = if (i == values.lastIndex && cardsCount == 3) accentCol else textCol
            val numPaint = createTextPaint(cfg, cardH * 0.54f, numColor, true).apply { textAlign = Paint.Align.CENTER }
            val fm = numPaint.fontMetrics
            canvas.drawText(v, cRect.centerX(), cRect.centerY() - (fm.ascent + fm.descent) / 2f, numPaint)

            canvas.drawLine(cRect.left + 2f, cRect.centerY(), cRect.right - 2f, cRect.centerY(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(190, 8, 9, 13)
                strokeWidth = 2.2f * unit
            })

            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentCol
                textSize = 9.5f * unit
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
            }
            canvas.drawText(labels[i], cRect.left + 8f * unit, cRect.top + 14f * unit, lblPaint)
        }
    }

    // 3. ANALOG CLOCK
    private fun drawAnalogClock(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val dialRadius = min(rect.width(), rect.height()) * 0.46f
        val cx = if (cfg.size == WidgetSize.MEDIUM || cfg.size == WidgetSize.PILL) rect.left + dialRadius + 6f * unit else rect.centerX()
        val cy = rect.centerY()

        canvas.drawCircle(cx, cy, dialRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * unit
            color = applyAlpha(subCol, 0.3f)
        })

        val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6 - 90).toDouble())
            val isHour = i % 5 == 0
            val inner = dialRadius - (if (isHour) 9f else 4.5f) * unit
            tickPaint.strokeWidth = (if (isHour) 2.2f else 1.0f) * unit
            tickPaint.color = if (i == 0) accentCol else if (isHour) textCol else applyAlpha(subCol, 0.45f)
            canvas.drawLine(
                cx + cos(angle).toFloat() * inner, cy + sin(angle).toFloat() * inner,
                cx + cos(angle).toFloat() * (dialRadius - 1.5f * unit), cy + sin(angle).toFloat() * (dialRadius - 1.5f * unit),
                tickPaint
            )
        }

        val hourAngle = Math.toRadians(((now.hour % 12 + now.minute / 60f) * 30f - 90f).toDouble())
        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeCap = Paint.Cap.ROUND
            color = textCol
            strokeWidth = 4.2f * unit
        }
        canvas.drawLine(cx, cy, cx + cos(hourAngle).toFloat() * dialRadius * 0.52f, cy + sin(hourAngle).toFloat() * dialRadius * 0.52f, handPaint)

        val minAngle = Math.toRadians(((now.minute + now.second / 60f) * 6f - 90f).toDouble())
        handPaint.strokeWidth = 2.8f * unit
        canvas.drawLine(cx, cy, cx + cos(minAngle).toFloat() * dialRadius * 0.76f, cy + sin(minAngle).toFloat() * dialRadius * 0.76f, handPaint)

        val secAngle = Math.toRadians((now.second * 6f - 90f).toDouble())
        canvas.drawLine(
            cx - cos(secAngle).toFloat() * dialRadius * 0.18f, cy - sin(secAngle).toFloat() * dialRadius * 0.18f,
            cx + cos(secAngle).toFloat() * dialRadius * 0.84f, cy + sin(secAngle).toFloat() * dialRadius * 0.84f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeCap = Paint.Cap.ROUND
                color = accentCol
                strokeWidth = 1.6f * unit
            }
        )
        canvas.drawCircle(cx, cy, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })

        if (cfg.size == WidgetSize.MEDIUM || cfg.size == WidgetSize.PILL) {
            val infoX = cx + dialRadius + 18f * unit
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), infoX, cy - 4f * unit, createTextPaint(cfg, 26f * unit, textCol, true))
            canvas.drawText(
                now.format(DateTimeFormatter.ofPattern("EEE, d MMM", ruLocale)).uppercase(ruLocale),
                infoX, cy + 18f * unit, createTextPaint(cfg, 13f * unit, subCol, false)
            )
        }
    }

    // 4. DOT MATRIX CLOCK
    private val glyphs5x7 = mapOf(
        '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
        '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
        '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
        '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
        '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
        '6' to listOf("01110", "10000", "11110", "10001", "10001", "10001", "01110"),
        '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "01110"),
        ':' to listOf("000", "010", "010", "000", "010", "010", "000")
    )

    private fun drawDotMatrixClock(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)

        canvas.drawCircle(rect.left + 6f * unit, rect.top + 8f * unit, 5f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
        canvas.drawText("ORIGIN.DOT // LIVE", rect.left + 17f * unit, rect.top + 12f * unit, createTextPaint(cfg, 11f * unit, subCol, true))

        val timeText = now.format(DateTimeFormatter.ofPattern(if (cfg.use24Hour) "HH:mm" else "hh:mm"))
        val area = RectF(rect.left, rect.top + 22f * unit, rect.right, rect.bottom - 20f * unit)
        val matrices = timeText.map { glyphs5x7[it] ?: glyphs5x7['0']!! }
        val totalCols = matrices.sumOf { it[0].length } + (matrices.size - 1) * 2
        val cell = min(area.width() / totalCols, area.height() / 7f)
        val dotR = cell * 0.39f
        var startX = area.centerX() - (totalCols * cell) / 2f
        val startY = area.centerY() - (7 * cell) / 2f

        val onPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val offPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(24, 255, 255, 255) }

        timeText.forEachIndexed { idx, ch ->
            val grid = matrices[idx]
            onPaint.color = if (ch == ':') accentCol else textCol
            for (r in 0 until 7) {
                for (c in grid[r].indices) {
                    canvas.drawCircle(startX + (c + 0.5f) * cell, startY + (r + 0.5f) * cell, dotR, if (grid[r][c] == '1') onPaint else offPaint)
                }
            }
            startX += (grid[0].length + 2) * cell
        }

        val dots = 16
        val activeDots = ((now.second / 60f) * dots).roundToInt().coerceIn(1, dots)
        val spacing = rect.width() / dots
        for (i in 0 until dots) {
            canvas.drawCircle(
                rect.left + i * spacing + spacing / 2f,
                rect.bottom - 6f * unit,
                2.6f * unit,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (i < activeDots) accentCol else applyAlpha(subCol, 0.22f) }
            )
        }
    }

    // 5. X-PANEL
    private fun drawXPanel(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, telemetry: DeviceTelemetry, unit: Float) {
        if (cfg.size == WidgetSize.SMALL) {
            drawBatteryRadial(canvas, rect, cfg, telemetry, unit)
            return
        }
        if (cfg.size == WidgetSize.PILL) {
            drawAtomicCapsule(canvas, rect, cfg, now, telemetry, unit)
            return
        }

        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(42, 255, 255, 255) }
        val gap = 8f * unit

        val leftW = rect.width() * 0.44f
        val leftTile = RectF(rect.left, rect.top, rect.left + leftW, rect.bottom)
        canvas.drawRoundRect(leftTile, 14f * unit, 14f * unit, tilePaint)

        val ringR = min(leftTile.width(), leftTile.height()) * 0.28f
        val rcx = leftTile.centerX()
        val rcy = leftTile.top + ringR + 14f * unit
        drawArcGauge(canvas, rcx, rcy, ringR, telemetry.batteryPct / 100f, accentCol, subCol, 6f * unit)
        canvas.drawText("${telemetry.batteryPct}%", rcx, rcy + 5f * unit, createTextPaint(cfg, 14f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), rcx, leftTile.bottom - 22f * unit, createTextPaint(cfg, 20f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
        val devLabel = if (cfg.showDeviceInfo) telemetry.deviceName.take(16) else "ORIGIN X-PANEL"
        canvas.drawText(devLabel.uppercase(ruLocale), rcx, leftTile.bottom - 8f * unit, createTextPaint(cfg, 9.5f * unit, subCol, false).apply { textAlign = Paint.Align.CENTER })

        val rightLeft = leftTile.right + gap
        val rightH = (rect.height() - gap) / 2f
        val topRight = RectF(rightLeft, rect.top, rect.right, rect.top + rightH)
        val botRight = RectF(rightLeft, topRight.bottom + gap, rect.right, rect.bottom)
        canvas.drawRoundRect(topRight, 14f * unit, 14f * unit, tilePaint)
        canvas.drawRoundRect(botRight, 14f * unit, 14f * unit, tilePaint)

        drawMetricBar(canvas, topRight, "RAM ПАМЯТЬ", String.format(Locale.US, "%.1f/%.0f ГБ", telemetry.ramUsedGb, telemetry.ramTotalGb), telemetry.ramPct / 100f, accentCol, textCol, subCol, cfg, unit)
        drawMetricBar(canvas, botRight, "ХРАНИЛИЩЕ", "${telemetry.storageUsedGb}/${telemetry.storageTotalGb} ГБ", telemetry.storagePct / 100f, accentCol, textCol, subCol, cfg, unit)
    }

    private fun drawMetricBar(canvas: Canvas, box: RectF, label: String, valueText: String, progress: Float, accent: Int, textCol: Int, subCol: Int, cfg: WidgetConfig, unit: Float) {
        val p = 10f * unit
        canvas.drawText(label, box.left + p, box.top + p + 9f * unit, createTextPaint(cfg, 10f * unit, subCol, true))
        canvas.drawText(valueText, box.right - p, box.top + p + 9f * unit, createTextPaint(cfg, 12.5f * unit, textCol, true).apply { textAlign = Paint.Align.RIGHT })

        val barTop = box.bottom - p - 7f * unit
        val track = RectF(box.left + p, barTop, box.right - p, barTop + 6.5f * unit)
        canvas.drawRoundRect(track, 4f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(subCol, 0.24f) })
        val fill = RectF(track.left, track.top, track.left + track.width() * progress.coerceIn(0.06f, 1f), track.bottom)
        canvas.drawRoundRect(fill, 4f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
    }

    // 6. BATTERY RADIAL
    private fun drawBatteryRadial(canvas: Canvas, rect: RectF, cfg: WidgetConfig, telemetry: DeviceTelemetry, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val r = min(rect.width(), rect.height()) * 0.36f
        val cx = rect.centerX()
        val cy = rect.centerY() - 6f * unit
        drawArcGauge(canvas, cx, cy, r, telemetry.batteryPct / 100f, accentCol, subCol, 9f * unit)
        canvas.drawText("${telemetry.batteryPct}%", cx, cy + 9f * unit, createTextPaint(cfg, 26f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })

        val statusStr = if (telemetry.isCharging) "⚡ ЗАРЯДКА · ${telemetry.batteryTempC}°C" else "БАТАРЕЯ · ${telemetry.batteryTempC}°C"
        canvas.drawText(statusStr, cx, rect.bottom - 3f * unit, createTextPaint(cfg, 10.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER })
    }

    private fun drawArcGauge(canvas: Canvas, cx: Float, cy: Float, radius: Float, progress: Float, accent: Int, subCol: Int, stroke: Float) {
        val oval = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(oval, 135f, 270f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = applyAlpha(subCol, 0.22f)
        })
        canvas.drawArc(oval, 135f, 270f * progress.coerceIn(0.03f, 1f), false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
            color = accent
        })
    }

    // 7. CALENDAR MONTH
    private fun drawCalendarMonth(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val monthTitle = today.format(DateTimeFormatter.ofPattern("LLLL yyyy", ruLocale)).uppercase(ruLocale)
        canvas.drawText(monthTitle, rect.left, rect.top + 13f * unit, createTextPaint(cfg, 14f * unit, accentCol, true))

        val headers = if (cfg.mondayFirst) listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС") else listOf("ВС", "ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ")
        val gridTop = rect.top + 26f * unit
        val colW = rect.width() / 7f
        val rowH = (rect.bottom - gridTop) / 7f

        val wkPaint = createTextPaint(cfg, 9.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER }
        headers.forEachIndexed { idx, h ->
            canvas.drawText(h, rect.left + (idx + 0.5f) * colW, gridTop + rowH * 0.65f, wkPaint)
        }

        val ym = YearMonth.from(today)
        val firstDay = ym.atDay(1)
        val offset = if (cfg.mondayFirst) firstDay.dayOfWeek.value - 1 else firstDay.dayOfWeek.value % 7

        val dayPaint = createTextPaint(cfg, 11f * unit, textCol, false).apply { textAlign = Paint.Align.CENTER }
        for (day in 1..ym.lengthOfMonth()) {
            val cellIdx = offset + (day - 1)
            val cx = rect.left + ((cellIdx % 7) + 0.5f) * colW
            val cy = gridTop + ((cellIdx / 7) + 1.55f) * rowH

            if (day == today.dayOfMonth) {
                val r = min(colW, rowH) * 0.44f
                canvas.drawCircle(cx, cy - 3.5f * unit, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
                canvas.drawText(day.toString(), cx, cy, createTextPaint(cfg, 11f * unit, Color.parseColor("#0B0C10"), true).apply { textAlign = Paint.Align.CENTER })
            } else {
                canvas.drawText(day.toString(), cx, cy, dayPaint)
            }
        }
    }

    // 8. CALENDAR CARD
    private fun drawCalendarCard(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText(today.format(DateTimeFormatter.ofPattern("EEEE", ruLocale)).uppercase(ruLocale), rect.left, rect.top + 12f * unit, createTextPaint(cfg, 12f * unit, accentCol, true))
        canvas.drawText(today.dayOfMonth.toString(), rect.left, rect.centerY() + 18f * unit, createTextPaint(cfg, 52f * unit, textCol, true))
        canvas.drawText(formatCase(today.format(DateTimeFormatter.ofPattern("MMMM yyyy", ruLocale)), cfg), rect.left, rect.bottom - 4f * unit, createTextPaint(cfg, 13f * unit, subCol, false))

        if (cfg.size != WidgetSize.SMALL) {
            val stripLeft = rect.left + rect.width() * 0.42f
            val days = (-2..4).map { today.plusDays(it.toLong()) }
            val slotW = (rect.right - stripLeft) / days.size
            days.forEachIndexed { idx, d ->
                val cx = stripLeft + (idx + 0.5f) * slotW
                val isToday = d == today
                if (isToday) {
                    val pill = RectF(cx - slotW * 0.42f, rect.centerY() - 24f * unit, cx + slotW * 0.42f, rect.centerY() + 24f * unit)
                    canvas.drawRoundRect(pill, 10f * unit, 10f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
                }
                val lblCol = if (isToday) Color.parseColor("#0B0C10") else subCol
                val numCol = if (isToday) Color.parseColor("#0B0C10") else textCol
                canvas.drawText(d.format(DateTimeFormatter.ofPattern("EE", ruLocale)).uppercase(ruLocale).take(2), cx, rect.centerY() - 6f * unit, createTextPaint(cfg, 9.5f * unit, lblCol, true).apply { textAlign = Paint.Align.CENTER })
                canvas.drawText(d.dayOfMonth.toString(), cx, rect.centerY() + 14f * unit, createTextPaint(cfg, 12.5f * unit, numCol, true).apply { textAlign = Paint.Align.CENTER })
            }
        }
    }

    // 9. WEATHER
    private fun formatTemp(tempC: Int, useCelsius: Boolean): String {
        val v = if (useCelsius) tempC else (tempC * 9f / 5f + 32f).roundToInt()
        val unitSym = if (useCelsius) "°C" else "°F"
        return "${if (v > 0) "+$v" else "$v"}$unitSym"
    }

    private fun conditionLabelRu(cond: String): String = when (cond) {
        "SUNNY" -> "Ясно"
        "PARTLY_CLOUDY" -> "Облачно с проясн."
        "RAIN" -> "Дождь"
        "SNOW" -> "Снегопад"
        "STORM" -> "Гроза"
        "NIGHT" -> "Ясная ночь"
        else -> "Переменная обл."
    }

    private fun drawWeatherIcon(canvas: Canvas, cx: Float, cy: Float, r: Float, cond: String, accent: Int, textCol: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (cond) {
            "SUNNY" -> {
                p.color = accent
                canvas.drawCircle(cx, cy, r * 0.55f, p)
                p.strokeWidth = r * 0.14f
                p.strokeCap = Paint.Cap.ROUND
                for (i in 0 until 8) {
                    val a = Math.toRadians((i * 45).toDouble())
                    canvas.drawLine(cx + cos(a).toFloat() * r * 0.72f, cy + sin(a).toFloat() * r * 0.72f, cx + cos(a).toFloat() * r * 0.96f, cy + sin(a).toFloat() * r * 0.96f, p)
                }
            }
            "SNOW", "RAIN", "STORM" -> {
                p.color = textCol
                canvas.drawRoundRect(RectF(cx - r * 0.75f, cy - r * 0.35f, cx + r * 0.75f, cy + r * 0.25f), r * 0.3f, r * 0.3f, p)
                canvas.drawCircle(cx - r * 0.22f, cy - r * 0.38f, r * 0.36f, p)
                canvas.drawCircle(cx + r * 0.24f, cy - r * 0.28f, r * 0.28f, p)
                p.color = accent
                p.strokeWidth = r * 0.14f
                p.strokeCap = Paint.Cap.ROUND
                for (i in -1..1) {
                    val x = cx + i * r * 0.36f
                    if (cond == "SNOW") canvas.drawCircle(x, cy + r * 0.58f, r * 0.11f, p)
                    else canvas.drawLine(x, cy + r * 0.42f, x - r * 0.1f, cy + r * 0.72f, p)
                }
            }
            else -> {
                p.color = accent
                canvas.drawCircle(cx + r * 0.25f, cy - r * 0.28f, r * 0.38f, p)
                p.color = textCol
                canvas.drawRoundRect(RectF(cx - r * 0.78f, cy - r * 0.22f, cx + r * 0.68f, cy + r * 0.38f), r * 0.3f, r * 0.3f, p)
                canvas.drawCircle(cx - r * 0.22f, cy - r * 0.26f, r * 0.34f, p)
            }
        }
    }

    private fun drawWeatherForecast(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText(cfg.weatherCity.uppercase(ruLocale), rect.left, rect.top + 13f * unit, createTextPaint(cfg, 13f * unit, accentCol, true))
        canvas.drawText(formatTemp(cfg.weatherTempC, cfg.useCelsius), rect.left, rect.centerY() + 14f * unit, createTextPaint(cfg, 44f * unit, textCol, true))
        canvas.drawText(conditionLabelRu(cfg.weatherCondition), rect.left, rect.bottom - 5f * unit, createTextPaint(cfg, 12.5f * unit, subCol, false))
        drawWeatherIcon(canvas, rect.right - 34f * unit, rect.top + 34f * unit, 26f * unit, cfg.weatherCondition, accentCol, textCol)

        if (cfg.size != WidgetSize.SMALL && cfg.size != WidgetSize.PILL) {
            val baseHour = now.hour
            val rightStart = rect.left + rect.width() * 0.54f
            val slotW = (rect.right - rightStart) / 3f
            for (i in 0 until 3) {
                val hx = rightStart + (i + 0.5f) * slotW
                val hr = String.format("%02d:00", (baseHour + (i + 1) * 3) % 24)
                val tDelta = cfg.weatherTempC + (if (i == 1) 1 else -i)
                canvas.drawText(hr, hx, rect.bottom - 22f * unit, createTextPaint(cfg, 10f * unit, subCol, false).apply { textAlign = Paint.Align.CENTER })
                canvas.drawText(formatTemp(tDelta, cfg.useCelsius), hx, rect.bottom - 5f * unit, createTextPaint(cfg, 12.5f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
            }
        }
    }

    private fun drawWeatherMinimal(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        drawWeatherIcon(canvas, rect.left + 22f * unit, rect.top + 22f * unit, 20f * unit, cfg.weatherCondition, accentCol, textCol)
        canvas.drawText(cfg.weatherCity, rect.right, rect.top + 16f * unit, createTextPaint(cfg, 11.5f * unit, subCol, true).apply { textAlign = Paint.Align.RIGHT })
        canvas.drawText(formatTemp(cfg.weatherTempC, cfg.useCelsius), rect.left, rect.bottom - 22f * unit, createTextPaint(cfg, 38f * unit, textCol, true))
        canvas.drawText("${now.format(DateTimeFormatter.ofPattern("HH:mm"))} · ${conditionLabelRu(cfg.weatherCondition)}", rect.left, rect.bottom - 4f * unit, createTextPaint(cfg, 12f * unit, accentCol, true))
    }

    // 10. POLAROID & PHOTO FRAME
    private fun drawPhotoPolaroid(canvas: Canvas, cardRect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val framePad = 12f * unit
        val bottomCaptionH = 42f * unit
        val photoRect = RectF(cardRect.left + framePad, cardRect.top + framePad, cardRect.right - framePad, cardRect.bottom - bottomCaptionH)
        val clip = Path().apply { addRoundRect(photoRect, 12f * unit, 12f * unit, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        drawPhotoOrArtwork(canvas, photoRect, cfg.photoPath, cfg.photoArtworkId, accentCol)
        if (cfg.showDateStamp) {
            val stampPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FF8A3D")
                textSize = 10.5f * unit
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textAlign = Paint.Align.RIGHT
                setShadowLayer(4f, 0f, 1f, Color.BLACK)
            }
            canvas.drawText(today.format(DateTimeFormatter.ofPattern("''yy MM dd")), photoRect.right - 8f * unit, photoRect.bottom - 8f * unit, stampPaint)
        }
        canvas.restore()

        canvas.drawText(formatCase(cfg.photoCaption.ifBlank { "KROMA POLAROID" }, cfg), photoRect.left + 2f * unit, cardRect.bottom - 15f * unit, createTextPaint(cfg, 13f * unit, textCol, true))
        canvas.drawCircle(photoRect.right - 6f * unit, cardRect.bottom - 19f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
    }

    private fun drawPhotoFrame(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val pillH = 28f * unit
        val pillRect = RectF(rect.left, rect.bottom - pillH, rect.right, rect.bottom)
        canvas.drawRoundRect(pillRect, 14f * unit, 14f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(175, 10, 12, 18) })
        canvas.drawText(cfg.photoCaption.ifBlank { "ORIGIN FRAME" }, pillRect.left + 12f * unit, pillRect.centerY() + 4f * unit, createTextPaint(cfg, 11.5f * unit, Color.WHITE, true))
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), pillRect.right - 12f * unit, pillRect.centerY() + 4f * unit, createTextPaint(cfg, 11.5f * unit, accentCol, true).apply { textAlign = Paint.Align.RIGHT })
    }

    // 11. COUNTDOWN
    private fun drawCountdown(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val target = runCatching { LocalDate.parse(cfg.eventDateIso) }.getOrDefault(today.plusDays(30))
        val rawDiff = ChronoUnit.DAYS.between(today, target)
        val daysVal = if (cfg.countUpMode) abs(ChronoUnit.DAYS.between(target, today)) else rawDiff.coerceAtLeast(0)

        canvas.drawText(if (cfg.countUpMode) "ДНЕЙ ПРОШЛО" else "ОСТАЛОСЬ ДНЕЙ", rect.left, rect.top + 11f * unit, createTextPaint(cfg, 10.5f * unit, accentCol, true))
        canvas.drawText(formatCase(cfg.eventTitle, cfg), rect.left, rect.top + 30f * unit, createTextPaint(cfg, 15f * unit, textCol, true))
        canvas.drawText("$daysVal", rect.left, rect.bottom - 18f * unit, createTextPaint(cfg, 46f * unit, textCol, true))
        canvas.drawText(target.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), rect.right, rect.bottom - 14f * unit, createTextPaint(cfg, 11f * unit, subCol, false).apply { textAlign = Paint.Align.RIGHT })

        val bar = RectF(rect.left, rect.bottom - 5f * unit, rect.right, rect.bottom)
        canvas.drawRoundRect(bar, 3f * unit, 3f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(subCol, 0.22f) })
        val pct = (1f - (daysVal.coerceAtMost(365) / 365f)).coerceIn(0.12f, 1f)
        canvas.drawRoundRect(RectF(bar.left, bar.top, bar.left + bar.width() * pct, bar.bottom), 3f * unit, 3f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
    }

    // 12. QUOTE & CHECKLIST
    private fun drawQuoteEditorial(canvas: Canvas, rect: RectF, cfg: WidgetConfig, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText("“", rect.left, rect.top + 24f * unit, createTextPaint(cfg, 36f * unit, accentCol, true))
        val bodyPaint = createTextPaint(cfg, 14.5f * unit, textCol, false)
        val lines = wrapText(formatCase(cfg.quoteText, cfg), bodyPaint, rect.width())
        var y = rect.top + 38f * unit
        lines.take(if (cfg.size == WidgetSize.SMALL) 3 else 4).forEach { line ->
            canvas.drawText(line, rect.left, y, bodyPaint)
            y += bodyPaint.textSize * 1.28f
        }
        canvas.drawText("— ${cfg.quoteAuthor.uppercase(ruLocale)}", rect.left, rect.bottom - 4f * unit, createTextPaint(cfg, 10.5f * unit, subCol, true))
    }

    private fun drawNotesChecklist(canvas: Canvas, rect: RectF, cfg: WidgetConfig, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val doneCount = cfg.checklistItems.count { it.startsWith("1|") }
        canvas.drawText("ЗАДАЧИ BENTO · $doneCount/${cfg.checklistItems.size}", rect.left, rect.top + 13f * unit, createTextPaint(cfg, 13f * unit, accentCol, true))

        val maxItems = if (cfg.size == WidgetSize.LARGE) 5 else 3
        var y = rect.top + 34f * unit
        val rowStep = (rect.height() - 28f * unit) / maxItems.coerceAtLeast(1)

        cfg.checklistItems.take(maxItems).forEach { raw ->
            val checked = raw.startsWith("1|")
            val label = raw.substringAfter("|", raw)
            val boxR = RectF(rect.left, y - 11f * unit, rect.left + 14f * unit, y + 3f * unit)
            if (checked) {
                canvas.drawRoundRect(boxR, 4f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })
                val ck = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2f * unit
                    color = Color.parseColor("#0B0C10")
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawLine(boxR.left + 3f * unit, boxR.centerY(), boxR.centerX() - 0.5f * unit, boxR.bottom - 3f * unit, ck)
                canvas.drawLine(boxR.centerX() - 0.5f * unit, boxR.bottom - 3f * unit, boxR.right - 2.5f * unit, boxR.top + 3.5f * unit, ck)
            } else {
                canvas.drawRoundRect(boxR, 4f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f * unit
                    color = subCol
                })
            }
            val itemPaint = createTextPaint(cfg, 12.5f * unit, if (checked) subCol else textCol, false)
            if (checked) itemPaint.flags = itemPaint.flags or Paint.STRIKE_THRU_TEXT_FLAG
            canvas.drawText(label.take(32), boxR.right + 9f * unit, y, itemPaint)
            y += rowStep.coerceAtMost(28f * unit)
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) current = candidate
            else {
                if (current.isNotEmpty()) lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return lines
    }

    fun renderThemeWallpaper(artworkId: String, accentHex: String, width: Int = 1080, height: Int = 2400): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
        drawPhotoOrArtwork(canvas, rect, "", artworkId, parseColorSafe(accentHex))
        drawProceduralPattern(canvas, rect, "bento_grid", parseColorSafe(accentHex), 2.5f)
        return bmp
    }
}
