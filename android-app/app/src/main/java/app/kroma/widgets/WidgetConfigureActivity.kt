package app.kroma.widgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.PresetCatalog
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.model.WidgetSize
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.screens.EditorScreen
import app.kroma.widgets.ui.theme.KromaPalette
import app.kroma.widgets.ui.theme.KromaTheme
import app.kroma.widgets.widget.WidgetUpdateHelper

class WidgetConfigureActivity : ComponentActivity() {

    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setResult(Activity.RESULT_CANCELED)
        appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val savedList = WidgetRepository.getSavedWidgets(this)
        val allCandidates = savedList + PresetCatalog.templates

        setContent {
            KromaTheme {
                var customizing by remember { mutableStateOf<WidgetConfig?>(null) }

                if (customizing != null) {
                    EditorScreen(
                        initialConfig = customizing!!,
                        configureAppWidgetId = appWidgetId,
                        onClose = { customizing = null },
                        onSavedAndBound = { finalCfg ->
                            finishConfiguration(finalCfg)
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(KromaPalette.BgVoid)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        KromaTopHeader(subtitle = "ВЫБЕРИТЕ ВИДЖЕТ ДЛЯ РАБОЧЕГО СТОЛА")

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(allCandidates, key = { it.id }) { candidate ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(KromaPalette.BentoCard)
                                        .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(22.dp))
                                        .clickable { finishConfiguration(candidate) }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = candidate.name,
                                            color = KromaPalette.TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = { customizing = candidate },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = KromaPalette.VoltAccent,
                                                contentColor = Color(0xFF090A0E)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Кастомизировать", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    WidgetLivePreview(
                                        config = candidate,
                                        showOriginBackdrop = true,
                                        maxPreviewHeight = 140.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun finishConfiguration(selected: WidgetConfig) {
        WidgetRepository.bindWidgetToId(this, appWidgetId, selected)
        val manager = AppWidgetManager.getInstance(this)
        WidgetUpdateHelper.updateSingleWidget(this, manager, appWidgetId, selected.size)

        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(Activity.RESULT_OK, resultValue)
        finish()
    }
}
