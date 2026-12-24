package com.typolock.data.profile

import android.content.Context
import com.typolock.data.planner.PlannerRepositoryImpl
import com.typolock.data.widget.WidgetUpdater
import com.typolock.domain.export.ImportResult

import com.typolock.data.export.AppDataExporter
import com.typolock.data.seed.DatabaseSeeder
import com.typolock.database.TypoLockDatabase
import com.typolock.database.entity.FocusSession
import com.typolock.domain.habit.StreakCalculator
import com.typolock.domain.model.Settings
import com.typolock.domain.profile.InsightsCalculator
import com.typolock.domain.profile.LevelCalculator
import com.typolock.domain.profile.ProfileStats
import com.typolock.domain.profile.SessionMinutes
import com.typolock.domain.profile.StatsCalculator
import com.typolock.domain.profile.TowerFloor
import com.typolock.domain.repository.ProfileRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * S15 profile stats (Phase 10). Four live streams feed the math;
 * best-streak is computed one-shot per emission from habit logs
 * (mirrors the Habits screen's streak computation).
 */
class ProfileRepositoryImpl(
    context: Context,
    private val database: TypoLockDatabase,
    private val settingsRepository: SettingsRepository,
) : ProfileRepository {

    private val appContext: Context = context.applicationContext

    private val exporter = AppDataExporter(database)

    private data class CoreStats(
        val floors: Int,
        val sessions: List<SessionMinutes>,
        val parachuteUsedAt: List<Long>,
        val wordsTyped: Int,
        val settings: Settings,
    )

    override fun observeStats(): Flow<ProfileStats> = flow {
        val floors = database.towerFloorDao().observeFloorCount()
        val sessions = database.focusSessionDao().observeAll()
        val notes = database.noteDao().observeAll()
        val settings = settingsRepository.settings
        combine(floors, sessions, notes, settings) { floorCount, sessionRows, noteRows, settingsValue ->
            CoreStats(
                floors = floorCount,
                sessions = sessionRows.mapNotNull { session ->
                    val endedAt = session.endedAt ?: return@mapNotNull null
                    if (session.status != FocusSession.STATUS_COMPLETED) {
                        return@mapNotNull null
                    }
                    val minutes = ((endedAt - session.startedAt) / 60_000L)
                        .toInt().coerceAtLeast(0)
                    SessionMinutes(endedAtEpochMs = endedAt, minutes = minutes)
                },
                parachuteUsedAt = sessionRows
                    .filter { it.parachuteUsed }
                    .mapNotNull { it.endedAt ?: it.startedAt },
                wordsTyped = noteRows.sumOf { it.wordCount },
                settings = settingsValue,
            )
        }.collect { core ->
            emit(toProfileStats(core))
        }
    }

    private suspend fun toProfileStats(core: CoreStats): ProfileStats {
        val now = System.currentTimeMillis()
        val usedThisMonth = StatsCalculator.parachutesUsedThisMonth(
            core.parachuteUsedAt,
            now,
        )
        return ProfileStats(
            floors = core.floors,
            level = LevelCalculator.levelFor(core.floors),
            floorsToNextLevel = LevelCalculator.floorsToNext(core.floors),
            progressToNextLevel = LevelCalculator.progressToNext(core.floors),
            hoursSaved = StatsCalculator.formatHours(
                StatsCalculator.totalMinutes(core.sessions),
            ),
            weeklyHoursSaved = StatsCalculator.formatHours(
                StatsCalculator.weeklyMinutes(core.sessions, now),
            ),
            parachutesLeft = (core.settings.parachutesPerMonth - usedThisMonth)
                .coerceAtLeast(0),
            parachutesPerMonth = core.settings.parachutesPerMonth,
            bestStreakDays = bestStreakDays(),
            wordsTyped = core.wordsTyped,
            userName = core.settings.userName,
        )
    }

    private suspend fun bestStreakDays(): Int {
        val habits = database.habitDao().getAll().filter { it.archivedAt == null }
        if (habits.isEmpty()) return 0
        val logsByHabit = database.habitLogDao().getAll().groupBy { it.habitId }
        val today = LocalDate.now()
        return habits.maxOfOrNull { habit ->
            val completed = logsByHabit[habit.id].orEmpty()
                .mapNotNull { log ->
                    runCatching { LocalDate.parse(log.localDate) }.getOrNull()
                }
                .toSet()
            val frozen = database.streakFreezeDao().getFreezeDates(habit.id)
                .mapNotNull { date ->
                    runCatching { LocalDate.parse(date) }.getOrNull()
                }
                .toSet()
            StreakCalculator.computeStreak(today, completed, frozen, habit.scheduleJson)
        } ?: 0
    }

    override fun observeFloors(): Flow<List<TowerFloor>> =
        database.towerFloorDao().observeAll().map { floors ->
            floors.map { floor ->
                TowerFloor(id = floor.id, builtAtEpochMs = floor.builtAt)
            }
        }

    override suspend fun exportJson(): String = exporter.exportJson()

    override suspend fun insights(): InsightsCalculator.Insights =
        withContext(Dispatchers.IO) {
            val modeNames = database.modeDao().getAll().associate { it.id to it.name }
            val facts = database.focusSessionDao().getAll()
                .filter { it.endedAt != null }
                .map { row ->
                    InsightsCalculator.SessionFact(
                        startedAtEpochMs = row.startedAt,
                        endedAtEpochMs = row.endedAt ?: row.startedAt,
                        plannedMin = row.plannedMin,
                        modeId = row.modeId,
                        modeName = modeNames[row.modeId] ?: row.modeId,
                        status = row.status,
                        parachuteUsed = row.parachuteUsed,
                    )
                }
            val today = LocalDate.now()
            val windowStart = today.minusDays(6)
            val activeHabits = database.habitDao().getActive()
            val logs = database.habitLogDao().getAll()
            var scheduled = 0
            var completedCount = 0
            for (habit in activeHabits) {
                for (offset in 0L..6L) {
                    val day = windowStart.plusDays(offset)
                    if (StreakCalculator.isScheduledOn(habit.scheduleJson, day)) {
                        scheduled++
                    }
                }
            }
            completedCount = logs.count { log ->
                val day = runCatching { LocalDate.parse(log.localDate) }.getOrNull()
                day != null && day >= windowStart && activeHabits.any { it.id == log.habitId }
            }
            val words = database.noteDao().getAll().sumOf { it.wordCount }
            InsightsCalculator.compute(
                sessions = facts,
                habitCompletedLast7 = completedCount,
                habitScheduledLast7 = scheduled,
                wordsTyped = words,
                today = today,
            )
        }

    override suspend fun importJson(jsonText: String): ImportResult {
        val result = exporter.importJson(jsonText)
        if (result is ImportResult.Success) {
            withContext(Dispatchers.IO) {
                // Import writes notes directly, bypassing the FTS sync in
                // NoteRepositoryImpl — rebuild the index from scratch.
                val db = database.openHelper.writableDatabase
                db.execSQL("DELETE FROM notes_fts")
                for (note in database.noteDao().getAll()) {
                    db.execSQL(
                        "INSERT INTO notes_fts(rowid, title, body) VALUES (?, ?, ?)",
                        arrayOf<Any?>(note.id, note.title, note.body),
                    )
                }
                // Planner/mode data was replaced wholesale: re-arm alarms
                // and refresh widgets so nothing points at stale rows.
                runCatching {
                    PlannerRepositoryImpl(appContext, database).rescheduleAutoBlocks()
                }
                WidgetUpdater.updateAll(appContext)
            }
        }
        return result
    }

    override suspend fun deleteEverything() {
        withContext(Dispatchers.IO) {
            database.tagDao().clearNoteTags()
            database.tagDao().clearTags()
            database.noteDao().clearAll()
            database.openHelper.writableDatabase.execSQL("DELETE FROM notes_fts")
            database.towerFloorDao().clearAll()
            database.focusSessionDao().clearAll()
            database.habitLogDao().clearAll()
            database.streakFreezeDao().clearAll()
            database.habitDao().clearAll()
            database.plannerEventDao().clearAll()
            database.blockRuleDao().clearAll()
            database.allowlistDao().clearAll()
            database.modeDao().clearAll()
            DatabaseSeeder(database.modeDao(), database.allowlistDao()).seedIfNeeded()
            settingsRepository.resetAll()
        }
    }
}
