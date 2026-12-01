/*
 * KROMA Widgets Studio
 * Digital Signature & Author Metadata: created by he1pex
 */
package app.kroma.widgets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.DeviceStatusReader
import app.kroma.widgets.data.OriginOsOptimizer
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.theme.KromaPalette
import app.kroma.widgets.widget.WidgetUpdateHelper

@Composable
fun OriginStatusScreen() {
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }

    val telemetry = remember(refreshTick) { DeviceStatusReader.read(context) }
    val originInfo = remember(refreshTick) { OriginOsOptimizer.inspect(context) }
    val activeCount = remember(refreshTick) { WidgetUpdateHelper.getActiveWidgetCount(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "ЦЕНТР ORIGIN OS 7 · СИСТЕМА")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // OriginOS 7 Optimization Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(KromaPalette.BentoCard)
                    .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ОПТИМИЗАЦИЯ VIVO / IQOO · ORIGIN OS 7",
                    color = KromaPalette.OriginCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Статус оболочки: ${originInfo.originOsDisplay}",
                    color = KromaPalette.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (originInfo.batteryUnrestricted) {
                        "✓ Фоновое обновление без ограничений активно — виджеты обновляются мгновенно."
                    } else {
                        "Для стабильной работы часов и X-Panel в OriginOS 7 разрешите работу в фоне без ограничений и автозапуск:"
                    },
                    color = if (originInfo.batteryUnrestricted) KromaPalette.VoltAccent else KromaPalette.TextMuted,
                    fontSize = 12.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            OriginOsOptimizer.requestIgnoreBatteryOptimizations(context)
                            refreshTick++
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KromaPalette.OriginCyan,
                            contentColor = Color(0xFF090A0E)
                        )
                    ) {
                        Text("Батарея: Без огр.", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { OriginOsOptimizer.openVivoAutostartSettings(context) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Автозапуск vivo", color = KromaPalette.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Live Telemetry Bento Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "БАТАРЕЯ",
                    value = "${telemetry.batteryPct}%",
                    sub = "${telemetry.batteryTempC}°C · ${if (telemetry.isCharging) "Зарядка" else "От батареи"}",
                    accent = KromaPalette.VoltAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "ВИДЖЕТЫ НА ЭКРАНЕ",
                    value = "$activeCount",
                    sub = telemetry.deviceName.take(18),
                    accent = KromaPalette.OriginCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "RAM ПАМЯТЬ",
                    value = "${telemetry.ramPct}%",
                    sub = String.format("%.1f / %.0f ГБ", telemetry.ramUsedGb, telemetry.ramTotalGb),
                    accent = KromaPalette.CoralAccent,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "ХРАНИЛИЩЕ",
                    value = "${telemetry.storagePct}%",
                    sub = "${telemetry.storageUsedGb} / ${telemetry.storageTotalGb} ГБ",
                    accent = KromaPalette.VoltAccent,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    WidgetUpdateHelper.refreshAllActiveWidgets(context)
                    refreshTick++
                    Toast.makeText(context, "Все активные виджеты обновлены!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KromaPalette.VoltAccent,
                    contentColor = Color(0xFF090A0E)
                )
            ) {
                Text("Обновить все виджеты на рабочем столе сейчас", fontWeight = FontWeight.ExtraBold)
            }

            // OriginOS 7 Setup Guide
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(KromaPalette.BentoCard)
                    .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "КАК ДОБАВИТЬ ВИДЖЕТ В ORIGIN OS 7",
                    color = KromaPalette.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "1. Настройте любой шаблон в Kroma и нажмите «На рабочий стол» для мгновенного закрепления.\n" +
                        "2. Либо сделайте щипок на рабочем столе OriginOS 7 → «Атомные виджеты / Виджеты» → выберите Kroma (2×1 Капсула, 2×2, 4×2 или 4×4).\n" +
                        "3. Поддерживается свободное растягивание сетки Klotski: зажмите виджет на экране и потяните за белую рамку.",
                    color = KromaPalette.TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(KromaPalette.BentoCard)
            .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Text(text = title, color = KromaPalette.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, color = accent, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = sub, color = KromaPalette.TextMuted, fontSize = 11.sp)
    }
}
