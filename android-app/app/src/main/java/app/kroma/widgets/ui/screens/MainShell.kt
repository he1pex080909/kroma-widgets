package app.kroma.widgets.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import app.kroma.widgets.ui.theme.KromaPalette

@Composable
fun MainShell(initialEditWidgetId: String? = null) {
    val context = LocalContext.current
    var currentTab by remember { mutableIntStateOf(0) }
    var savedListVersion by remember { mutableIntStateOf(0) }
    val savedWidgets = remember(savedListVersion) { WidgetRepository.getSavedWidgets(context) }

    var editingWidget by remember {
        mutableStateOf(
            initialEditWidgetId?.let { id ->
                WidgetRepository.getSavedWidgets(context).firstOrNull { it.id == id }
            }
        )
    }

    if (editingWidget != null) {
        EditorScreen(
            initialConfig = editingWidget!!,
            onClose = { editingWidget = null },
            onSavedAndBound = {
                savedListVersion++
                editingWidget = null
            }
        )
        return
    }

    Scaffold(
        containerColor = KromaPalette.BgVoid,
        bottomBar = {
            BentoBottomBar(
                currentTab = currentTab,
                onSelectTab = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (currentTab) {
                0 -> ExploreScreen(onSelectTemplate = { editingWidget = it })
                1 -> ThemesScreen(
                    onOpenWidget = { editingWidget = it },
                    onThemeSaved = { savedListVersion++ }
                )
                2 -> IconsStudioScreen()
                3 -> MyWidgetsScreen(
                    savedWidgets = savedWidgets,
                    onEditWidget = { editingWidget = it },
                    onListChanged = { savedListVersion++ }
                )
                else -> OriginStatusScreen()
            }
        }
    }
}

@Composable
private fun BentoBottomBar(
    currentTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val navItems = listOf(
        "Виджеты" to "◈",
        "Темы" to "✦",
        "Иконки" to "◉",
        "Мои" to "▣",
        "OS 7" to "⚡"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xF2121520))
                .border(1.dp, KromaPalette.BentoBorder, RoundedCornerShape(22.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { idx, (label, sym) ->
                val active = currentTab == idx
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (active) KromaPalette.VoltAccent else Color.Transparent)
                        .clickable { onSelectTab(idx) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$sym $label",
                        color = if (active) Color(0xFF090A0E) else KromaPalette.TextMuted,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
