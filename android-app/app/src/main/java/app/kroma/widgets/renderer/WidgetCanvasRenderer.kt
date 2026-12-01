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
            "pure_backdrop" -> Unit
            "stacked_duo_clock" -> drawStackedDuoClock(canvas, contentRect, cardRect, config, now, telemetry, unit)
            "clock_word_ru" -> drawWordClockRu(canvas, contentRect, config, now, unit)
            "clock_orbital_rings" -> drawOrbitalRingsClock(canvas, contentRect, config, now, unit)
            "frosted_ring_status" -> drawFrostedRingStatus(canvas, contentRect, config, now, telemetry, unit)
            "origin_liquid_clock" -> drawOriginLiquidClock(canvas, contentRect, config, now, telemetry, unit)
            "origin_music_vinyl" -> drawOriginMusicVinyl(canvas, contentRect, config, now, unit)
            "origin_zen_sphere" -> drawOriginZenSphere(canvas, contentRect, config, now, telemetry, unit)
            "atomic_capsule" -> drawAtomicCapsule(canvas, contentRect, config, now, telemetry, unit)
            "origin_vibe_badge" -> drawOriginVibeBadge(canvas, contentRect, config, now, unit)
            "flip_retro" -> drawFlipClock(canvas, contentRect, config, now, unit)
            "analog_swiss" -> drawAnalogClock(canvas, contentRect, config, now, unit)
            "dot_matrix" -> drawDotMatrixClock(canvas, contentRect, config, now, unit)
            "xpanel_command" -> drawXPanel(canvas, contentRect, config, now, telemetry, unit)
            "xpanel_equalizer" -> drawXPanelEqualizer(canvas, contentRect, config, telemetry, unit)
            "battery_ecosystem" -> drawBatteryEcosystem(canvas, contentRect, config, telemetry, unit)
            "battery_radial" -> drawBatteryRadial(canvas, contentRect, config, telemetry, unit)
            "calendar_month" -> drawCalendarMonth(canvas, contentRect, config, now.toLocalDate(), unit)
            "calendar_card" -> drawCalendarCard(canvas, contentRect, config, now.toLocalDate(), unit)
            "calendar_agenda" -> drawCalendarAgenda(canvas, contentRect, config, now.toLocalDate(), unit)
            "calendar_year_dots" -> drawCalendarYearDots(canvas, contentRect, config, now.toLocalDate(), unit)
            "weather_forecast" -> drawWeatherForecast(canvas, contentRect, config, now, unit)
            "weather_minimal" -> drawWeatherMinimal(canvas, contentRect, config, now, unit)
            "weather_sun_arc" -> drawWeatherSunArc(canvas, contentRect, config, now, unit)
            "weather_duo_giant" -> drawWeatherDuoGiant(canvas, contentRect, config, unit)
            "photo_polaroid" -> drawPhotoPolaroid(canvas, cardRect, config, now.toLocalDate(), unit)
            "photo_film_strip" -> drawPhotoFilmStrip(canvas, cardRect, config, now, unit)
            "photo_vinyl_sleeve" -> drawPhotoVinylSleeve(canvas, contentRect, config, unit)
            "photo_frame" -> drawPhotoFrame(canvas, contentRect, config, now, unit)
            "countdown_event" -> drawCountdown(canvas, contentRect, config, now.toLocalDate(), unit)
            "countdown_ring" -> drawCountdownRing(canvas, contentRect, config, now.toLocalDate(), unit)
            "countdown_board" -> drawCountdownBoard(canvas, contentRect, config, now, unit)
            "quote_editorial" -> drawQuoteEditorial(canvas, contentRect, config, unit)
            "quote_terminal" -> drawQuoteTerminal(canvas, contentRect, config, now, unit)
            "quote_habit_week" -> drawQuoteHabitWeek(canvas, contentRect, config, now.toLocalDate(), unit)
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
        val accent = parseColorSafe(cfg.accentColorHex, Color.parseColor("#D4FF33"))
        val hasCustomPhoto = cfg.photoPath.isNotBlank() && File(cfg.photoPath).exists()

        // If user inserted a custom background photo, render it first under ANY surface mode!
        if (hasCustomPhoto && cfg.bgMode != BgMode.PHOTO) {
            drawPhotoOrArtwork(canvas, rect, cfg.photoPath, cfg.photoArtworkId, accent)
            if (cfg.bgDimming > 0.01f) {
                canvas.drawRect(rect, Paint().apply {
                    color = applyAlpha(Color.BLACK, cfg.bgDimming)
                })
            }
        }

        val effectiveOpacity = if (hasCustomPhoto && cfg.bgMode != BgMode.PHOTO) {
            (cfg.bgOpacity * 0.48f).coerceIn(0.18f, 0.65f)
        } else {
            cfg.bgOpacity
        }

        val bg1 = applyAlpha(parseColorSafe(cfg.bgColorHex, Color.parseColor("#12141C")), effectiveOpacity)
        val bg2 = applyAlpha(parseColorSafe(cfg.bgColor2Hex, Color.parseColor("#1E2436")), effectiveOpacity)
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
                val glassAlpha = effectiveOpacity.coerceIn(0.20f, 0.92f)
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
            "matte_obsidian" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#1A1C21"), Color.parseColor("#101114"), Color.parseColor("#08090B")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.22f, rect.top + rect.height() * 0.22f,
                    max(rect.width(), rect.height()) * 0.75f,
                    Color.argb(28, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_graphite" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#383B44"), Color.parseColor("#25282F"), Color.parseColor("#191B20")),
                    floatArrayOf(0f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.30f, rect.top + rect.height() * 0.25f,
                    max(rect.width(), rect.height()) * 0.8f,
                    Color.argb(34, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_titanium" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#646974"), Color.parseColor("#4A4F59"), Color.parseColor("#353941")),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
                p.shader = RadialGradient(
                    rect.left + rect.width() * 0.2f, rect.top + rect.height() * 0.2f,
                    max(rect.width(), rect.height()) * 0.7f,
                    Color.argb(45, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_porcelain" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#F5F4F0"), Color.parseColor("#E8E6E0"), Color.parseColor("#DAD7CF")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_nordic_fog" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#737E8C"), Color.parseColor("#545E6B"), Color.parseColor("#3E4651")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_sage" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#445048"), Color.parseColor("#2D3630"), Color.parseColor("#1D231F")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_espresso" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#453934"), Color.parseColor("#2C2421"), Color.parseColor("#1B1715")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
            }
            "matte_velvet_indigo" -> {
                p.shader = LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    intArrayOf(Color.parseColor("#2F334A"), Color.parseColor("#1E2131"), Color.parseColor("#12141E")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(rect, p)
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
            "mono_rings" -> {
                val r = min(zone.width(), zone.height()) * 0.38f
                val cx = zone.centerX()
                val cy = zone.centerY()
                val ringStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1.3f * unit
                    color = applyAlpha(accent, 0.42f)
                }
                canvas.drawCircle(cx, cy, r, ringStroke)
                ringStroke.color = applyAlpha(accent, 0.22f)
                canvas.drawCircle(cx, cy, r * 0.66f, ringStroke)
                ringStroke.color = applyAlpha(accent, 0.14f)
                canvas.drawLine(cx - r * 1.18f, cy, cx + r * 1.18f, cy, ringStroke)
                canvas.drawLine(cx, cy - r * 1.18f, cx, cy + r * 1.18f, ringStroke)
                canvas.drawCircle(cx, cy, 3.2f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = applyAlpha(accent, 0.72f)
                })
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

    // 13. NEW EXPANDED TEMPLATES ACROSS ALL 8 CATEGORIES
    private fun drawOriginMusicVinyl(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val discR = min(rect.height() * 0.46f, rect.width() * 0.24f)
        val cx = rect.left + discR + 4f * unit
        val cy = rect.centerY()

        // Vinyl disc grooves
        canvas.drawCircle(cx, cy, discR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#090B10") })
        for (i in 1..3) {
            canvas.drawCircle(cx, cy, discR * (0.90f - i * 0.13f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.1f * unit
                color = Color.argb(46, 255, 255, 255)
            })
        }
        // Center album art (supports user's custom photo!)
        val artR = discR * 0.44f
        val artClip = Path().apply { addCircle(cx, cy, artR, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(artClip)
        drawPhotoOrArtwork(canvas, RectF(cx - artR, cy - artR, cx + artR, cy + artR), cfg.photoPath, cfg.photoArtworkId, accentCol)
        canvas.restore()
        canvas.drawCircle(cx, cy, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#090B10") })

        val infoLeft = cx + discR + 14f * unit
        if (infoLeft < rect.right - 20f * unit) {
            canvas.drawText(cfg.quoteAuthor.ifBlank { "ATOMIC AUDIO" }.uppercase(ruLocale), infoLeft, rect.top + 13f * unit, createTextPaint(cfg, 9.5f * unit, accentCol, true))
            canvas.drawText(cfg.quoteText.ifBlank { "MIDNIGHT CITY" }.take(18), infoLeft, rect.centerY() - 2f * unit, createTextPaint(cfg, 16f * unit, textCol, true))

            // Equalizer waveform bars
            val bars = 14
            val barW = 3.2f * unit
            val gap = ((rect.right - infoLeft) - bars * barW) / bars.coerceAtLeast(1)
            for (i in 0 until bars) {
                val hRatio = 0.28f + 0.72f * abs(sin((i * 0.65f + now.second * 0.25f).toDouble())).toFloat()
                val bh = 18f * unit * hRatio
                val bx = infoLeft + i * (barW + gap)
                val by = rect.bottom - 6f * unit
                canvas.drawRoundRect(
                    RectF(bx, by - bh, bx + barW, by),
                    2f * unit, 2f * unit,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (i % 3 == 0) accentCol else applyAlpha(textCol, 0.72f) }
                )
            }
        }
    }

    private fun drawOriginZenSphere(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, telemetry: DeviceTelemetry, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val r = min(rect.width(), rect.height()) * 0.34f
        val cx = rect.centerX()
        val cy = rect.centerY() - 8f * unit

        canvas.drawCircle(cx, cy, r * 1.18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r * 1.2f, applyAlpha(accentCol, 0.42f), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, Color.argb(210, 255, 255, 255), applyAlpha(accentCol, 0.65f), Shader.TileMode.CLAMP)
        })
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), cx, cy + 6f * unit, createTextPaint(cfg, 18f * unit, Color.parseColor("#090B10"), true).apply { textAlign = Paint.Align.CENTER })
        val label = "${cfg.quoteText.ifBlank { "БАЛАНС" }} · ${telemetry.batteryPct}%"
        canvas.drawText(label.uppercase(ruLocale), cx, rect.bottom - 3f * unit, createTextPaint(cfg, 10f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER })
    }

    private fun drawWordClockRu(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val dimCol = applyAlpha(parseColorSafe(cfg.subtextColorHex), 0.36f)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val h12 = now.hour % 12
        val m = now.minute
        val hourWords = listOf("ДВЕНАДЦАТЬ", "ЧАС", "ДВА", "ТРИ", "ЧЕТЫРЕ", "ПЯТЬ", "ШЕСТЬ", "СЕМЬ", "ВОСЕМЬ", "ДЕВЯТЬ", "ДЕСЯТЬ", "ОДИННАДЦАТЬ")
        val activeHour = hourWords[h12]
        val activeMinBucket = when {
            m < 10 -> "РОВНО"
            m < 20 -> "ДЕСЯТЬ"
            m < 30 -> "ДВАДЦАТЬ"
            m < 40 -> "ТРИДЦАТЬ"
            m < 50 -> "СОРОК"
            else -> "ПЯТЬДЕСЯТ"
        }

        val rows = listOf(
            listOf("СЕЙЧАС" to true, "ВРЕМЯ" to false, activeHour to true),
            listOf("ДВА" to (h12 == 2), "ПЯТЬ" to (h12 == 5), "СЕМЬ" to (h12 == 7), "ЧАСОВ" to true),
            listOf(activeMinBucket to true, "ПЯТНАДЦАТЬ" to false),
            listOf("МИНУТ" to (m >= 10), String.format("%02d:%02d", now.hour, now.minute) to true)
        )

        val rowStep = rect.height() / rows.size
        rows.forEachIndexed { rIdx, tokens ->
            var x = rect.left
            val y = rect.top + (rIdx + 0.74f) * rowStep
            val sz = if (cfg.size == WidgetSize.SMALL) 11.5f else 14.5f
            tokens.forEach { (word, lit) ->
                val col = if (lit) (if (rIdx == 0 && word == "СЕЙЧАС" || word.contains(":")) accentCol else textCol) else dimCol
                val p = createTextPaint(cfg, sz * unit, col, lit)
                if (x + p.measureText(word) <= rect.right + 4f) {
                    canvas.drawText(word, x, y, p)
                    x += p.measureText("$word  ")
                }
            }
        }
    }

    private fun drawOrbitalRingsClock(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val cx = rect.centerX()
        val cy = rect.centerY()
        val maxR = min(rect.width(), rect.height()) * 0.46f
        val progresses = listOf(
            (now.second / 60f).coerceIn(0.05f, 1f) to maxR,
            (now.minute / 60f).coerceIn(0.05f, 1f) to maxR * 0.76f,
            ((now.hour % 12) / 12f).coerceIn(0.08f, 1f) to maxR * 0.52f
        )

        progresses.forEachIndexed { idx, (prog, r) ->
            val oval = RectF(cx - r, cy - r, cx + r, cy + r)
            val stroke = 4.8f * unit
            canvas.drawArc(oval, -90f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                color = applyAlpha(subCol, 0.18f)
            })
            val col = if (idx == 0) accentCol else if (idx == 1) textCol else applyAlpha(accentCol, 0.72f)
            canvas.drawArc(oval, -90f, 360f * prog, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = stroke
                strokeCap = Paint.Cap.ROUND
                color = col
            })
        }

        canvas.drawText(
            now.format(DateTimeFormatter.ofPattern("HH:mm")),
            cx, cy + 5f * unit,
            createTextPaint(cfg, 16f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER }
        )
    }

    private fun drawXPanelEqualizer(canvas: Canvas, rect: RectF, cfg: WidgetConfig, telemetry: DeviceTelemetry, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText("SYS.SPECTRUM // 120HZ", rect.left, rect.top + 11f * unit, createTextPaint(cfg, 10f * unit, accentCol, true))

        val cols = listOf(
            "BAT" to (telemetry.batteryPct / 100f),
            "RAM" to (telemetry.ramPct / 100f),
            "ROM" to (telemetry.storagePct / 100f),
            "TMP" to ((telemetry.batteryTempC / 50f).coerceIn(0.2f, 0.95f))
        )
        val topArea = rect.top + 20f * unit
        val botArea = rect.bottom - 16f * unit
        val colW = rect.width() / cols.size
        val segments = 8

        cols.forEachIndexed { idx, (lbl, pct) ->
            val left = rect.left + idx * colW + colW * 0.18f
            val right = rect.left + (idx + 1) * colW - colW * 0.18f
            val segH = (botArea - topArea) / segments
            val litCount = (pct * segments).roundToInt().coerceIn(1, segments)
            for (s in 0 until segments) {
                val syBottom = botArea - s * segH
                val syTop = syBottom - segH * 0.70f
                val active = s < litCount
                canvas.drawRoundRect(
                    RectF(left, syTop, right, syBottom),
                    3f * unit, 3f * unit,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (active) (if (s >= segments - 2) accentCol else textCol) else applyAlpha(subCol, 0.18f)
                    }
                )
            }
            canvas.drawText(lbl, (left + right) / 2f, rect.bottom - 2f * unit, createTextPaint(cfg, 9.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER })
        }
    }

    private fun drawBatteryEcosystem(canvas: Canvas, rect: RectF, cfg: WidgetConfig, telemetry: DeviceTelemetry, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val devices = listOf(
            "📱" to telemetry.batteryPct,
            "🎧" to 94,
            "⌚" to 76,
            "🔋" to 100
        )
        val cols = if (rect.width() > rect.height() * 1.4f) 4 else 2
        val rows = if (cols == 4) 1 else 2
        val cellW = rect.width() / cols
        val cellH = rect.height() / rows

        devices.forEachIndexed { i, (icon, pct) ->
            val c = i % cols
            val r = i / cols
            val cx = rect.left + (c + 0.5f) * cellW
            val cy = rect.top + (r + 0.5f) * cellH
            val rad = min(cellW, cellH) * 0.34f
            drawArcGauge(canvas, cx, cy - 3f * unit, rad, pct / 100f, accentCol, subCol, 4.8f * unit)
            canvas.drawText(icon, cx, cy + 2f * unit, createTextPaint(cfg, 13f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
            canvas.drawText("$pct%", cx, cy + rad + 9f * unit, createTextPaint(cfg, 9.5f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
        }
    }

    private fun drawCalendarAgenda(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val splitX = rect.left + rect.width() * 0.34f
        canvas.drawText(today.format(DateTimeFormatter.ofPattern("EEE", ruLocale)).uppercase(ruLocale), rect.left, rect.top + 13f * unit, createTextPaint(cfg, 11.5f * unit, accentCol, true))
        canvas.drawText(today.dayOfMonth.toString(), rect.left, rect.centerY() + 18f * unit, createTextPaint(cfg, 44f * unit, textCol, true))
        canvas.drawText(today.format(DateTimeFormatter.ofPattern("MMM", ruLocale)).uppercase(ruLocale), rect.left, rect.bottom - 4f * unit, createTextPaint(cfg, 11f * unit, subCol, true))

        val events = listOf(
            "10:00" to "Фокус-сессия и дизайн",
            "14:30" to "Синхронизация проекта",
            "19:00" to "Тренировка / Отдых"
        )
        var y = rect.top + 16f * unit
        val step = (rect.height() - 10f * unit) / events.size
        events.forEachIndexed { idx, (tm, title) ->
            val barCol = if (idx == 0) accentCol else applyAlpha(accentCol, 0.45f)
            canvas.drawRoundRect(RectF(splitX, y - 10f * unit, splitX + 3.5f * unit, y + 10f * unit), 2f * unit, 2f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = barCol })
            canvas.drawText(tm, splitX + 10f * unit, y - 1f * unit, createTextPaint(cfg, 9.5f * unit, accentCol, true))
            canvas.drawText(title.take(20), splitX + 10f * unit, y + 11f * unit, createTextPaint(cfg, 11.5f * unit, textCol, true))
            y += step
        }
    }

    private fun drawCalendarYearDots(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val dayOfYear = today.dayOfYear
        val totalDays = if (today.isLeapYear) 366 else 365
        val pct = ((dayOfYear.toFloat() / totalDays) * 100f).roundToInt()

        canvas.drawText("${today.year} · ДЕНЬ $dayOfYear/$totalDays", rect.left, rect.top + 11f * unit, createTextPaint(cfg, 10.5f * unit, textCol, true))
        canvas.drawText("$pct%", rect.right, rect.top + 11f * unit, createTextPaint(cfg, 11f * unit, accentCol, true).apply { textAlign = Paint.Align.RIGHT })

        val cols = if (rect.width() > rect.height() * 1.4f) 31 else 20
        val rows = ceil(totalDays / cols.toFloat()).toInt()
        val gridTop = rect.top + 20f * unit
        val cw = rect.width() / cols
        val ch = (rect.bottom - gridTop) / rows
        val r = min(cw, ch) * 0.34f

        for (d in 1..totalDays) {
            val idx = d - 1
            val cx = rect.left + (idx % cols + 0.5f) * cw
            val cy = gridTop + (idx / cols + 0.5f) * ch
            val col = when {
                d < dayOfYear -> accentCol
                d == dayOfYear -> Color.WHITE
                else -> applyAlpha(subCol, 0.24f)
            }
            canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
        }
    }

    private fun drawWeatherSunArc(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText("${cfg.weatherCity.uppercase(ruLocale)} · ${conditionLabelRu(cfg.weatherCondition)}", rect.left, rect.top + 12f * unit, createTextPaint(cfg, 10.5f * unit, subCol, true))
        canvas.drawText(formatTemp(cfg.weatherTempC, cfg.useCelsius), rect.right, rect.top + 22f * unit, createTextPaint(cfg, 24f * unit, textCol, true).apply { textAlign = Paint.Align.RIGHT })

        // Horizon sun arc
        val arcRect = RectF(rect.left + 14f * unit, rect.centerY() - 12f * unit, rect.right - 14f * unit, rect.bottom + 26f * unit)
        canvas.drawArc(arcRect, 180f, 180f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f * unit
            color = applyAlpha(accentCol, 0.55f)
        })
        val dayProg = ((now.hour * 60 + now.minute) / 1440f).coerceIn(0.1f, 0.9f)
        val ang = Math.toRadians(180.0 + 180.0 * dayProg)
        val sunX = arcRect.centerX() + (arcRect.width() / 2f) * cos(ang).toFloat()
        val sunY = arcRect.centerY() + (arcRect.height() / 2f) * sin(ang).toFloat()
        canvas.drawCircle(sunX, sunY, 6.5f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })

        canvas.drawText("☀ 07:45", rect.left, rect.bottom - 3f * unit, createTextPaint(cfg, 9.5f * unit, subCol, true))
        canvas.drawText("ВЕТЕР 4 М/С · УФ 2", rect.centerX(), rect.bottom - 3f * unit, createTextPaint(cfg, 9.5f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText("☾ 16:30", rect.right, rect.bottom - 3f * unit, createTextPaint(cfg, 9.5f * unit, subCol, true).apply { textAlign = Paint.Align.RIGHT })
    }

    private fun drawWeatherDuoGiant(canvas: Canvas, rect: RectF, cfg: WidgetConfig, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val v = if (cfg.useCelsius) cfg.weatherTempC else (cfg.weatherTempC * 9f / 5f + 32f).roundToInt()
        val numStr = "${if (v > 0) "+$v" else "$v"}°"
        val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = min(rect.height() * 0.58f, rect.width() * 0.62f) * cfg.fontScale
            color = textCol
            typeface = resolveTypeface(cfg.fontFamily, true)
            textSkewX = -0.18f
            setShadowLayer(6f * unit, 0f, 3f * unit, Color.argb(65, 0, 0, 0))
        }
        canvas.drawText(cfg.weatherCity.uppercase(ruLocale), rect.left, rect.top + 13f * unit, createTextPaint(cfg, 11f * unit, accentCol, true))
        canvas.drawText(numStr, rect.left, rect.centerY() + bigPaint.textSize * 0.34f, bigPaint)
        canvas.drawText(conditionLabelRu(cfg.weatherCondition), rect.left, rect.bottom - 3f * unit, createTextPaint(cfg, 11.5f * unit, subCol, true))
    }

    private fun drawPhotoFilmStrip(canvas: Canvas, cardRect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val textCol = parseColorSafe(cfg.textColorHex)
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(200, 22, 25, 34) }

        val barH = 18f * unit
        val count = 10
        val step = cardRect.width() / count
        for (i in 0 until count) {
            val left = cardRect.left + i * step + step * 0.24f
            val right = left + step * 0.52f
            canvas.drawRoundRect(RectF(left, cardRect.top + 4f * unit, right, cardRect.top + barH - 3f * unit), 2.5f * unit, 2.5f * unit, holePaint)
            canvas.drawRoundRect(RectF(left, cardRect.bottom - barH + 3f * unit, right, cardRect.bottom - 4f * unit), 2.5f * unit, 2.5f * unit, holePaint)
        }

        val frame = RectF(cardRect.left + 10f * unit, cardRect.top + barH + 2f * unit, cardRect.right - 10f * unit, cardRect.bottom - barH - 2f * unit)
        val clip = Path().apply { addRoundRect(frame, 8f * unit, 8f * unit, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        drawPhotoOrArtwork(canvas, frame, cfg.photoPath, cfg.photoArtworkId, accentCol)
        canvas.drawText(cfg.photoCaption.ifBlank { "KROMA 400 // 24A" }, frame.left + 8f * unit, frame.bottom - 7f * unit, createTextPaint(cfg, 9.5f * unit, accentCol, true))
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), frame.right - 8f * unit, frame.bottom - 7f * unit, createTextPaint(cfg, 9.5f * unit, textCol, true).apply { textAlign = Paint.Align.RIGHT })
        canvas.restore()
    }

    private fun drawPhotoVinylSleeve(canvas: Canvas, rect: RectF, cfg: WidgetConfig, unit: Float) {
        val accentCol = parseColorSafe(cfg.accentColorHex)
        val textCol = parseColorSafe(cfg.textColorHex)

        val size = min(rect.width() * 0.72f, rect.height() * 0.76f)
        val discCx = rect.right - size * 0.36f
        val cy = rect.centerY() - 6f * unit
        canvas.drawCircle(discCx, cy, size * 0.46f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B0C10") })
        canvas.drawCircle(discCx, cy, size * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentCol })

        val sleeve = RectF(rect.left, cy - size / 2f, rect.left + size, cy + size / 2f)
        val clip = Path().apply { addRoundRect(sleeve, 10f * unit, 10f * unit, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        drawPhotoOrArtwork(canvas, sleeve, cfg.photoPath, cfg.photoArtworkId, accentCol)
        canvas.restore()

        canvas.drawText(cfg.photoCaption.ifBlank { "SYNTHWAVE LP" }, rect.left, rect.bottom - 2f * unit, createTextPaint(cfg, 10.5f * unit, textCol, true))
    }

    private fun drawCountdownRing(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val target = runCatching { LocalDate.parse(cfg.eventDateIso) }.getOrDefault(today.plusDays(30))
        val rawDiff = ChronoUnit.DAYS.between(today, target)
        val daysVal = if (cfg.countUpMode) abs(ChronoUnit.DAYS.between(target, today)) else rawDiff.coerceAtLeast(0)
        val pct = (1f - (daysVal.coerceAtMost(365) / 365f)).coerceIn(0.08f, 1f)

        val r = min(rect.width(), rect.height()) * 0.35f
        val cx = rect.centerX()
        val cy = rect.centerY() - 6f * unit
        drawArcGauge(canvas, cx, cy, r, pct, accentCol, subCol, 7.5f * unit)
        canvas.drawText("$daysVal", cx, cy + 7f * unit, createTextPaint(cfg, 22f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText("ДН", cx, cy + 19f * unit, createTextPaint(cfg, 8.5f * unit, accentCol, true).apply { textAlign = Paint.Align.CENTER })
        canvas.drawText(cfg.eventTitle.take(18), cx, rect.bottom - 2f * unit, createTextPaint(cfg, 10.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER })
    }

    private fun drawCountdownBoard(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val targetDate = runCatching { LocalDate.parse(cfg.eventDateIso) }.getOrDefault(now.toLocalDate().plusDays(30))
        val targetDt = targetDate.atStartOfDay()
        val totalMinutes = abs(ChronoUnit.MINUTES.between(now, targetDt))
        val d = totalMinutes / (24 * 60)
        val h = (totalMinutes / 60) % 24
        val m = totalMinutes % 60

        canvas.drawText(cfg.eventTitle.uppercase(ruLocale), rect.left, rect.top + 12f * unit, createTextPaint(cfg, 11f * unit, accentCol, true))

        val units = listOf("ДНИ" to String.format("%02d", d), "ЧАСЫ" to String.format("%02d", h), "МИН" to String.format("%02d", m))
        val gap = 8f * unit
        val cw = (rect.width() - gap * 2f) / 3f
        val top = rect.top + 22f * unit
        units.forEachIndexed { idx, (lbl, v) ->
            val box = RectF(rect.left + idx * (cw + gap), top, rect.left + idx * (cw + gap) + cw, rect.bottom)
            canvas.drawRoundRect(box, 12f * unit, 12f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(120, 20, 25, 38) })
            canvas.drawText(v, box.centerX(), box.centerY() + 8f * unit, createTextPaint(cfg, 26f * unit, textCol, true).apply { textAlign = Paint.Align.CENTER })
            canvas.drawText(lbl, box.centerX(), box.bottom - 6f * unit, createTextPaint(cfg, 8.5f * unit, subCol, true).apply { textAlign = Paint.Align.CENTER })
        }
    }

    private fun drawQuoteTerminal(canvas: Canvas, rect: RectF, cfg: WidgetConfig, now: LocalDateTime, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        val dotColors = listOf("#EF4444", "#F59E0B", "#10B981")
        dotColors.forEachIndexed { i, hex ->
            canvas.drawCircle(rect.left + (i * 11f + 5f) * unit, rect.top + 7f * unit, 4f * unit, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(hex) })
        }
        canvas.drawText(cfg.quoteAuthor.ifBlank { "kroma://note.sh" }, rect.right, rect.top + 10f * unit, createTextPaint(cfg, 9.5f * unit, subCol, true).apply { textAlign = Paint.Align.RIGHT })

        val bodyPaint = createTextPaint(cfg, 12.5f * unit, textCol, false)
        val lines = wrapText("> ${cfg.quoteText}", bodyPaint, rect.width())
        var y = rect.top + 32f * unit
        lines.take(3).forEach { ln ->
            canvas.drawText(ln, rect.left, y, bodyPaint)
            y += bodyPaint.textSize * 1.32f
        }
        canvas.drawText("READY · ${now.format(DateTimeFormatter.ofPattern("HH:mm"))} ▋", rect.left, rect.bottom - 3f * unit, createTextPaint(cfg, 9.5f * unit, accentCol, true))
    }

    private fun drawQuoteHabitWeek(canvas: Canvas, rect: RectF, cfg: WidgetConfig, today: LocalDate, unit: Float) {
        val textCol = parseColorSafe(cfg.textColorHex)
        val subCol = parseColorSafe(cfg.subtextColorHex)
        val accentCol = parseColorSafe(cfg.accentColorHex)

        canvas.drawText(cfg.quoteAuthor.ifBlank { "🔥 СЕРИЯ: 12 ДНЕЙ" }.uppercase(ruLocale), rect.left, rect.top + 12f * unit, createTextPaint(cfg, 10f * unit, accentCol, true))
        canvas.drawText(cfg.quoteText.ifBlank { "Ежедневный фокус" }.take(28), rect.left, rect.top + 29f * unit, createTextPaint(cfg, 14f * unit, textCol, true))

        val days = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
        val curDow = today.dayOfWeek.value // 1..7
        val slotW = rect.width() / 7f
        val cy = rect.bottom - 18f * unit
        days.forEachIndexed { idx, lbl ->
            val cx = rect.left + (idx + 0.5f) * slotW
            val done = idx + 1 <= curDow
            val r = min(slotW * 0.36f, 13f * unit)
            canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (done) accentCol else applyAlpha(subCol, 0.20f)
            })
            val tCol = if (done) Color.parseColor("#090A0F") else subCol
            canvas.drawText(lbl, cx, cy + 3.5f * unit, createTextPaint(cfg, 8.5f * unit, tCol, true).apply { textAlign = Paint.Align.CENTER })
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
