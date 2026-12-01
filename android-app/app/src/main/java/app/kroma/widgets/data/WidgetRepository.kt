package app.kroma.widgets.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import app.kroma.widgets.model.PresetCatalog
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.model.WidgetSize
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object WidgetRepository {
    private const val PREFS_NAME = "kroma_widgets_store"
    private const val KEY_SAVED_LIST = "saved_widgets_v1"
    private const val KEY_BOUND_PREFIX = "bound_appwidget_"
    private const val KEY_PENDING_PIN = "pending_pin_widget"
    private const val KEY_CUSTOM_THEME_BG = "custom_theme_bg_path"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getCustomThemeBg(context: Context): String =
        prefs(context).getString(KEY_CUSTOM_THEME_BG, "") ?: ""

    fun setCustomThemeBg(context: Context, path: String) {
        prefs(context).edit().putString(KEY_CUSTOM_THEME_BG, path).apply()
    }

    fun getSavedWidgets(context: Context): List<WidgetConfig> {
        val raw = prefs(context).getString(KEY_SAVED_LIST, null)
        if (raw.isNullOrBlank()) {
            val byId = { id: String -> PresetCatalog.templates.firstOrNull { it.id == id } ?: PresetCatalog.templates.first() }
            val starters = listOf(
                byId("preset_clock_stacked_left").copy(id = "my_starter_duo_left", name = "Дуотон Часы · Слева"),
                byId("preset_clock_stacked_right").copy(id = "my_starter_duo_right", name = "Дуотон Часы · Справа"),
                byId("preset_origin_liquid_clock").copy(id = "my_starter_origin", name = "OriginOS 7 · Liquid Часы"),
                byId("preset_frosted_ring_date").copy(id = "my_starter_frost_ring", name = "Кольцо Стекло + Дата"),
                byId("preset_xpanel_command").copy(id = "my_starter_xpanel", name = "Мой X-Panel Bento")
            )
            saveAllWidgets(context, starters)
            return starters
        }
        return runCatching {
            val arr = JSONArray(raw)
            val list = mutableListOf<WidgetConfig>()
            for (i in 0 until arr.length()) {
                list.add(WidgetConfig.fromJson(arr.getJSONObject(i)))
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun saveAllWidgets(context: Context, list: List<WidgetConfig>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs(context).edit().putString(KEY_SAVED_LIST, arr.toString()).apply()
    }

    fun upsertSavedWidget(context: Context, config: WidgetConfig): WidgetConfig {
        val current = getSavedWidgets(context).toMutableList()
        val finalConfig = if (config.id.startsWith("preset_")) {
            config.copy(id = "custom_" + UUID.randomUUID().toString().take(8))
        } else {
            config
        }
        val existingIdx = current.indexOfFirst { it.id == finalConfig.id }
        if (existingIdx >= 0) {
            current[existingIdx] = finalConfig
        } else {
            current.add(0, finalConfig)
        }
        saveAllWidgets(context, current)
        updateMatchingBoundWidgets(context, finalConfig)
        return finalConfig
    }

    fun deleteSavedWidget(context: Context, widgetId: String) {
        val updated = getSavedWidgets(context).filterNot { it.id == widgetId }
        saveAllWidgets(context, updated)
    }

    fun bindWidgetToId(context: Context, appWidgetId: Int, config: WidgetConfig) {
        prefs(context).edit()
            .putString(KEY_BOUND_PREFIX + appWidgetId, config.toJson().toString())
            .apply()
    }

    fun getBoundWidget(context: Context, appWidgetId: Int, fallbackSize: WidgetSize): WidgetConfig {
        val raw = prefs(context).getString(KEY_BOUND_PREFIX + appWidgetId, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                return WidgetConfig.fromJson(JSONObject(raw))
            }
        }
        val pendingRaw = prefs(context).getString(KEY_PENDING_PIN, null)
        if (!pendingRaw.isNullOrBlank()) {
            val cfg = runCatching { WidgetConfig.fromJson(JSONObject(pendingRaw)) }.getOrNull()
            if (cfg != null) {
                bindWidgetToId(context, appWidgetId, cfg)
                prefs(context).edit().remove(KEY_PENDING_PIN).apply()
                return cfg
            }
        }
        val defaultPreset = PresetCatalog.templates.firstOrNull { it.size == fallbackSize }
            ?: PresetCatalog.templates.first()
        bindWidgetToId(context, appWidgetId, defaultPreset)
        return defaultPreset
    }

    fun removeBoundWidget(context: Context, appWidgetId: Int) {
        prefs(context).edit().remove(KEY_BOUND_PREFIX + appWidgetId).apply()
    }

    fun setPendingPinWidget(context: Context, config: WidgetConfig) {
        prefs(context).edit()
            .putString(KEY_PENDING_PIN, config.toJson().toString())
            .apply()
    }

    private fun updateMatchingBoundWidgets(context: Context, updated: WidgetConfig) {
        val all = prefs(context).all
        val editor = prefs(context).edit()
        for ((key, value) in all) {
            if (key.startsWith(KEY_BOUND_PREFIX) && value is String) {
                runCatching {
                    val cfg = WidgetConfig.fromJson(JSONObject(value))
                    if (cfg.id == updated.id) {
                        editor.putString(key, updated.toJson().toString())
                    }
                }
            }
        }
        editor.apply()
    }

    fun importGalleryPhoto(context: Context, uri: Uri): String? {
        return runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return null

            val maxSide = 960
            val ratio = minOf(
                maxSide.toFloat() / original.width.toFloat(),
                maxSide.toFloat() / original.height.toFloat(),
                1.0f
            )
            val w = (original.width * ratio).toInt().coerceAtLeast(1)
            val h = (original.height * ratio).toInt().coerceAtLeast(1)
            val scaled = if (ratio < 1.0f) Bitmap.createScaledBitmap(original, w, h, true) else original

            val dir = File(context.filesDir, "widget_photos")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            outFile.absolutePath
        }.getOrNull()
    }

    fun importStickerPng(context: Context, uri: Uri): String? {
        return runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return null

            val maxSide = 720
            val ratio = minOf(
                maxSide.toFloat() / original.width.toFloat(),
                maxSide.toFloat() / original.height.toFloat(),
                1.0f
            )
            val w = (original.width * ratio).toInt().coerceAtLeast(1)
            val h = (original.height * ratio).toInt().coerceAtLeast(1)
            val scaled = if (ratio < 1.0f) Bitmap.createScaledBitmap(original, w, h, true) else original

            val dir = File(context.filesDir, "widget_stickers")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "sticker_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            outFile.absolutePath
        }.getOrNull()
    }
}
