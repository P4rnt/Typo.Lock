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
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.VIBRATE)
            != PackageManager.PERMISSION_GRANTED
        ) return
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            vibrator.vibrate(
                VibrationEffect.startComposition()
                    .addPrimitive(VibrationEffect.PRIMITIVE_REJECT, 1.0f)
                    .build(),
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(40)
        }
    }
}
