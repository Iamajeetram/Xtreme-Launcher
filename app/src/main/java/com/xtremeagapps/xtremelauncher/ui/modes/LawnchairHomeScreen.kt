package com.xtremeagapps.xtremelauncher.ui.modes

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun LawnchairHomeScreen(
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
    val dockApps = (favoriteApps.ifEmpty { visibleApps }).take(4)
    val homeApps = favoriteApps.drop(4).ifEmpty {
        visibleApps.filterNot { dockApps.contains(it) }.take(settings.gridColumns * 2)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        // Pixel / Lawnchair top At a Glance header
        if (settings.showAtAGlance) {
            AtAGlanceWidget(
                metrics = metrics,
                activeMode = settings.mode,
                onOpenSettings = onOpenSettings
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (settings.showSystemPill) {
            GlassClockSystemWidget(metrics = metrics)
            Spacer(modifier = Modifier.height(14.dp))
        }

        if (settings.boundWidgetId != -1) {
            HostedAndroidWidget(
                appWidgetHost = appWidgetHost,
                appWidgetManager = appWidgetManager,
                appWidgetId = settings.boundWidgetId
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Open breathing room for wallpaper + bottom-anchored clean grid
        Spacer(modifier = Modifier.weight(0.35f))

        LazyVerticalGrid(
            columns = GridCells.Fixed(settings.gridColumns),
            modifier = Modifier.weight(0.65f),
            verticalArrangement = Arrangement.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = homeApps,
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

        Spacer(modifier = Modifier.height(10.dp))

        // Clean Pixel-style Dock row
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    iconSizeDp = settings.iconSizeDp,
                    showLabel = false,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onAppLongPress(app) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (settings.showSearchBar) {
            Spacer(modifier = Modifier.height(12.dp))
            XtremeSearchPill(
                onOpenSearch = onOpenSearch,
                onOpenDrawer = onOpenDrawer
            )
        }
    }
}
