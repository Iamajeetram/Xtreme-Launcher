package com.xtremeagapps.xtremelauncher.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xtremeagapps.xtremelauncher.core.AppRepository
import com.xtremeagapps.xtremelauncher.core.IconCache
import com.xtremeagapps.xtremelauncher.core.IconPackManager
import com.xtremeagapps.xtremelauncher.core.PreferencesManager
import com.xtremeagapps.xtremelauncher.core.SystemMetricsProvider
import com.xtremeagapps.xtremelauncher.model.AppInfo
import com.xtremeagapps.xtremelauncher.model.IconPackInfo
import com.xtremeagapps.xtremelauncher.model.IconShapeOption
import com.xtremeagapps.xtremelauncher.model.IconStyleOption
import com.xtremeagapps.xtremelauncher.model.LauncherMode
import com.xtremeagapps.xtremelauncher.model.LauncherSettings
import com.xtremeagapps.xtremelauncher.model.SystemMetrics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    val appRepository = AppRepository(application)
    val iconPackManager = IconPackManager(application)
    val iconCache = IconCache(application, iconPackManager)
    private val prefs = PreferencesManager(application)
    private val metricsProvider = SystemMetricsProvider(application)

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val allApps: StateFlow<List<AppInfo>> = _allApps.asStateFlow()

    private val _iconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    val iconPacks: StateFlow<List<IconPackInfo>> = _iconPacks.asStateFlow()

    val settings: StateFlow<LauncherSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherSettings()
    )

    val metrics: StateFlow<SystemMetrics> = metricsProvider.observeMetrics().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SystemMetrics()
    )

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    init {
        registerPackageListener()
        refreshApps()
    }

    private fun registerPackageListener() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        runCatching {
            ContextCompat.registerReceiver(getApplication(), packageReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            _allApps.value = apps
            launch(Dispatchers.IO) {
                _iconPacks.value = iconPackManager.getInstalledIconPacks()
            }
        }
    }

    fun launchApp(app: AppInfo) {
        appRepository.launchApp(app)
    }

    fun openAppInfo(packageName: String) {
        appRepository.openAppInfo(packageName)
    }

    fun uninstallApp(packageName: String) {
        appRepository.uninstallApp(packageName)
    }

    fun openDefaultHomeSettings() {
        appRepository.openDefaultHomeSettings()
    }

    fun openWebSearch(query: String) {
        appRepository.openWebSearch(query)
    }

    fun setMode(mode: LauncherMode) = viewModelScope.launch { prefs.setMode(mode) }
    fun setIconShape(shape: IconShapeOption) = viewModelScope.launch { prefs.setIconShape(shape) }
    fun setIconStyle(style: IconStyleOption) = viewModelScope.launch { prefs.setIconStyle(style) }
    fun setGridColumns(cols: Int) = viewModelScope.launch { prefs.setGridColumns(cols) }
    fun setIconSizeDp(size: Float) = viewModelScope.launch { prefs.setIconSizeDp(size) }
    fun setShowLabels(show: Boolean) = viewModelScope.launch { prefs.setShowLabels(show) }
    fun setWallpaperDimAlpha(alpha: Float) = viewModelScope.launch { prefs.setWallpaperDimAlpha(alpha) }
    fun setShowAtAGlance(show: Boolean) = viewModelScope.launch { prefs.setShowAtAGlance(show) }
    fun setShowSystemPill(show: Boolean) = viewModelScope.launch { prefs.setShowSystemPill(show) }
    fun setShowSearchBar(show: Boolean) = viewModelScope.launch { prefs.setShowSearchBar(show) }
    fun setBoundWidgetId(id: Int) = viewModelScope.launch { prefs.setBoundWidgetId(id) }
    fun toggleFavorite(pkg: String) = viewModelScope.launch { prefs.toggleFavorite(pkg) }
    fun toggleHidden(pkg: String) = viewModelScope.launch { prefs.toggleHidden(pkg) }

    fun setSelectedIconPack(packPkg: String) = viewModelScope.launch {
        iconCache.clear()
        prefs.setSelectedIconPack(packPkg)
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { getApplication<Application>().unregisterReceiver(packageReceiver) }
    }
}
