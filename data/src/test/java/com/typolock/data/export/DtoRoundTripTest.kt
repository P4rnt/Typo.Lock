package com.typolock.data.export

import com.typolock.database.entity.AllowlistItem
import com.typolock.database.entity.BlockRule
import com.typolock.database.entity.FocusSession
import com.typolock.database.entity.Habit
import com.typolock.database.entity.HabitLog
import com.typolock.database.entity.Mode
import com.typolock.database.entity.Note
import com.typolock.database.entity.NoteTag
import com.typolock.database.entity.PlannerEvent
import com.typolock.database.entity.Tag
import com.typolock.database.entity.TowerFloor
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Export/import round-trip (Phase 10 test spec): every entity must
 * survive entity → DTO → entity unchanged, ids included, so a restored
 * backup keeps its cross-references intact.
 */
class DtoRoundTripTest {

    @Test
    fun modeRoundTrips() {
        val entity = Mode(
            id = "study", name = "Study", iconKey = "book_open",
            defaultDurationMin = 45, strictDefault = true,
            frictionType = "math", isBuiltIn = false, createdAt = 100L,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun habitRoundTrips() {
        val entity = Habit(
            id = 1, title = "Read", iconKey = "book", scheduleJson = "[0,1,2]",
            targetType = "duration", targetValue = 20, reminderAt = 500L,
            linkedFocusMode = "study", sortOrder = 3, archivedAt = null,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun habitLogRoundTrips() {
        val entity = HabitLog(
            id = 1, habitId = 1, localDate = "2026-12-23",
            value = 1, source = "focus", completedAt = 200L,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun focusSessionRoundTrips() {
        val entity = FocusSession(
            id = 1, startedAt = 1_000L, endedAt = 2_000L, plannedMin = 25,
            modeId = "study", status = "completed", strict = true,
            parachuteUsed = false,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun blockRuleRoundTrips() {
        val entity = BlockRule(
            id = 1, packageName = "com.example.app", label = "Example",
            modeId = "study", enabled = false,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun allowlistItemRoundTrips() {
        val entity = AllowlistItem(
            id = 1, packageName = "com.reader.app", label = "Reader", modeId = "study",
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun plannerEventRoundTrips() {
        val entity = PlannerEvent(
            id = 1, title = "DSA", startAt = 100L, endAt = 200L,
            colourKey = "blue", reminderAt = 50L, autoBlock = true, modeId = "study",
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun noteRoundTrips() {
        val entity = Note(
            id = 1, title = "T", body = "B #x", createdAt = 1L, updatedAt = 2L,
            pinned = true, wordCount = 3,
        )
        assertEquals(entity, entity.toDto().toEntity())
    }

    @Test
    fun tagAndNoteTagRoundTrip() {
        val tag = Tag(tagId = "study", label = "Study")
        assertEquals(tag, tag.toDto().toEntity())

        val link = NoteTag(noteId = 1, tagId = "study")
        assertEquals(link, link.toDto().toEntity())
    }

    @Test
    fun towerFloorRoundTrips() {
        val entity = TowerFloor(id = 1, sessionId = 9, builtAt = 12_345L)
        assertEquals(entity, entity.toDto().toEntity())
    }
}
