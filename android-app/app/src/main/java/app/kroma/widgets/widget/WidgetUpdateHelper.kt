package app.kroma.widgets.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import app.kroma.widgets.MainActivity
import app.kroma.widgets.R
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.model.WidgetSize
import app.kroma.widgets.renderer.WidgetCanvasRenderer
import kotlin.math.sqrt

object WidgetUpdateHelper {

    const val ACTION_REFRESH_WIDGETS = "app.kroma.widgets.ACTION_REFRESH_WIDGETS"
    const val EXTRA_EDIT_WIDGET_ID = "extra_edit_widget_id"

    fun updateSingleWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        fallbackSize: WidgetSize,
        options: Bundle? = null
    ) {
        val cfg = WidgetRepository.getBoundWidget(context, appWidgetId, fallbackSize)
        val opts = options ?: appWidgetManager.getAppWidgetOptions(appWidgetId)

        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.5f)
        val defaultWdp = when (fallbackSize) {
            WidgetSize.PILL -> 180
            WidgetSize.SMALL -> 160
            WidgetSize.MEDIUM -> 330
            WidgetSize.LARGE -> 330
        }
        val defaultHdp = when (fallbackSize) {
            WidgetSize.PILL -> 82
            WidgetSize.SMALL -> 160
            WidgetSize.MEDIUM -> 155
            WidgetSize.LARGE -> 330
        }

        val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, defaultWdp).takeIf { it > 40 } ?: defaultWdp
        val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, defaultHdp).takeIf { it > 36 } ?: defaultHdp

        var targetW = (wDp * density).toInt().coerceAtLeast(180)
        var targetH = (hDp * density).toInt().coerceAtLeast(90)

        // Cap total pixel count safely under Binder IPC limit (~250k px = ~1 MB ARGB_8888)
        val maxPixels = 250_000.0
        val currentPixels = targetW.toDouble() * targetH.toDouble()
        if (currentPixels > maxPixels) {
            val scale = sqrt(maxPixels / currentPixels)
            targetW = (targetW * scale).toInt().coerceAtLeast(160)
            targetH = (targetH * scale).toInt().coerceAtLeast(80)
        }

        val bitmap = WidgetCanvasRenderer.renderWidgetBitmap(
            context = context,
            config = cfg,
            widthPx = targetW,
            heightPx = targetH
        )

        val views = RemoteViews(context.packageName, R.layout.kroma_app_widget)
        views.setImageViewBitmap(R.id.widget_canvas_image, bitmap)

        // Tap opens Kroma directly to edit this widget
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_EDIT_WIDGET_ID, cfg.id)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(context, appWidgetId, tapIntent, pendingFlags)
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    fun refreshAllActiveWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            ComponentName(context, AtomicPillWidgetProvider::class.java) to WidgetSize.PILL,
            ComponentName(context, SmallWidgetProvider::class.java) to WidgetSize.SMALL,
            ComponentName(context, MediumWidgetProvider::class.java) to WidgetSize.MEDIUM,
            ComponentName(context, LargeWidgetProvider::class.java) to WidgetSize.LARGE
        )
        for ((comp, size) in providers) {
            val ids = manager.getAppWidgetIds(comp)
            ids.forEach { id ->
                updateSingleWidget(context, manager, id, size)
            }
        }
    }

    fun getActiveWidgetCount(context: Context): Int {
        val manager = AppWidgetManager.getInstance(context)
        return manager.getAppWidgetIds(ComponentName(context, AtomicPillWidgetProvider::class.java)).size +
            manager.getAppWidgetIds(ComponentName(context, SmallWidgetProvider::class.java)).size +
            manager.getAppWidgetIds(ComponentName(context, MediumWidgetProvider::class.java)).size +
            manager.getAppWidgetIds(ComponentName(context, LargeWidgetProvider::class.java)).size
    }

    fun requestPinToHomeScreen(context: Context, config: WidgetConfig): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false

        val saved = WidgetRepository.upsertSavedWidget(context, config)
        WidgetRepository.setPendingPinWidget(context, saved)

        val providerClass = when (saved.size) {
            WidgetSize.PILL -> AtomicPillWidgetProvider::class.java
            WidgetSize.SMALL -> SmallWidgetProvider::class.java
            WidgetSize.MEDIUM -> MediumWidgetProvider::class.java
            WidgetSize.LARGE -> LargeWidgetProvider::class.java
        }
        val provider = ComponentName(context, providerClass)
        return manager.requestPinAppWidget(provider, null, null)
    }
}
