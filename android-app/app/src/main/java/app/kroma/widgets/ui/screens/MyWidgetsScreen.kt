package app.kroma.widgets.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.data.WidgetRepository
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.theme.KromaPalette
import app.kroma.widgets.widget.WidgetUpdateHelper
import java.util.UUID

@Composable
fun MyWidgetsScreen(
    savedWidgets: List<WidgetConfig>,
    onEditWidget: (WidgetConfig) -> Unit,
    onListChanged: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "МОЯ БИБЛИОТЕКА · ${savedWidgets.size} СОХРАНЕНО")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(savedWidgets, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(KromaPalette.BentoCard)
                        .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(24.dp))
                        .clickable { onEditWidget(item) }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.name,
                                color = KromaPalette.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Сетка ${item.size.gridLabel} · ${item.bgMode.titleRu}",
                                color = KromaPalette.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "Удалить",
                            color = KromaPalette.CoralAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    WidgetRepository.deleteSavedWidget(context, item.id)
                                    onListChanged()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    WidgetLivePreview(
                        config = item,
                        showOriginBackdrop = true,
                        maxPreviewHeight = 155.dp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val copy = item.copy(
                                    id = "custom_" + UUID.randomUUID().toString().take(8),
                                    name = "${item.name} (Копия)"
                                )
                                WidgetRepository.upsertSavedWidget(context, copy)
                                onListChanged()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Дублировать", color = KromaPalette.TextPrimary, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val ok = WidgetUpdateHelper.requestPinToHomeScreen(context, item)
                                if (!ok) {
                                    Toast.makeText(
                                        context,
                                        "Удерживайте рабочий стол OriginOS -> Виджеты -> Kroma",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KromaPalette.VoltAccent,
                                contentColor = Color(0xFF090A0E)
                            )
                        ) {
                            Text("Закрепить", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}
