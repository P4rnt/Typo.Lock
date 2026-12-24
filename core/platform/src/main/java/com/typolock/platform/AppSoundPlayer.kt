package com.typolock.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool

/**
 * Central sound engine for the 4-sound set (PLAN Phase 12):
 * sound_start (session begin), sound_chime (session complete),
 * sound_clack / sound_ding (typewriter editor).
 *
 * Playback is gated twice: [enabled] (synced from `Settings.soundEnabled`
 * by MainActivity) and the device ringer mode — silent mode auto-mutes.
 * Sounds are resolved by name from the app's merged resources so
 * `:core:platform` needs no dependency on the designsystem module.
 */
object AppSoundPlayer {

    /** Global switch; kept in sync from Settings by the app. Default off
     *  matches the `soundEnabled = false` settings default. */
    @Volatile
    var enabled: Boolean = false

    @Volatile
    private var pool: SoundPool? = null

    @Volatile
    private var appContext: Context? = null

    private val loadedIds = mutableMapOf<String, Int>()

    /** Play a named raw sound (e.g. "sound_start") if gates pass. */
    fun playNamed(context: Context, soundName: String) {
        val appContext = context.applicationContext
        this.appContext = appContext
        if (!shouldPlaySound(enabled, ringerMode(appContext))) return
        val id = loadId(appContext, soundName) ?: return
        val activePool = pool ?: newPool().also { pool = it }
        activePool.play(id, 1f, 1f, 1, 0, 1f)
    }

    private fun newPool(): SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private fun loadId(context: Context, soundName: String): Int? {
        loadedIds[soundName]?.let { return it }
        val resId = context.resources.getIdentifier(soundName, "raw", context.packageName)
        if (resId == 0) return null
        val activePool = pool ?: newPool().also { pool = it }
        val id = activePool.load(context, resId, 1)
        if (id > 0) loadedIds[soundName] = id
        return id
    }

    private fun ringerMode(context: Context): Int =
        (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)
            ?.ringerMode ?: RINGER_MODE_NORMAL
}

/** AudioManager ringer modes, mirrored so the gate stays Android-free. */
const val RINGER_MODE_SILENT = 0
const val RINGER_MODE_VIBRATE = 1
const val RINGER_MODE_NORMAL = 2

/** Pure gate: user-enabled AND not in silent ringer mode. */
fun shouldPlaySound(userEnabled: Boolean, ringerMode: Int): Boolean =
    userEnabled && ringerMode != RINGER_MODE_SILENT
