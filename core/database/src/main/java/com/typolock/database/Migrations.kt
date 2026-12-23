package com.typolock.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Schema migrations. Version 1 → 2 adds Mode.frictionType (Phase 5
 * Mode CRUD needs a per-mode friction challenge). Never use
 * fallbackToDestructiveMigration — every schema change gets one of these.
 */
val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE modes ADD COLUMN frictionType TEXT NOT NULL DEFAULT 'breathing'")
    }
}

/**
 * Version 2 → 3 adds the streak_freezes table (Phase 7, 1 freeze per
 * habit per ISO week).
 */
val MIGRATION_2_3: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS streak_freezes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "habitId INTEGER NOT NULL, " +
                "missedDate TEXT NOT NULL, " +
                "weekStart TEXT NOT NULL, " +
                "FOREIGN KEY(habitId) REFERENCES habits(id) ON DELETE CASCADE)",
        )
    }
}

val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
