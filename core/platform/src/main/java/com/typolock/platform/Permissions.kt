package com.typolock.platform

import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Live status of the permissions used by optional blocking features. */
data class PermissionStatus(
    val usageAccess: Boolean,
    val accessibility: Boolean,
    val notifications: Boolean,
    val exactAlarms: Boolean,
) {
    /**
     * Blocking needs Accessibility ONLY (the engine reads the foreground
     * package name from window-state events). Usage Access is used for
     * stats/insights and must never gate blocking — requiring it made
     * blocking silently stay off whenever a user enabled Accessibility
     * but skipped Usage Access.
     */
    val hasBlockingPermissions: Boolean get() = accessibility
}

object BlockerService {
    const val CLASS_NAME = "com.typolock.platform.TypoLockAccessibilityService"
}

object PermissionChecker {

    fun checkAll(context: Context): PermissionStatus = PermissionStatus(
        usageAccess = runCatching { checkUsageAccess(context) }.getOrDefault(false),
        accessibility = runCatching { checkAccessibility(context) }.getOrDefault(false),
        notifications = runCatching { checkNotifications(context) }.getOrDefault(false),
        exactAlarms = runCatching { checkExactAlarms(context) }.getOrDefault(false),
    )

    private fun checkUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        return runCatching {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            ) == AppOpsManager.MODE_ALLOWED
        }.getOrDefault(false)
    }

    private fun checkAccessibility(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        val expected = ComponentName(context.packageName, BlockerService.CLASS_NAME)
        val expectedShort = expected.flattenToShortString()
        val expectedFull = expected.flattenToString()
        return enabled.split(':').any { entry ->
            entry.equals(expectedFull, ignoreCase = true) ||
                entry.equals(expectedShort, ignoreCase = true)
        }
    }

    private fun checkNotifications(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

    private fun checkExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
        return manager?.canScheduleExactAlarms() ?: false
    }
}

/**
 * Opens the most specific Settings page available, with a safe fallback.
 * Some OEM Settings apps do not implement package-scoped intents, so a
 * failed deep link must never crash onboarding or strand the user.
 */
object PermissionIntents {

    fun usageAccess(context: Context) {
        val scoped = Intent(
            Settings.ACTION_USAGE_ACCESS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        )
        val generic = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        openSettings(context, scoped, generic)
    }

    fun accessibility(context: Context) {
        // ACTION_ACCESSIBILITY_DETAILS_SETTINGS is not exposed by every
        // compileSdk/API surface. The generic page is supported broadly.
        openSettings(context, null, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun exactAlarms(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val scoped = Intent(
            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            Uri.parse("package:${context.packageName}"),
        )
        openSettings(context, scoped, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}")))
    }

    fun notifications(context: Context) {
        val scoped = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        openSettings(context, scoped, Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.parse("package:${context.packageName}"),
        ))
    }

    private fun openSettings(context: Context, primary: Intent?, fallback: Intent) {
        val flags = Intent.FLAG_ACTIVITY_NEW_TASK
        val candidates = listOfNotNull(primary, fallback)
        for (candidate in candidates) {
            try {
                context.startActivity(candidate.addFlags(flags))
                return
            } catch (_: ActivityNotFoundException) {
                // Try the generic Settings page on OEM builds.
            } catch (_: SecurityException) {
                // Same fallback; never crash the app because Settings rejected a deep link.
            }
        }
    }
}
