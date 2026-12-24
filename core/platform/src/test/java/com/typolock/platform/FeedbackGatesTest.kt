package com.typolock.platform

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase 12 feedback gates (pure logic behind AppSoundPlayer + Haptics):
 * global OFF switch, system haptic setting, silent-mode auto-mute.
 */
class FeedbackGatesTest {

    // ---- Sound: enabled AND not silent ringer mode ----

    @Test
    fun soundPlaysWhenEnabledAndRingerNormal() {
        assertTrue(shouldPlaySound(userEnabled = true, ringerMode = RINGER_MODE_NORMAL))
    }

    @Test
    fun soundMutedWhenUserDisabledSounds() {
        assertFalse(shouldPlaySound(userEnabled = false, ringerMode = RINGER_MODE_NORMAL))
    }

    @Test
    fun silentModeAutoMutesSound() {
        assertFalse(shouldPlaySound(userEnabled = true, ringerMode = RINGER_MODE_SILENT))
    }

    @Test
    fun vibrateRingerStillAllowsSound() {
        // Media-stream sounds (SoundPool) still play on vibrate mode;
        // only a truly silent ringer mutes.
        assertTrue(shouldPlaySound(userEnabled = true, ringerMode = RINGER_MODE_VIBRATE))
    }

    @Test
    fun defaultSoundGateMatchesSettingsDefault() {
        // Settings.soundEnabled defaults to false, and AppSoundPlayer.enabled
        // starts false — so no sound before the user opts in.
        assertFalse(shouldPlaySound(userEnabled = AppSoundPlayer.enabled, ringerMode = RINGER_MODE_NORMAL))
    }

    // ---- Haptics: app switch AND system switch ----

    @Test
    fun hapticsFireWhenBothSwitchesOn() {
        assertTrue(shouldVibrate(appEnabled = true, systemEnabled = true))
    }

    @Test
    fun globalOffSwitchSuppressesAllHaptics() {
        assertFalse(shouldVibrate(appEnabled = false, systemEnabled = true))
    }

    @Test
    fun systemHapticSettingRespected() {
        assertFalse(shouldVibrate(appEnabled = true, systemEnabled = false))
    }

    @Test
    fun hapticsStayOffWhenEverythingOff() {
        assertFalse(shouldVibrate(appEnabled = false, systemEnabled = false))
    }
}
