package com.typolock.data.export

import androidx.room.withTransaction
import com.typolock.database.TypoLockDatabase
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
import com.typolock.domain.export.ImportResult
import com.typolock.domain.repository.DataExportRepository
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Full-data JSON backup. Export reads every DAO; import validates the
 * payload and replaces the whole database inside one transaction, so a
 * corrupt backup never leaves half a dataset behind.
 */
class AppDataExporter(
    private val database: TypoLockDatabase,
) : DataExportRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun exportJson(): String {
        val dto = AppDataDto(
            modes = database.modeDao().getAll().map { ModeDto.fromEntity(it) },
            habits = database.habitDao().getAll().map { HabitDto.fromEntity(it) },
            habitLogs = database.habitLogDao().getAll().map { HabitLogDto.fromEntity(it) },
            focusSessions = database.focusSessionDao().getAll().map { FocusSessionDto.fromEntity(it) },
            blockRules = database.blockRuleDao().getAll().map { BlockRuleDto.fromEntity(it) },
            allowlist = database.allowlistDao().getAll().map { AllowlistItemDto.fromEntity(it) },
            plannerEvents = database.plannerEventDao().getAll().map { PlannerEventDto.fromEntity(it) },
            notes = database.noteDao().getAll().map { NoteDto.fromEntity(it) },
            tags = database.tagDao().getAll().map { TagDto.fromEntity(it) },
            noteTags = database.tagDao().getAllNoteTags().map { NoteTagDto.fromEntity(it) },
            towerFloors = database.towerFloorDao().getAll().map { TowerFloorDto.fromEntity(it) },
        )
        return json.encodeToString(dto)
    }

    override suspend fun importJson(jsonText: String): ImportResult = runCatching {
        val dto = json.decodeFromString<AppDataDto>(jsonText)
        if (dto.version > AppDataDto().version) {
            return ImportResult.Failure("Backup version ${dto.version} is newer than this app")
        }
        database.withTransaction {
            database.habitLogDao().clearAll()
            database.habitDao().clearAll()
            database.focusSessionDao().clearAll()
            database.blockRuleDao().clearAll()
            database.allowlistDao().clearAll()
            database.plannerEventDao().clearAll()
            database.noteDao().clearAll()
            database.tagDao().clearNoteTags()
            database.tagDao().clearTags()
            database.towerFloorDao().clearAll()
            database.modeDao().clearAll()

            database.modeDao().insertAll(dto.modes.map { ModeDto.toEntity() })
            dto.habits.forEach { database.habitDao().insert(it.toEntity()) }
            dto.habitLogs.forEach { database.habitLogDao().insert(it.toEntity()) }
            dto.focusSessions.forEach { database.focusSessionDao().insert(it.toEntity()) }
            database.blockRuleDao().insertAll(dto.blockRules.map { BlockRuleDto.toEntity() })
            database.allowlistDao().insertAll(dto.allowlist.map { AllowlistItemDto.toEntity() })
            dto.plannerEvents.forEach { database.plannerEventDao().insert(it.toEntity()) }
            dto.notes.forEach { database.noteDao().insert(it.toEntity()) }
            dto.tags.forEach { database.tagDao().insertTag(it.toEntity()) }
            dto.noteTags.forEach { database.tagDao().insertNoteTag(it.toEntity()) }
            dto.towerFloors.forEach { database.towerFloorDao().insert(it.toEntity()) }
        }
        ImportResult.Success(dto.recordCount)
    }.getOrElse { error ->
        when (error) {
            is SerializationException, is IllegalArgumentException ->
                ImportResult.Failure("Invalid backup file: ${error.message}")
            else -> ImportResult.Failure("Import failed: ${error.message}")
        }
    }
}

