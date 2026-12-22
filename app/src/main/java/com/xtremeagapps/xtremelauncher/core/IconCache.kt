package com.xtremeagapps.xtremelauncher.core

import android.content.ComponentName
import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Memory-bounded LruCache for decoded app icons.
 * Keeps scrolling at 60/120Hz by decoding off the main thread at a fixed crisp size.
 */
class IconCache(
    private val context: Context,
    private val iconPackManager: IconPackManager
) {
    private val maxEntries = 220
    private val iconSizePx = 128

    private val cache = object : LruCache<String, ImageBitmap>(maxEntries) {}

    fun getCached(key: String): ImageBitmap? = cache.get(key)

    fun clear() {
        cache.evictAll()
    }

    suspend fun loadIcon(
        packageName: String,
        activityName: String,
        iconPackPkg: String
    ): ImageBitmap? {
        val cacheKey = "$iconPackPkg|$packageName/$activityName"
        cache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                if (iconPackPkg.isNotBlank()) {
                    iconPackManager.loadIconPack(iconPackPkg)
                }
                val drawable = iconPackManager.getIconDrawable(packageName, activityName)
                    ?: context.packageManager.getActivityIcon(
                        ComponentName(packageName, activityName)
                    )
                val bitmap = drawable.toBitmap(width = iconSizePx, height = iconSizePx)
                    .asImageBitmap()
                cache.put(cacheKey, bitmap)
                bitmap
            } catch (_: Exception) {
                null
            }
        }
    }
}
