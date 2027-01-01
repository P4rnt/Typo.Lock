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

    /**
     * Never block: calls, emergency dialer, alarms. Explicit packages for
     * the major OEM dialer/clock apps (Phase 13 edge QA) plus suffix rules
     * in [isNeverBlockPackage] for variants we cannot enumerate.
     */
    val NEVER_BLOCK: Set<String> = setOf(
        "com.android.phone",
        "com.google.android.dialer",
        "com.android.dialer",
        "com.samsung.android.dialer",
        "com.miui.dialer",
        "com.xiaomi.dialer",
        "com.coloros.dialer",
        "com.oppo.dialer",
        "com.vivo.dialer",
        "com.oneplus.dialer",
        "com.huawei.dialer",
        "com.hihonor.dialer",
        "com.android.incallui",
        "com.miui.incallui",
        "com.google.android.apps.voice",
        "com.google.android.deskclock",
        "com.android.deskclock",
        "com.sec.android.app.clockpackage",
        "com.miui.clock",
        "com.google.android.apps.clock",
        "com.samsung.android.bixby.agent",
    )

    /**
     * Safety net for dialer/alarm variants: any package whose name ends
     * in a telephony/clock suffix, or contains an emergency/telecom
     * segment, is always allowed — even if the user blocklisted it.
     * Safety beats strictness here, always.
     */
    fun isNeverBlockPackage(packageName: String): Boolean {
        val normalized = packageName.lowercase()
        if (normalized in NEVER_BLOCK) return true
        if (normalized.endsWith(".dialer")) return true
        if (normalized.endsWith(".incallui")) return true
        if (normalized.endsWith(".deskclock")) return true
        if (normalized.endsWith(".clockpackage")) return true
        if (normalized.endsWith(".alarmclock")) return true
        if (".emergency." in normalized || normalized.endsWith(".emergency")) return true
        if (".telecom." in normalized || normalized.endsWith(".telecom")) return true
        return false
    }

    fun decide(
        packageName: String,
        session: ActiveSession?,
        pass: OpenPass?,
        now: Long,
        ownPackageName: String,
    ): BlockDecision {
        if (session == null) return BlockDecision.Allow
        if (now >= session.endsAt) return BlockDecision.Allow
        if (!session.blockingEnabled) return BlockDecision.Allow
        if (packageName == ownPackageName) return BlockDecision.Allow
        if (isNeverBlockPackage(packageName)) return BlockDecision.Allow
        if (packageName in session.allowlist) return BlockDecision.Allow
        if (packageName !in session.blocklist) return BlockDecision.Allow
        if (pass != null && pass.packageName == packageName && now < pass.expiresAt) {
            return BlockDecision.Allow
        }
        return if (session.strict) BlockDecision.BlockStrict else BlockDecision.PauseFriction
    }
}
