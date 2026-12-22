package com.xtremeagapps.xtremelauncher.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.Xml
import com.xtremeagapps.xtremelauncher.model.IconPackInfo
import org.xmlpull.v1.XmlPullParser

/**
 * Discovers installed third-party Android icon packs (Nova/Apex/ADW/Lawnchair compatible)
 * and parses their appfilter.xml mappings in memory for fast icon lookup.
 */
class IconPackManager(private val context: Context) {

    private var activePackPackage: String = ""
    private var packResources: Resources? = null
    private val componentToDrawableName = HashMap<String, String>()

    fun getInstalledIconPacks(): List<IconPackInfo> {
        val pm = context.packageManager
        val intents = listOf(
            Intent("org.adw.launcher.THEMES"),
            Intent("com.novalauncher.THEME"),
            Intent("com.anddoes.launcher.THEME")
        )
        val seen = LinkedHashMap<String, IconPackInfo>()
        for (intent in intents) {
            val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            for (info in resolved) {
                val pkg = info.activityInfo.packageName
                if (!seen.containsKey(pkg)) {
                    val label = info.loadLabel(pm)?.toString() ?: pkg
                    seen[pkg] = IconPackInfo(packageName = pkg, label = label)
                }
            }
        }
        return seen.values.sortedBy { it.label.lowercase() }
    }

    fun loadIconPack(packPackageName: String) {
        if (packPackageName == activePackPackage) return
        activePackPackage = packPackageName
        componentToDrawableName.clear()
        packResources = null

        if (packPackageName.isBlank()) return

        try {
            val res = context.packageManager.getResourcesForApplication(packPackageName)
            packResources = res
            val xmlId = res.getIdentifier("appfilter", "xml", packPackageName)
            if (xmlId != 0) {
                parseXmlParser(res.getXml(xmlId))
            } else {
                res.assets.open("appfilter.xml").use { inputStream ->
                    val parser = Xml.newPullParser()
                    parser.setInput(inputStream, "UTF-8")
                    parseXmlParser(parser)
                }
            }
        } catch (_: Exception) {
            // Gracefully fall back to default system icons if pack cannot be parsed
            packResources = null
            componentToDrawableName.clear()
        }
    }

    private fun parseXmlParser(parser: XmlPullParser) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!component.isNullOrBlank() && !drawable.isNullOrBlank()) {
                    componentToDrawableName[component] = drawable
                }
            }
            eventType = parser.next()
        }
    }

    fun getIconDrawable(packageName: String, activityName: String): Drawable? {
        val res = packResources ?: return null
        if (activePackPackage.isBlank()) return null

        val key = "ComponentInfo{$packageName/$activityName}"
        val drawableName = componentToDrawableName[key] ?: return null
        val drawableId = res.getIdentifier(drawableName, "drawable", activePackPackage)
        if (drawableId == 0) return null
        return try {
            res.getDrawable(drawableId, null)
        } catch (_: Exception) {
            null
        }
    }
}
