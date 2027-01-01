package com.typolock.data.session

import com.typolock.data.widget.WidgetUpdater
import com.typolock.platform.AppSoundPlayer
import com.typolock.platform.Haptics

import android.content.Context
import com.typolock.database.TypoLockDatabase
import com.typolock.database.entity.FocusSession
import com.typolock.database.entity.HabitLog
import com.typolock.database.entity.TowerFloor
import com.typolock.domain.model.AppEntry
import com.typolock.platform.ActiveSession
import com.typolock.platform.SessionForegroundService
import com.typolock.platform.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** How a session ended. Only COMPLETED earns a tower floor + auto-tick. */
enum class SessionEndReason { COMPLETED, ENDED_EARLY, PARACHUTE }

/** What the Session Complete screen (S08) needs to show. */
data class SessionSummary(
    val sessionId: Long,
    val modeName: String,
    val plannedMin: Int,
    val focusedMin: Int,
    val distractionCount: Int,
    val floorBuilt: Boolean,
    val habitAutoTicked: Boolean,
    val parachuteUsed: Boolean,
)

/**
 * Session lifecycle (Phase 6): start writes the Room record + live
 * [SessionStore] + foreground service; finalise closes the record,
 * builds a tower floor and auto-ticks the linked habit on completion.
 */
class SessionManager(
    private val context: Context,
    private val database: TypoLockDatabase,
    private val sessionStore: SessionStore,
) {

    // A lock screen can receive completion callbacks from multiple lifecycle paths.
    // Serialize finalization so one session cannot award duplicate tower floors.
    private val finalizationMutex = Mutex()

    suspend fun startSession(
        modeId: String,
        modeName: String,
        durationMin: Int,
        strict: Boolean,
        allowlist: List<AppEntry>,
        blocklist: List<AppEntry>,
        blockingEnabled: Boolean = true,
    ): ActiveSession = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val rowId = database.focusSessionDao().insert(
            FocusSession(
                startedAt = now,
                endedAt = null,
                plannedMin = durationMin,
                modeId = modeId,
                status = FocusSession.STATUS_RUNNING,
                strict = strict,
                parachuteUsed = false,
            ),
        )
        val session = ActiveSession(
            sessionId = rowId,
            modeId = modeId,
            modeName = modeName,
            plannedMin = durationMin,
            startedAt = now,
            endsAt = now + durationMin * 60_000L,
            strict = strict,
            allowlist = allowlist.map { it.packageName }.toSet(),
            blocklist = blocklist.map { it.packageName }.toSet(),
            blockingEnabled = blockingEnabled,
        )
        sessionStore.save(session)
        SessionForegroundService.start(context, session)
        AppSoundPlayer.playNamed(context, "sound_start")
        WidgetUpdater.updateAll(context)
        session
    }

    suspend fun finalizeSession(reason: SessionEndReason): SessionSummary? = withContext(Dispatchers.IO) {
        finalizationMutex.withLock {
            val session = sessionStore.load() ?: return@withLock null
            val row = database.focusSessionDao().getById(session.sessionId)
                ?: return@withLock null
            // Finalization is idempotent: only a RUNNING row may transition or
            // award completion side-effects. Keep the live store if the DB row
            // cannot be found so recovery does not silently discard the session.
            if (row.status != FocusSession.STATUS_RUNNING) return@withLock null

            val now = System.currentTimeMillis()
            val status = when (reason) {
                SessionEndReason.COMPLETED -> FocusSession.STATUS_COMPLETED
                SessionEndReason.ENDED_EARLY -> FocusSession.STATUS_ENDED_EARLY
                SessionEndReason.PARACHUTE -> FocusSession.STATUS_PARACHUTE
            }
            database.focusSessionDao().update(
                row.copy(
                    endedAt = now,
                    status = status,
                    parachuteUsed = session.parachuteUsed || reason == SessionEndReason.PARACHUTE,
                ),
            )

            var floorBuilt = false
            var habitAutoTicked = false
            if (reason == SessionEndReason.COMPLETED) {
                database.towerFloorDao().insert(
                    TowerFloor(sessionId = session.sessionId, builtAt = now),
                )
                floorBuilt = true
                val linked = database.habitDao().getByLinkedMode(session.modeId)
                if (linked != null) {
                    database.habitLogDao().insert(
                        HabitLog(
                            habitId = linked.id,
                            localDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                            value = session.plannedMin,
                            source = HabitLog.SOURCE_FOCUS,
                            completedAt = now,
                        ),
                    )
                    habitAutoTicked = true
                }
            }

            if (reason == SessionEndReason.COMPLETED) {
                Haptics.confirm(context)
                AppSoundPlayer.playNamed(context, "sound_chime")
            }
            sessionStore.clear()
            WidgetUpdater.updateAll(context)
            SessionForegroundService.stop(context)

            SessionSummary(
                sessionId = session.sessionId,
                modeName = session.modeName,
                plannedMin = session.plannedMin,
                focusedMin = ((now - session.startedAt) / 60_000).toInt().coerceAtLeast(1),
                distractionCount = session.distractionCount,
                floorBuilt = floorBuilt,
                habitAutoTicked = habitAutoTicked,
                parachuteUsed = reason == SessionEndReason.PARACHUTE,
            )
        }
    }

    fun getActiveSession(): ActiveSession? = sessionStore.load()

    suspend fun getTowerFloorCount(): Int = withContext(Dispatchers.IO) {
        database.towerFloorDao().getAll().size
    }

    /** Parachutes used in the current calendar month (2/month cap, S06). */
    suspend fun getParachutesUsedThisMonth(): Int = withContext(Dispatchers.IO) {
        val monthStart = LocalDate.now()
            .withDayOfMonth(1)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        database.focusSessionDao().getAll()
            .count { it.status == FocusSession.STATUS_PARACHUTE && (it.endedAt ?: 0L) >= monthStart }
    }
}
