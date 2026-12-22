package com.xtremeagapps.xtremelauncher

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xtremeagapps.xtremelauncher.model.AppInfo
import com.xtremeagapps.xtremelauncher.model.LauncherMode
import com.xtremeagapps.xtremelauncher.ui.LauncherViewModel
import com.xtremeagapps.xtremelauncher.ui.components.AppActionDialog
import com.xtremeagapps.xtremelauncher.ui.drawer.AppDrawerSheet
import com.xtremeagapps.xtremelauncher.ui.modes.LawnchairHomeScreen
import com.xtremeagapps.xtremelauncher.ui.modes.NiagaraHomeScreen
import com.xtremeagapps.xtremelauncher.ui.modes.NovaHomeScreen
import com.xtremeagapps.xtremelauncher.ui.settings.SettingsSheet
import com.xtremeagapps.xtremelauncher.ui.theme.XtremeLauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost

    private val widgetHostId = 1024

    private val pickWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
        if (result.resultCode == Activity.RESULT_OK && widgetId != -1) {
            val info = appWidgetManager.getAppWidgetInfo(widgetId)
            if (info?.configure != null) {
                val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                    component = info.configure
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
                configureWidgetLauncher.launch(configIntent)
            } else {
                replaceBoundWidget(widgetId)
            }
        } else if (widgetId != -1) {
            appWidgetHost.deleteAppWidgetId(widgetId)
        }
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val widgetId = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1
        if (result.resultCode == Activity.RESULT_OK && widgetId != -1) {
            replaceBoundWidget(widgetId)
        } else if (widgetId != -1) {
            appWidgetHost.deleteAppWidgetId(widgetId)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, widgetHostId)

        setContent {
            XtremeLauncherTheme {
                XtremeLauncherRoot(
                    viewModel = viewModel,
                    appWidgetHost = appWidgetHost,
                    appWidgetManager = appWidgetManager,
                    onPickWidget = ::launchWidgetPicker,
                    onRemoveWidget = ::removeBoundWidget
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
    }

    override fun onStop() {
        super.onStop()
        runCatching { appWidgetHost.stopListening() }
    }

    private fun launchWidgetPicker() {
        val newWidgetId = appWidgetHost.allocateAppWidgetId()
        val pickIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newWidgetId)
        }
        pickWidgetLauncher.launch(pickIntent)
    }

    private fun replaceBoundWidget(newWidgetId: Int) {
        val oldId = viewModel.settings.value.boundWidgetId
        if (oldId != -1 && oldId != newWidgetId) {
            runCatching { appWidgetHost.deleteAppWidgetId(oldId) }
        }
        viewModel.setBoundWidgetId(newWidgetId)
    }

    private fun removeBoundWidget() {
        val oldId = viewModel.settings.value.boundWidgetId
        if (oldId != -1) {
            runCatching { appWidgetHost.deleteAppWidgetId(oldId) }
        }
        viewModel.setBoundWidgetId(-1)
    }
}

