package com.typolock.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Haptic feedback for meaningful moments only (PLAN Phase 12):
 * dial snap, habit check, parachute hold, session end.
 *
 * Two gates, both honored before any vibration:
 *  1. [enabled] — the app's global OFF switch, synced from
 *     `Settings.hapticsEnabled` by MainActivity.
 *  2. The system haptic-feedback setting.
 */
object Haptics {

    /** Global switch; kept in sync from Settings by the app. */
    @Volatile
    var enabled: Boolean = true

    /** Keypress tick for the typewriter editor (8ms; caller throttles). */
    fun tick(context: Context, durationMs: Long = 8) {
        vibrateOneShot(context, durationMs)
    }

    /** Short rising feedback while a hold-to-confirm gesture fills. */
    fun holdTick(context: Context) {
        vibrateOneShot(context, 12)
    }

    /** Positive confirmation: habit checked, session completed. */
    fun confirm(context: Context) {
        if (!passesGates(context)) return
        val vibrator = vibrator(context) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 25, 60, 45),
                    VibrationEffect.DEFAULT_AMPLITUDE,
                ),
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(35)
        }
    }

    /** Reject primitive (e.g. Suitcase limit) — falls back to a short buzz. */
    fun reject(context: Context) {
        vibrateOneShot(context, 40)
    }

    private fun vibrateOneShot(context: Context, durationMs: Long) {
        if (!passesGates(context)) return
        val vibrator = vibrator(context) ?: return
        // VibrationEffect primitives differ across OEM SDK builds, so keep
        // this to the universal one-shot.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE),
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }

    private fun passesGates(context: Context): Boolean {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.VIBRATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return shouldVibrate(enabled, systemHapticsEnabled(context))
    }

    private fun systemHapticsEnabled(context: Context): Boolean = try {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.HAPTIC_FEEDBACK_ENABLED,
            1,
        ) != 0
    } catch (_: Exception) {
        true
    }

    private fun vibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
}

/** Pure gate: app switch AND system switch must both allow. */
internal fun shouldVibrate(appEnabled: Boolean, systemEnabled: Boolean): Boolean =
    appEnabled && systemEnabled
