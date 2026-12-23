package com.typolock.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Build

/** One installed launcher app. */
data class InstalledApp(
    val packageName: String,
    val label: String,
)

/** Launcher-app discovery + icon loading for Suitcase / Blocklist pickers. */
object InstalledApps {

    fun load(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            PackageManager.ResolveInfoFlags.of(0)
        } else {
            @Suppress("DEPRECATION") 0
        }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, flags)
        } else {
            @Suppress("DEPRECATION") pm.queryIntentActivities(intent, 0)
        }
        return resolved
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                InstalledApp(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    /** Icon bitmap for a package, or null if it cannot be loaded. */
    fun loadIcon(context: Context, packageName: String): Bitmap? = runCatching {
        val drawable = context.packageManager.getApplicationIcon(packageName)
        (drawable as? BitmapDrawable)?.bitmap
    }.getOrNull()
}
