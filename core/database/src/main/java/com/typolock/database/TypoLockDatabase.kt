package com.typolock.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.typolock.database.dao.AllowlistDao
import com.typolock.database.dao.BlockRuleDao
import com.typolock.database.dao.FocusSessionDao
import com.typolock.database.dao.HabitDao
import com.typolock.database.dao.HabitLogDao
import com.typolock.database.dao.ModeDao
import com.typolock.database.dao.NoteDao
import com.typolock.database.dao.PlannerEventDao
import com.typolock.database.dao.StreakFreezeDao
import com.typolock.database.dao.TagDao
import com.typolock.database.dao.TowerFloorDao
import com.typolock.database.entity.AllowlistItem
import com.typolock.database.entity.BlockRule
import com.typolock.database.entity.FocusSession
import com.typolock.database.entity.Habit
import com.typolock.database.entity.HabitLog
import com.typolock.database.entity.Mode
import com.typolock.database.entity.Note
import com.typolock.database.entity.NoteFts
import com.typolock.database.entity.NoteTag
import com.typolock.database.entity.PlannerEvent
import com.typolock.database.entity.StreakFreeze
import com.typolock.database.entity.Tag
import com.typolock.database.entity.TowerFloor

/**
 * Room source of truth for notes, habits, events and sessions (PLAN §5).
 * Version 1 ships with schema export ON and strict migrations — any
 * schema change from Phase 4 on needs a real Migration, never a wipe.
 */
@Database(
    entities = [
        Mode::class,
        Habit::class,
        HabitLog::class,
        FocusSession::class,
        BlockRule::class,
        AllowlistItem::class,
        PlannerEvent::class,
        Note::class,
        NoteFts::class,
        Tag::class,
        NoteTag::class,
        TowerFloor::class,
        StreakFreeze::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class TypoLockDatabase : RoomDatabase() {
    abstract fun modeDao(): ModeDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun blockRuleDao(): BlockRuleDao
    abstract fun allowlistDao(): AllowlistDao
    abstract fun plannerEventDao(): PlannerEventDao
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
    abstract fun towerFloorDao(): TowerFloorDao
    abstract fun streakFreezeDao(): StreakFreezeDao

    companion object {
        const val DATABASE_NAME = "typolock.db"
    }
}
