package com.xtremeagapps.xtremelauncher.model

import androidx.compose.runtime.Immutable

enum class LauncherMode(val title: String, val subtitle: String) {
    NIAGARA("Niagara Focus", "One-handed vertical list & A-Z wave"),
    NOVA("Nova Custom", "Power grid, dock & gesture shortcuts"),
    LAWNCHAIR("Lawnchair Pixel", "Material You, At a Glance & search pill")
}

enum class IconShapeOption(val label: String) {
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    TEARDROP("Teardrop")
}

enum class IconStyleOption(val label: String) {
    ORIGINAL("Original"),
    THEMED_MONO("Material Mono"),
    GLASS_BADGE("Glass Badge")
}

@Immutable
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val firstLetter: Char
)

@Immutable
data class IconPackInfo(
    val packageName: String,
    val label: String
)

@Immutable
data class SystemMetrics(
    val timeText: String = "",
    val dateText: String = "",
    val greeting: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val ramUsedPercent: Int = 0,
    val freeStorageGb: Int = 0
)

@Immutable
data class LauncherSettings(
    val mode: LauncherMode = LauncherMode.LAWNCHAIR,
    val iconShape: IconShapeOption = IconShapeOption.SQUIRCLE,
    val iconStyle: IconStyleOption = IconStyleOption.ORIGINAL,
    val gridColumns: Int = 4,
    val iconSizeDp: Float = 52f,
    val showLabels: Boolean = true,
    val wallpaperDimAlpha: Float = 0.28f,
    val showAtAGlance: Boolean = true,
    val showSystemPill: Boolean = true,
    val showSearchBar: Boolean = true,
    val favoritePackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val selectedIconPack: String = "",
    val boundWidgetId: Int = -1
)
