package com.typolock.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat

/** Small haptic helpers for meaningful moments only (PLAN §12). */
object Haptics {

    /** Reject primitive (e.g. Suitcase limit) — falls back to a short buzz. */
    fun reject(context: Context) {
        vibrateOneShot(context, 40)
    }

    /** Tiny keypress tick for the typewriter editor (8ms; caller throttles). */
    fun tick(context: Context, durationMs: Long = 8) {
        vibrateOneShot(context, durationMs)
    }

    private fun vibrateOneShot(context: Context, durationMs: Long) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.VIBRATE)
            != PackageManager.PERMISSION_GRANTED
        ) return
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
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
}
