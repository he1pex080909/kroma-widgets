package app.kroma.widgets.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

data class OriginOsDiagnostics(
    val isVivoOrIqoo: Boolean,
    val originOsDisplay: String,
    val batteryUnrestricted: Boolean,
    val atomicRadiusDp: Float = 28f
)

object OriginOsOptimizer {

    private fun readSystemProperty(key: String): String {
        return runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val getter = clazz.getMethod("get", String::class.java, String::class.java)
            (getter.invoke(null, key, "") as? String).orEmpty()
        }.getOrDefault("")
    }

    fun inspect(context: Context): OriginOsDiagnostics {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        val vivoProp = readSystemProperty("ro.vivo.os.build.display.id")
            .ifBlank { readSystemProperty("ro.vivo.os.version") }
        val isVivo = brand.contains("vivo") || brand.contains("iqoo") || vivoProp.isNotBlank()

        val display = when {
            vivoProp.isNotBlank() -> vivoProp
            isVivo -> "OriginOS (vivo / iQOO)"
            else -> "Профиль OriginOS 7 совместимости активен"
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val ignoring = pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false

        return OriginOsDiagnostics(
            isVivoOrIqoo = isVivo,
            originOsDisplay = display,
            batteryUnrestricted = ignoring
        )
    }

    fun requestIgnoreBatteryOptimizations(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            openAppDetails(context)
        }
    }

    fun openVivoAutostartSettings(context: Context) {
        val candidates = listOf(
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.PurviewTabActivity"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.MainActivity")
        )
        for (comp in candidates) {
            val ok = runCatching {
                val intent = Intent().apply {
                    component = comp
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (ok) return
        }
        openAppDetails(context)
    }

    fun openAppDetails(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