@Composable
private fun XtremeLauncherRoot(
    viewModel: LauncherViewModel,
    appWidgetHost: AppWidgetHost,
    appWidgetManager: AppWidgetManager,
    onPickWidget: () -> Unit,
    onRemoveWidget: () -> Unit
) {
    val allApps by viewModel.allApps.collectAsStateWithLifecycle()
    val iconPacks by viewModel.iconPacks.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()

    val visibleApps = remember(allApps, settings.hiddenPackages) {
        allApps.filterNot { settings.hiddenPackages.contains(it.packageName) }
    }

    val favoriteApps = remember(visibleApps, settings.favoritePackages) {
        val byPkg = visibleApps.associateBy { it.packageName }
        settings.favoritePackages.mapNotNull { byPkg[it] }
    }

    var showDrawer by remember { mutableStateOf(false) }
    var drawerFocusSearch by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var actionTargetApp by remember { mutableStateOf<AppInfo?>(null) }

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    // Keep launcher home screen active when user presses Back
    BackHandler(enabled = true) { }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = settings.wallpaperDimAlpha))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { showSettings = true },
                    onDoubleTap = {
                        drawerFocusSearch = true
                        showDrawer = true
                    }
                )
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        verticalDragAccum += dragAmount
                    },
                    onDragEnd = {
                        if (verticalDragAccum < -110f) {
                            drawerFocusSearch = false
                            showDrawer = true
                        } else if (verticalDragAccum > 130f) {
                            drawerFocusSearch = true
                            showDrawer = true
                        }
                        verticalDragAccum = 0f
                    }
                )
            }
            .safeDrawingPadding()
    ) {
        when (settings.mode) {
            LauncherMode.NIAGARA -> NiagaraHomeScreen(
                visibleApps = visibleApps,
                favoriteApps = favoriteApps,
                settings = settings,
                metrics = metrics,
                iconCache = viewModel.iconCache,
                onLaunchApp = viewModel::launchApp,
                onAppLongPress = { actionTargetApp = it },
                onOpenSearch = {
                    drawerFocusSearch = true
                    showDrawer = true
                },
                onOpenDrawer = {
                    drawerFocusSearch = false
                    showDrawer = true
                },
                onOpenSettings = { showSettings = true }
            )

            LauncherMode.NOVA -> NovaHomeScreen(
                visibleApps = visibleApps,
                favoriteApps = favoriteApps,
                settings = settings,
                metrics = metrics,
                iconCache = viewModel.iconCache,
                appWidgetHost = appWidgetHost,
                appWidgetManager = appWidgetManager,
                onLaunchApp = viewModel::launchApp,
                onAppLongPress = { actionTargetApp = it },
                onOpenSearch = {
                    drawerFocusSearch = true
                    showDrawer = true
                },
                onOpenDrawer = {
                    drawerFocusSearch = false
                    showDrawer = true
                },
                onOpenSettings = { showSettings = true }
            )

            LauncherMode.LAWNCHAIR -> LawnchairHomeScreen(
                visibleApps = visibleApps,
                favoriteApps = favoriteApps,
                settings = settings,
                metrics = metrics,
                iconCache = viewModel.iconCache,
                appWidgetHost = appWidgetHost,
                appWidgetManager = appWidgetManager,
                onLaunchApp = viewModel::launchApp,
                onAppLongPress = { actionTargetApp = it },
                onOpenSearch = {
                    drawerFocusSearch = true
                    showDrawer = true
                },
                onOpenDrawer = {
                    drawerFocusSearch = false
                    showDrawer = true
                },
                onOpenSettings = { showSettings = true }
            )
        }
    }

    if (showDrawer) {
        AppDrawerSheet(
            visibleApps = visibleApps,
            favoritePackages = settings.favoritePackages,
            settings = settings,
            iconCache = viewModel.iconCache,
            initialFocusSearch = drawerFocusSearch,
            onDismiss = { showDrawer = false },
            onLaunchApp = viewModel::launchApp,
            onAppLongPress = { actionTargetApp = it },
            onWebSearch = viewModel::openWebSearch
        )
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            iconPacks = iconPacks,
            allApps = allApps,
            onDismiss = { showSettings = false },
            onSelectMode = viewModel::setMode,
            onSelectIconShape = viewModel::setIconShape,
            onSelectIconStyle = viewModel::setIconStyle,
            onSelectIconPack = viewModel::setSelectedIconPack,
            onGridColumnsChange = viewModel::setGridColumns,
            onIconSizeChange = viewModel::setIconSizeDp,
            onShowLabelsChange = viewModel::setShowLabels,
            onWallpaperDimChange = viewModel::setWallpaperDimAlpha,
            onShowAtAGlanceChange = viewModel::setShowAtAGlance,
            onShowSystemPillChange = viewModel::setShowSystemPill,
            onShowSearchBarChange = viewModel::setShowSearchBar,
            onAddAndroidWidget = onPickWidget,
            onRemoveAndroidWidget = onRemoveWidget,
            onUnhideApp = viewModel::toggleHidden,
            onSetDefaultLauncher = viewModel::openDefaultHomeSettings
        )
    }

    actionTargetApp?.let { target ->
        AppActionDialog(
            app = target,
            isFavorite = settings.favoritePackages.contains(target.packageName),
            onDismiss = { actionTargetApp = null },
            onToggleFavorite = { viewModel.toggleFavorite(target.packageName) },
            onToggleHide = { viewModel.toggleHidden(target.packageName) },
            onAppInfo = { viewModel.openAppInfo(target.packageName) },
            onUninstall = { viewModel.uninstallApp(target.packageName) }
        )
    }
}
