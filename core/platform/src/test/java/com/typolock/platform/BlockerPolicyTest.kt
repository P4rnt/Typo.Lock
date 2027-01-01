package com.typolock.platform

import org.junit.Assert.assertEquals
import org.junit.Test

/** Phase 6: blocking decisions — pure logic, no Android involved. */
class BlockerPolicyTest {

    private val now = 1_000_000L
    private val session = ActiveSession(
        sessionId = 1L,
        modeId = "study",
        modeName = "Study",
        plannedMin = 45,
        startedAt = now - 60_000,
        endsAt = now + 44 * 60_000,
        strict = true,
        allowlist = setOf("com.spotify.music"),
        blocklist = setOf("com.instagram.android"),
    )

    @Test
    fun noSessionAllowsEverything() {
        assertEquals(BlockDecision.Allow, BlockerPolicy.decide("com.instagram.android", null, null, now, "com.typolock.app"))
    }

    @Test
    fun expiredSessionAllowsEverything() {
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.instagram.android", session, null, session.endsAt, "com.typolock.app"),
        )
    }

    @Test
    fun ownPackageAlwaysAllowed() {
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.typolock.app", session, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun neverBlockAppsAlwaysAllowed() {
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.google.android.dialer", session, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun allowlistWinsOverBlocklist() {
        val both = session.copy(allowlist = setOf("com.instagram.android"), blocklist = setOf("com.instagram.android"))
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.instagram.android", both, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun unlistedAppsAreAllowed() {
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.example.notes", session, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun timerOnlySessionNeverBlocks() {
        val timerOnly = session.copy(blockingEnabled = false)
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.instagram.android", timerOnly, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun blockedAppInStrictModeBlocks() {
        assertEquals(
            BlockDecision.BlockStrict,
            BlockerPolicy.decide("com.instagram.android", session, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun blockedAppInNonStrictModePauses() {
        assertEquals(
            BlockDecision.PauseFriction,
            BlockerPolicy.decide("com.instagram.android", session.copy(strict = false), null, now, "com.typolock.app"),
        )
    }

    @Test
    fun validOpenPassAllows() {
        val pass = OpenPass("com.instagram.android", now + 60_000)
        assertEquals(
            BlockDecision.Allow,
            BlockerPolicy.decide("com.instagram.android", session, pass, now, "com.typolock.app"),
        )
    }

    @Test
    fun everyNeverBlockPackageIsAllowedEvenWhenBlocklisted() {
        val hostile = session.copy(
            blocklist = BlockerPolicy.NEVER_BLOCK,
        )
        for (pkg in BlockerPolicy.NEVER_BLOCK) {
            assertEquals(
                "Never-block package must be allowed: $pkg",
                BlockDecision.Allow,
                BlockerPolicy.decide(pkg, hostile, null, now, "com.typolock.app"),
            )
        }
    }

    @Test
    fun oemDialerAndClockVariantsAreNeverBlocked() {
        val variants = listOf(
            "com.samsung.android.dialer",
            "com.miui.dialer",
            "com.coloros.dialer",
            "com.vivo.dialer",
            "com.sec.android.app.clockpackage",
            "com.miui.clock",
            "com.example.unknown.dialer",
            "com.example.vendor.incallui",
            "com.example.emergency.ui",
            "com.example.telecom.ui",
        )
        val hostile = session.copy(blocklist = variants.toSet())
        for (pkg in variants) {
            assertEquals(
                "Variant must be allowed: $pkg",
                BlockDecision.Allow,
                BlockerPolicy.decide(pkg, hostile, null, now, "com.typolock.app"),
            )
        }
    }

    @Test
    fun normalAppsStillBlockInStrictMode() {
        assertEquals(
            BlockDecision.BlockStrict,
            BlockerPolicy.decide("com.instagram.android", session, null, now, "com.typolock.app"),
        )
    }

    @Test
    fun expiredOpenPassDoesNotAllow() {
        val pass = OpenPass("com.instagram.android", now - 1)
        assertEquals(
            BlockDecision.BlockStrict,
            BlockerPolicy.decide("com.instagram.android", session, pass, now, "com.typolock.app"),
        )
    }
}
