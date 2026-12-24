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

// Entity -> DTO (export) and DTO -> Entity (import). Ids are preserved so
// cross-references (habitId, sessionId, modeId) stay intact after restore.

fun Mode.toDto(): ModeDto = ModeDto(
    id = id, name = name, iconKey = iconKey,
    defaultDurationMin = defaultDurationMin, strictDefault = strictDefault,
    frictionType = frictionType, isBuiltIn = isBuiltIn, createdAt = createdAt,
)

fun ModeDto.toEntity(): Mode = Mode(
    id = id, name = name, iconKey = iconKey,
    defaultDurationMin = defaultDurationMin, strictDefault = strictDefault,
    frictionType = frictionType, isBuiltIn = isBuiltIn, createdAt = createdAt,
)

fun Habit.toDto(): HabitDto = HabitDto(
    id = id, title = title, iconKey = iconKey, scheduleJson = scheduleJson,
    targetType = targetType, targetValue = targetValue, reminderAt = reminderAt,
    linkedFocusMode = linkedFocusMode, sortOrder = sortOrder, archivedAt = archivedAt,
)

fun HabitDto.toEntity(): Habit = Habit(
    id = id, title = title, iconKey = iconKey, scheduleJson = scheduleJson,
    targetType = targetType, targetValue = targetValue, reminderAt = reminderAt,
    linkedFocusMode = linkedFocusMode, sortOrder = sortOrder, archivedAt = archivedAt,
)

fun HabitLog.toDto(): HabitLogDto = HabitLogDto(
    id = id, habitId = habitId, localDate = localDate,
    value = value, source = source, completedAt = completedAt,
)

fun HabitLogDto.toEntity(): HabitLog = HabitLog(
    id = id, habitId = habitId, localDate = localDate,
    value = value, source = source, completedAt = completedAt,
)

fun FocusSession.toDto(): FocusSessionDto = FocusSessionDto(
    id = id, startedAt = startedAt, endedAt = endedAt,
    plannedMin = plannedMin, modeId = modeId, status = status,
    strict = strict, parachuteUsed = parachuteUsed,
)

fun FocusSessionDto.toEntity(): FocusSession = FocusSession(
    id = id, startedAt = startedAt, endedAt = endedAt,
    plannedMin = plannedMin, modeId = modeId, status = status,
    strict = strict, parachuteUsed = parachuteUsed,
)

fun BlockRule.toDto(): BlockRuleDto = BlockRuleDto(
    id = id, packageName = packageName, label = label,
    modeId = modeId, enabled = enabled,
)

fun BlockRuleDto.toEntity(): BlockRule = BlockRule(
    id = id, packageName = packageName, label = label,
    modeId = modeId, enabled = enabled,
)

fun AllowlistItem.toDto(): AllowlistItemDto = AllowlistItemDto(
    id = id, packageName = packageName, label = label, modeId = modeId,
)

fun AllowlistItemDto.toEntity(): AllowlistItem = AllowlistItem(
    id = id, packageName = packageName, label = label, modeId = modeId,
)

fun PlannerEvent.toDto(): PlannerEventDto = PlannerEventDto(
    id = id, title = title, startAt = startAt, endAt = endAt,
    colourKey = colourKey, reminderAt = reminderAt,
    autoBlock = autoBlock, modeId = modeId,
)

fun PlannerEventDto.toEntity(): PlannerEvent = PlannerEvent(
    id = id, title = title, startAt = startAt, endAt = endAt,
    colourKey = colourKey, reminderAt = reminderAt,
    autoBlock = autoBlock, modeId = modeId,
)

fun Note.toDto(): NoteDto = NoteDto(
    id = id, title = title, body = body,
    createdAt = createdAt, updatedAt = updatedAt,
    pinned = pinned, wordCount = wordCount,
)

fun NoteDto.toEntity(): Note = Note(
    id = id, title = title, body = body,
    createdAt = createdAt, updatedAt = updatedAt,
    pinned = pinned, wordCount = wordCount,
)

fun Tag.toDto(): TagDto = TagDto(tagId = tagId, label = label)

fun TagDto.toEntity(): Tag = Tag(tagId = tagId, label = label)

fun NoteTag.toDto(): NoteTagDto = NoteTagDto(noteId = noteId, tagId = tagId)

fun NoteTagDto.toEntity(): NoteTag = NoteTag(noteId = noteId, tagId = tagId)

fun TowerFloor.toDto(): TowerFloorDto = TowerFloorDto(
    id = id, sessionId = sessionId, builtAt = builtAt,
)

fun TowerFloorDto.toEntity(): TowerFloor = TowerFloor(
    id = id, sessionId = sessionId, builtAt = builtAt,
)
