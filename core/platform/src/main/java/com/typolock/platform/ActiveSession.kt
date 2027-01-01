package com.typolock.platform

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * In-flight focus session — the live source of truth for the blocker.
 * Persisted in [SessionStore] (SharedPreferences, synchronous) so the
 * AccessibilityService can decide in milliseconds and a process death
 * does not lose the lock. Room holds the historical record instead.
 */
@Parcelize
data class ActiveSession(
    val sessionId: Long,
    val modeId: String,
    val modeName: String,
    val plannedMin: Int,
    val startedAt: Long,
    val endsAt: Long,
    val strict: Boolean,
    val allowlist: Set<String>,
    val blocklist: Set<String>,
    val distractionCount: Int = 0,
    val parachuteUsed: Boolean = false,
    /** False for an explicit timer-only session; old saved sessions default to true. */
    val blockingEnabled: Boolean = true,
) : Parcelable
