package com.typolock.data.profile

import android.content.Context
import java.io.File

/** Writes the JSON data backup into cacheDir/exports for sharing (S16). */
object BackupExporter {

    fun writeBackup(context: Context, json: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "typolock-backup.json")
        file.writeText(json)
        return file
    }
}
