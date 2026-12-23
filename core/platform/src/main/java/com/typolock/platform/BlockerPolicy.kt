package com.typolock.platform

/** A 5-minute "Open anyway" pass for one app (Friction Pause, S07). */
data class OpenPass(
    val packageName: String,
    val expiresAt: Long,
)

sealed interface BlockDecision {
    data object Allow : BlockDecision
    data object BlockStrict : BlockDecision
    data object PauseFriction : BlockDecision
}

/**
 * Pure blocking decision — unit-tested, no Android dependencies.
 * Order matters: own package and emergency/system apps always win,
 * then the session window, allowlist, blocklist, then open passes.
 */
object BlockerPolicy {

    /** Never block: calls, emergency dialer, alarms, voice assistant. */
    val NEVER_BLOCK: Set<String> = setOf(
        "com.android.phone",
        "com.google.android.dialer",
        "com.android.dialer",
        "com.android.incallui",
        "com.google.android.apps.voice",
        "com.google.android.deskclock",
        "com.android.deskclock",
    )

    fun decide(
        packageName: String,
        session: ActiveSession?,
        pass: OpenPass?,
        now: Long,
        ownPackageName: String,
    ): BlockDecision {
        if (session == null) return BlockDecision.Allow
        if (now >= session.endsAt) return BlockDecision.Allow
        if (packageName == ownPackageName) return BlockDecision.Allow
        if (packageName in NEVER_BLOCK) return BlockDecision.Allow
        if (packageName in session.allowlist) return BlockDecision.Allow
        if (packageName !in session.blocklist) return BlockDecision.Allow
        if (pass != null && pass.packageName == packageName && now < pass.expiresAt) {
            return BlockDecision.Allow
        }
        return if (session.strict) BlockDecision.BlockStrict else BlockDecision.PauseFriction
    }
}
