package app.kroma.widgets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kroma.widgets.model.PresetCatalog
import app.kroma.widgets.model.WidgetCategory
import app.kroma.widgets.model.WidgetConfig
import app.kroma.widgets.ui.components.KromaTopHeader
import app.kroma.widgets.ui.components.WidgetLivePreview
import app.kroma.widgets.ui.theme.KromaPalette

@Composable
fun ExploreScreen(
    onSelectTemplate: (WidgetConfig) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<WidgetCategory?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == null) PresetCatalog.templates
        else PresetCatalog.templates.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KromaPalette.BgVoid)
    ) {
        KromaTopHeader(subtitle = "КАТАЛОГ ШАБЛОНОВ · ORIGIN OS 7")

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryChip(
                label = "Все (${PresetCatalog.templates.size})",
                selected = selectedCategory == null,
                onClick = { selectedCategory = null }
            )
            WidgetCategory.entries.forEach { cat ->
                CategoryChip(
                    label = cat.titleRu,
                    selected = selectedCategory == cat,
                    isOrigin = cat == WidgetCategory.ORIGIN,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // OriginOS 7 Feature Banner
            if (selectedCategory == null || selectedCategory == WidgetCategory.ORIGIN) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(KromaPalette.BentoCard)
                            .border(1.dp, KromaPalette.OriginCyan.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "ОПТИМИЗИРОВАНО ПОД ORIGIN OS 7",
                                    color = KromaPalette.OriginCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "ATOMIC 2×1 · 28DP",
                                    color = KromaPalette.VoltAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Поддержка эффекта преломления Liquid Glass (Light & Shadow), бесшовной сетки Klotski и капсул 2×1 без лишних отступов.",
                                color = KromaPalette.TextMuted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { template ->
                TemplateBentoCard(
                    config = template,
                    onClick = { onSelectTemplate(template) }
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    isOrigin: Boolean = false,
    onClick: () -> Unit
) {
    val activeColor = if (isOrigin) KromaPalette.OriginCyan else KromaPalette.VoltAccent
    val bg = if (selected) activeColor else KromaPalette.BentoCard
    val fg = if (selected) Color(0xFF090A0E) else KromaPalette.TextPrimary
    val borderCol = if (selected) activeColor else if (isOrigin) KromaPalette.OriginCyan.copy(alpha = 0.4f) else KromaPalette.BentoBorder

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun TemplateBentoCard(
    config: WidgetConfig,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KromaPalette.BentoCard)
            .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = config.name,
                    color = KromaPalette.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${config.category.titleRu} · Сетка ${config.size.gridLabel}",
                    color = KromaPalette.TextMuted,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(KromaPalette.VoltAccent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Настроить →",
                    color = KromaPalette.VoltAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        WidgetLivePreview(
            config = config,
            showOriginBackdrop = true,
            maxPreviewHeight = 165.dp
        )
    }
}
