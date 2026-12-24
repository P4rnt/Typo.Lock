package com.typolock.app

import android.content.Context

/**
 * Phase 2 launch flag (SharedPreferences).
 * Phase 3 migrates this to Jetpack DataStore along with the rest of the
 * settings store. The only decision it drives today: full cinematic
 * reveal on first launch, quick reveal after that.
 */
object LaunchPreferences {
    private const val PREFS_NAME = "typolock_launch"
    private const val KEY_HAS_LAUNCHED = "has_launched_before"

    fun hasLaunchedBefore(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HAS_LAUNCHED, false)

    fun markLaunched(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAS_LAUNCHED, true)
            .apply()
    }
}
