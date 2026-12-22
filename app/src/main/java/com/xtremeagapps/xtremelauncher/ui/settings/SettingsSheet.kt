package com.xtremeagapps.xtremelauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xtremeagapps.xtremelauncher.model.AppInfo
import com.xtremeagapps.xtremelauncher.model.IconPackInfo
import com.xtremeagapps.xtremelauncher.model.IconShapeOption
import com.xtremeagapps.xtremelauncher.model.IconStyleOption
import com.xtremeagapps.xtremelauncher.model.LauncherMode
import com.xtremeagapps.xtremelauncher.model.LauncherSettings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: LauncherSettings,
    iconPacks: List<IconPackInfo>,
    allApps: List<AppInfo>,
    onDismiss: () -> Unit,
    onSelectMode: (LauncherMode) -> Unit,
    onSelectIconShape: (IconShapeOption) -> Unit,
    onSelectIconStyle: (IconStyleOption) -> Unit,
    onSelectIconPack: (String) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconSizeChange: (Float) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onShowAtAGlanceChange: (Boolean) -> Unit,
    onShowSystemPillChange: (Boolean) -> Unit,
    onShowSearchBarChange: (Boolean) -> Unit,
    onAddAndroidWidget: () -> Unit,
    onRemoveAndroidWidget: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B1120),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Xtreme Launcher Studio",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // 1. 3-in-1 Mode Switcher
            SectionTitle("1. Launcher Style (3-in-1 Mode)")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LauncherMode.entries.forEach { mode ->
                    val selected = settings.mode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.06f)
                            )
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = mode.subtitle,
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                        if (selected) {
                            Text(
                                text = "ACTIVE",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. Premium Icons & Shapes
            SectionTitle("2. Premium Icons & Icon Packs")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconShapeOption.entries.forEach { shape ->
                    FilterChip(
                        selected = settings.iconShape == shape,
                        onClick = { onSelectIconShape(shape) },
                        label = { Text(shape.label) }
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconStyleOption.entries.forEach { style ->
                    FilterChip(
                        selected = settings.iconStyle == style,
                        onClick = { onSelectIconStyle(style) },
                        label = { Text(style.label) }
                    )
                }
            }

            // Third-party icon packs
            Text(
                text = "Installed Icon Packs",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = settings.selectedIconPack.isBlank(),
                    onClick = { onSelectIconPack("") },
                    label = { Text("System / Built-in") }
                )
                iconPacks.forEach { pack ->
                    FilterChip(
                        selected = settings.selectedIconPack == pack.packageName,
                        onClick = { onSelectIconPack(pack.packageName) },
                        label = { Text(pack.label) }
                    )
                }
            }

            // 3. Grid & Sizing
            SectionTitle("3. Grid & Visuals")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(4, 5, 6).forEach { cols ->
                    FilterChip(
                        selected = settings.gridColumns == cols,
                        onClick = { onGridColumnsChange(cols) },
                        label = { Text("$cols Columns") }
                    )
                }
            }

            Column {
                Text(
                    text = "Icon Size: ${settings.iconSizeDp.toInt()} dp",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Slider(
                    value = settings.iconSizeDp,
                    onValueChange = onIconSizeChange,
                    valueRange = 42f..64f
                )
            }

            Column {
                Text(
                    text = "Wallpaper Dimming: ${(settings.wallpaperDimAlpha * 100).toInt()}%",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Slider(
                    value = settings.wallpaperDimAlpha,
                    onValueChange = onWallpaperDimChange,
                    valueRange = 0f..0.75f
                )
            }

            ToggleRow("Show App Labels", settings.showLabels, onShowLabelsChange)

            // 4. Premium & System Widgets
            SectionTitle("4. Widgets")
            ToggleRow("At a Glance Header", settings.showAtAGlance, onShowAtAGlanceChange)
            ToggleRow("Glass Clock & RAM/Battery Pill", settings.showSystemPill, onShowSystemPillChange)
            ToggleRow("Bottom Search Pill", settings.showSearchBar, onShowSearchBarChange)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onDismiss()
                        onAddAndroidWidget()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (settings.boundWidgetId == -1) "Add Android Widget" else "Change Widget")
                }
                if (settings.boundWidgetId != -1) {
                    OutlinedButton(onClick = onRemoveAndroidWidget) {
                        Text("Remove")
                    }
                }
            }

            // 5. Hidden Apps
            if (settings.hiddenPackages.isNotEmpty()) {
                SectionTitle("5. Hidden Apps (Tap to Unhide)")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    settings.hiddenPackages.forEach { pkg ->
                        val name = allApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
                        FilterChip(
                            selected = false,
                            onClick = { onUnhideApp(pkg) },
                            label = { Text("$name ✕") }
                        )
                    }
                }
            }

            // 6. Set as Default Home App
            SectionTitle("Default Home Launcher")
            Button(
                onClick = onSetDefaultLauncher,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Set Xtreme Launcher as Default Home")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.White, fontSize = 14.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
