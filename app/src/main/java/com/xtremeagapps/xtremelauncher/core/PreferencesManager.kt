package com.xtremeagapps.xtremelauncher.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.xtremeagapps.xtremelauncher.model.IconShapeOption
import com.xtremeagapps.xtremelauncher.model.IconStyleOption
import com.xtremeagapps.xtremelauncher.model.LauncherMode
import com.xtremeagapps.xtremelauncher.model.LauncherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "xtreme_launcher_prefs"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("launcher_mode")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val SHOW_AT_A_GLANCE = booleanPreferencesKey("show_at_a_glance")
        val SHOW_SYSTEM_PILL = booleanPreferencesKey("show_system_pill")
        val SHOW_SEARCH_BAR = booleanPreferencesKey("show_search_bar")
        val FAVORITES_CSV = stringPreferencesKey("favorites_csv")
        val HIDDEN_SET = stringSetPreferencesKey("hidden_packages")
        val ICON_PACK = stringPreferencesKey("selected_icon_pack")
        val BOUND_WIDGET_ID = intPreferencesKey("bound_widget_id")
    }

    val settingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { prefs ->
        val mode = prefs[Keys.MODE]?.let {
            runCatching { LauncherMode.valueOf(it) }.getOrNull()
        } ?: LauncherMode.LAWNCHAIR

        val shape = prefs[Keys.ICON_SHAPE]?.let {
            runCatching { IconShapeOption.valueOf(it) }.getOrNull()
        } ?: IconShapeOption.SQUIRCLE

        val style = prefs[Keys.ICON_STYLE]?.let {
            runCatching { IconStyleOption.valueOf(it) }.getOrNull()
        } ?: IconStyleOption.ORIGINAL

        val favList = prefs[Keys.FAVORITES_CSV]
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

        LauncherSettings(
            mode = mode,
            iconShape = shape,
            iconStyle = style,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 6),
            iconSizeDp = (prefs[Keys.ICON_SIZE_DP] ?: 52f).coerceIn(42f, 64f),
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            wallpaperDimAlpha = (prefs[Keys.WALLPAPER_DIM] ?: 0.28f).coerceIn(0f, 0.75f),
            showAtAGlance = prefs[Keys.SHOW_AT_A_GLANCE] ?: true,
            showSystemPill = prefs[Keys.SHOW_SYSTEM_PILL] ?: true,
            showSearchBar = prefs[Keys.SHOW_SEARCH_BAR] ?: true,
            favoritePackages = favList,
            hiddenPackages = prefs[Keys.HIDDEN_SET] ?: emptySet(),
            selectedIconPack = prefs[Keys.ICON_PACK] ?: "",
            boundWidgetId = prefs[Keys.BOUND_WIDGET_ID] ?: -1
        )
    }

    suspend fun setMode(mode: LauncherMode) {
        context.dataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun setIconShape(shape: IconShapeOption) {
        context.dataStore.edit { it[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun setIconStyle(style: IconStyleOption) {
        context.dataStore.edit { it[Keys.ICON_STYLE] = style.name }
    }

    suspend fun setGridColumns(columns: Int) {
        context.dataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 6) }
    }

    suspend fun setIconSizeDp(sizeDp: Float) {
        context.dataStore.edit { it[Keys.ICON_SIZE_DP] = sizeDp.coerceIn(42f, 64f) }
    }

    suspend fun setShowLabels(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_LABELS] = show }
    }

    suspend fun setWallpaperDimAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.WALLPAPER_DIM] = alpha.coerceIn(0f, 0.75f) }
    }

    suspend fun setShowAtAGlance(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_AT_A_GLANCE] = show }
    }

    suspend fun setShowSystemPill(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SYSTEM_PILL] = show }
    }

    suspend fun setShowSearchBar(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_SEARCH_BAR] = show }
    }

    suspend fun setSelectedIconPack(packPackage: String) {
        context.dataStore.edit { it[Keys.ICON_PACK] = packPackage }
    }

    suspend fun setBoundWidgetId(widgetId: Int) {
        context.dataStore.edit { it[Keys.BOUND_WIDGET_ID] = widgetId }
    }

    suspend fun toggleFavorite(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES_CSV]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toMutableList()
                ?: mutableListOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.FAVORITES_CSV] = current.joinToString(",")
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_SET] ?: emptySet()).toMutableSet()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.HIDDEN_SET] = current
        }
    }
}
