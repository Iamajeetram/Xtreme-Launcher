package com.xtremeagapps.xtremelauncher.ui.modes

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xtremeagapps.xtremelauncher.core.IconCache
import com.xtremeagapps.xtremelauncher.model.AppInfo
import com.xtremeagapps.xtremelauncher.model.LauncherSettings
import com.xtremeagapps.xtremelauncher.model.SystemMetrics
import com.xtremeagapps.xtremelauncher.ui.components.CachedAppIcon
import com.xtremeagapps.xtremelauncher.ui.widgets.AtAGlanceWidget
import com.xtremeagapps.xtremelauncher.ui.widgets.GlassClockSystemWidget
import com.xtremeagapps.xtremelauncher.ui.widgets.XtremeSearchPill

private val ALPHABET = listOf('★') + ('A'..'Z').toList() + listOf('#')

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NiagaraHomeScreen(
    visibleApps: List<AppInfo>,
    favoriteApps: List<AppInfo>,
    settings: LauncherSettings,
    metrics: SystemMetrics,
    iconCache: IconCache,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var scrollerHeightPx by remember { mutableStateOf(1) }

    val displayedApps = remember(activeLetter, visibleApps, favoriteApps) {
        when (val letter = activeLetter) {
            null, '★' -> favoriteApps.ifEmpty { visibleApps.take(8) }
            else -> visibleApps.filter { it.firstLetter == letter }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 44.dp, top = 16.dp, bottom = 16.dp)
        ) {
            if (settings.showAtAGlance) {
                AtAGlanceWidget(
                    metrics = metrics,
                    activeMode = settings.mode,
                    onOpenSettings = onOpenSettings
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (settings.showSystemPill) {
                GlassClockSystemWidget(metrics = metrics)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = when (activeLetter) {
                    null, '★' -> if (favoriteApps.isNotEmpty()) "FAVORITES" else "QUICK APPS"
                    else -> "LETTER ${activeLetter}"
                },
                color = MaterialTheme.colorScheme.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(
                    items = displayedApps,
                    key = { "${it.packageName}/${it.activityName}" }
                ) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onAppLongPress(app) }
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CachedAppIcon(
                            app = app,
                            iconCache = iconCache,
                            iconPackPkg = settings.selectedIconPack,
                            shapeOption = settings.iconShape,
                            styleOption = settings.iconStyle,
                            sizeDp = 42.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            if (settings.showSearchBar) {
                Spacer(modifier = Modifier.height(8.dp))
                XtremeSearchPill(
                    onOpenSearch = onOpenSearch,
                    onOpenDrawer = onOpenDrawer
                )
            }
        }

        // Niagara-style right-edge A-Z wave alphabet scroller
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(0.74f)
                .width(34.dp)
                .padding(end = 6.dp)
                .onSizeChanged { scrollerHeightPx = it.height.coerceAtLeast(1) }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            val idx = ((offset.y / scrollerHeightPx) * ALPHABET.size)
                                .toInt()
                                .coerceIn(0, ALPHABET.lastIndex)
                            val letter = ALPHABET[idx]
                            if (activeLetter != letter) {
                                activeLetter = letter
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onVerticalDrag = { change, _ ->
                            val idx = ((change.position.y / scrollerHeightPx) * ALPHABET.size)
                                .toInt()
                                .coerceIn(0, ALPHABET.lastIndex)
                            val letter = ALPHABET[idx]
                            if (activeLetter != letter) {
                                activeLetter = letter
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            if (activeLetter == '★') activeLetter = null
                        }
                    )
                },
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ALPHABET.forEach { letter ->
                val isSelected = activeLetter == letter
                Text(
                    text = letter.toString(),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.65f),
                    fontSize = if (isSelected) 13.sp else 10.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                )
            }
        }

        // Floating wave bubble indicator
        activeLetter?.let { letter ->
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 52.dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.92f))
                    .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.toString(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
