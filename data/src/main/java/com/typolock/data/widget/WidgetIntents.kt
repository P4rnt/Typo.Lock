package com.typolock.data.widget

import android.content.Context
import android.content.Intent

/**
 * Deep-link extra read by MainActivity: the Quote widget creates a
 * blank note and opens the editor for it (S17.4, "tap = naya note").
 */
const val EXTRA_OPEN_NOTE_ID = "com.typolock.OPEN_NOTE_ID"

/**
 * Explicit intent for MainActivity. Widgets live in :data, so the
 * activity class is referenced by name instead of a compile-time
 * dependency on :app (which would be a module cycle).
 */
fun mainActivityIntent(context: Context): Intent =
    Intent(Intent.ACTION_MAIN).apply {
        setClassName(context.packageName, "com.typolock.app.MainActivity")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
