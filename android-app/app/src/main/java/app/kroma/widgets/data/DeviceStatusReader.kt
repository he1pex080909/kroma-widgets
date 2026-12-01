package app.kroma.widgets.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import kotlin.math.roundToInt

data class DeviceTelemetry(
    val batteryPct: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val ramUsedGb: Float,
    val ramTotalGb: Float,
    val ramPct: Int,
    val storageUsedGb: Int,
    val storageTotalGb: Int,
    val storagePct: Int,
    val deviceName: String
)

object DeviceStatusReader {

    fun read(context: Context): DeviceTelemetry {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = context.registerReceiver(null, filter)

        val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val pctFromIntent = if (level >= 0 && scale > 0) (level * 100f / scale).roundToInt() else -1
        val batteryPct = when {
            pctFromIntent in 0..100 -> pctFromIntent
            bm != null -> bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
            else -> 88
        }

        val status = sticky?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 290) ?: 290
        val batteryTempC = tempTenths / 10f

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamBytes = if (memInfo.totalMem > 0) memInfo.totalMem else 12L * 1024 * 1024 * 1024
        val availRamBytes = if (memInfo.availMem > 0) memInfo.availMem else 5L * 1024 * 1024 * 1024
        val usedRamBytes = (totalRamBytes - availRamBytes).coerceAtLeast(0L)
        val ramTotalGb = totalRamBytes / (1024f * 1024f * 1024f)
        val ramUsedGb = usedRamBytes / (1024f * 1024f * 1024f)
        val ramPct = ((usedRamBytes.toDouble() / totalRamBytes.toDouble()) * 100.0).roundToInt().coerceIn(1, 99)

        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalStorageBytes = statFs?.totalBytes ?: (256L * 1024 * 1024 * 1024)
        val availStorageBytes = statFs?.availableBytes ?: (110L * 1024 * 1024 * 1024)
        val usedStorageBytes = (totalStorageBytes - availStorageBytes).coerceAtLeast(0L)
        val storageTotalGb = (totalStorageBytes / (1024L * 1024L * 1024L)).toInt().coerceAtLeast(1)
        val storageUsedGb = (usedStorageBytes / (1024L * 1024L * 1024L)).toInt()
        val storagePct = ((usedStorageBytes.toDouble() / totalStorageBytes.toDouble()) * 100.0).roundToInt().coerceIn(1, 99)

        val manufacturer = Build.MANUFACTURER?.replaceFirstChar { it.uppercase() } ?: "Android"
        val model = Build.MODEL ?: "Device"
        val deviceName = if (model.startsWith(manufacturer, ignoreCase = true)) model else "$manufacturer $model"

        return DeviceTelemetry(
            batteryPct = batteryPct,
            isCharging = isCharging,
            batteryTempC = batteryTempC,
            ramUsedGb = ramUsedGb,
            ramTotalGb = ramTotalGb,
            ramPct = ramPct,
            storageUsedGb = storageUsedGb,
            storageTotalGb = storageTotalGb,
            storagePct = storagePct,
            deviceName = deviceName
        )
    }
}
