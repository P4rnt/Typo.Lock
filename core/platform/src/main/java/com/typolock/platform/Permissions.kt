package com.typolock.platform

import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Live status of the four special-access permissions (PLAN Phase 4). */
data class PermissionStatus(
    val usageAccess: Boolean,
    val accessibility: Boolean,
    val notifications: Boolean,
    val exactAlarms: Boolean,
) {
    /** Core permissions without which blocking cannot work. */
    val hasBlockingPermissions: Boolean get() = usageAccess && accessibility
}

/** The AccessibilityService implemented in Phase 6 — checked by name only. */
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
        return appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName,
        ) == AppOpsManager.MODE_ALLOWED
    }

    private fun checkAccessibility(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val component = ComponentName(context.packageName, BlockerService.CLASS_NAME)
        return enabledServices.split(':').any { service ->
            service.equals(component.flattenToString(), ignoreCase = true) ||
                service.equals("${context.packageName}/${BlockerService.CLASS_NAME}", ignoreCase = true)
        }
    }

    private fun checkNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    private fun checkExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? android.app.AlarmManager
        return alarmManager?.canScheduleExactAlarms() ?: false
    }
}

/** Deep links into the system Settings screens that grant each permission. */
object PermissionIntents {

    fun usageAccess(context: Context) {
        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun accessibility(context: Context) {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun exactAlarms(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(
            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
            android.net.Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun notifications(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS,
            ).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
}
