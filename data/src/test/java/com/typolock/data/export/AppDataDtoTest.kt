package com.typolock.data.export

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/** Phase 3: backup JSON round-trips without losing fields or references. */
class AppDataDtoTest {

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun roundTripPreservesData() {
        val original = AppDataDto(
            modes = listOf(
                ModeDto(
                    id = "study", name = "Study", iconKey = "book-open",
                    defaultDurationMin = 45, strictDefault = false,
                    frictionType = "breathing", isBuiltIn = true, createdAt = 1_000L,
                ),
            ),
            habits = listOf(
                HabitDto(7L, "Deep Study", "zap", "[0,1,2,3,4,5,6]", "duration", 45, null, "study", 0, null),
            ),
            habitLogs = listOf(
                HabitLogDto(3L, 7L, "2026-12-23", 45, "focus", 1_700_000_000_000L),
            ),
            notes = listOf(
                NoteDto(5L, "Day 14", "body", 1L, 2L, true, 12),
            ),
            tags = listOf(TagDto("journal", "journal")),
            noteTags = listOf(NoteTagDto(5L, "journal")),
        )

        val encoded = json.encodeToString(AppDataDto.serializer(), original)
        val decoded = json.decodeFromString(AppDataDto.serializer(), encoded)

        assertEquals(original, decoded)
        assertEquals(6, decoded.recordCount)
    }

    @Test
    fun unknownKeysAreIgnoredForFutureVersions() {
        val decoded = json.decodeFromString(
            AppDataDto.serializer(),
            """{"version":1,"modes":[],"futureField":42}""",
        )
        assertEquals(1, decoded.version)
    }
}
