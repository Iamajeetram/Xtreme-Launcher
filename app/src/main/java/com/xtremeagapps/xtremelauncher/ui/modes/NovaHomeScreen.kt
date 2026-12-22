package com.xtremeagapps.xtremelauncher.ui.modes

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.xtremeagapps.xtremelauncher.core.IconCache
import com.xtremeagapps.xtremelauncher.model.AppInfo
import com.xtremeagapps.xtremelauncher.model.LauncherSettings
import com.xtremeagapps.xtremelauncher.model.SystemMetrics
import com.xtremeagapps.xtremelauncher.ui.components.AppGridTile
import com.xtremeagapps.xtremelauncher.ui.widgets.AtAGlanceWidget
import com.xtremeagapps.xtremelauncher.ui.widgets.GlassClockSystemWidget
import com.xtremeagapps.xtremelauncher.ui.widgets.HostedAndroidWidget
import com.xtremeagapps.xtremelauncher.ui.widgets.XtremeSearchPill

@Composable
fun NovaHomeScreen(
    visibleApps: List<AppInfo>,
    favoriteApps: List<AppInfo>,
    settings: LauncherSettings,
    metrics: SystemMetrics,
    iconCache: IconCache,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val dockApps = (favoriteApps.ifEmpty { visibleApps }).take(5)
    val gridApps = favoriteApps.drop(5).ifEmpty {
        visibleApps.filterNot { dockApps.contains(it) }.take(settings.gridColumns * 3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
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
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (settings.boundWidgetId != -1) {
            HostedAndroidWidget(
                appWidgetHost = appWidgetHost,
                appWidgetManager = appWidgetManager,
                appWidgetId = settings.boundWidgetId
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Nova customizable home grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.gridColumns),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(
                items = gridApps,
                key = { "${it.packageName}/${it.activityName}" }
            ) { app ->
                AppGridTile(
                    app = app,
                    iconCache = iconCache,
                    iconPackPkg = settings.selectedIconPack,
                    shapeOption = settings.iconShape,
                    styleOption = settings.iconStyle,
                    iconSizeDp = settings.iconSizeDp,
                    showLabel = settings.showLabels,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onAppLongPress(app) }
                )
            }
        }

        if (settings.showSearchBar) {
            XtremeSearchPill(
                onOpenSearch = onOpenSearch,
                onOpenDrawer = onOpenDrawer
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Nova frosted floating Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            dockApps.forEach { app ->
                AppGridTile(
                    app = app,
                    iconCache = iconCache,
                    iconPackPkg = settings.selectedIconPack,
                    shapeOption = settings.iconShape,
                    styleOption = settings.iconStyle,
                    iconSizeDp = (settings.iconSizeDp - 4f).coerceAtLeast(42f),
                    showLabel = false,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onAppLongPress(app) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
