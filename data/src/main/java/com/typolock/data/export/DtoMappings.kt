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

fun ModeDto.Companion.fromEntity(e: Mode): ModeDto = ModeDto(
    id = e.id, name = e.name, iconKey = e.iconKey,
    defaultDurationMin = e.defaultDurationMin, strictDefault = e.strictDefault,
    frictionType = e.frictionType, isBuiltIn = e.isBuiltIn, createdAt = e.createdAt,
)

fun ModeDto.toEntity(): Mode = Mode(
    id = id, name = name, iconKey = iconKey,
    defaultDurationMin = defaultDurationMin, strictDefault = strictDefault,
    frictionType = frictionType, isBuiltIn = isBuiltIn, createdAt = createdAt,
)

fun HabitDto.Companion.fromEntity(e: Habit): HabitDto = HabitDto(
    id = e.id, title = e.title, iconKey = e.iconKey, scheduleJson = e.scheduleJson,
    targetType = e.targetType, targetValue = e.targetValue, reminderAt = e.reminderAt,
    linkedFocusMode = e.linkedFocusMode, sortOrder = e.sortOrder, archivedAt = e.archivedAt,
)

fun HabitDto.toEntity(): Habit = Habit(
    id = id, title = title, iconKey = iconKey, scheduleJson = scheduleJson,
    targetType = targetType, targetValue = targetValue, reminderAt = reminderAt,
    linkedFocusMode = linkedFocusMode, sortOrder = sortOrder, archivedAt = archivedAt,
)

fun HabitLogDto.Companion.fromEntity(e: HabitLog): HabitLogDto = HabitLogDto(
    id = e.id, habitId = e.habitId, localDate = e.localDate,
    value = e.value, source = e.source, completedAt = e.completedAt,
)

fun HabitLogDto.toEntity(): HabitLog = HabitLog(
    id = id, habitId = habitId, localDate = localDate,
    value = value, source = source, completedAt = completedAt,
)

fun FocusSessionDto.Companion.fromEntity(e: FocusSession): FocusSessionDto = FocusSessionDto(
    id = e.id, startedAt = e.startedAt, endedAt = e.endedAt,
    plannedMin = e.plannedMin, modeId = e.modeId, status = e.status,
    strict = e.strict, parachuteUsed = e.parachuteUsed,
)

fun FocusSessionDto.toEntity(): FocusSession = FocusSession(
    id = id, startedAt = startedAt, endedAt = endedAt,
    plannedMin = plannedMin, modeId = modeId, status = status,
    strict = strict, parachuteUsed = parachuteUsed,
)

fun BlockRuleDto.Companion.fromEntity(e: BlockRule): BlockRuleDto = BlockRuleDto(
    id = e.id, packageName = e.packageName, label = e.label,
    modeId = e.modeId, enabled = e.enabled,
)

fun BlockRuleDto.toEntity(): BlockRule = BlockRule(
    id = id, packageName = packageName, label = label,
    modeId = modeId, enabled = enabled,
)

fun AllowlistItemDto.Companion.fromEntity(e: AllowlistItem): AllowlistItemDto = AllowlistItemDto(
    id = e.id, packageName = e.packageName, label = e.label, modeId = e.modeId,
)

fun AllowlistItemDto.toEntity(): AllowlistItem = AllowlistItem(
    id = id, packageName = packageName, label = label, modeId = modeId,
)

fun PlannerEventDto.Companion.fromEntity(e: PlannerEvent): PlannerEventDto = PlannerEventDto(
    id = e.id, title = e.title, startAt = e.startAt, endAt = e.endAt,
    colourKey = e.colourKey, reminderAt = e.reminderAt,
    autoBlock = e.autoBlock, modeId = e.modeId,
)

fun PlannerEventDto.toEntity(): PlannerEvent = PlannerEvent(
    id = id, title = title, startAt = startAt, endAt = endAt,
    colourKey = colourKey, reminderAt = reminderAt,
    autoBlock = autoBlock, modeId = modeId,
)

fun NoteDto.Companion.fromEntity(e: Note): NoteDto = NoteDto(
    id = e.id, title = e.title, body = e.body,
    createdAt = e.createdAt, updatedAt = e.updatedAt,
    pinned = e.pinned, wordCount = e.wordCount,
)

fun NoteDto.toEntity(): Note = Note(
    id = id, title = title, body = body,
    createdAt = createdAt, updatedAt = updatedAt,
    pinned = pinned, wordCount = wordCount,
)

fun TagDto.Companion.fromEntity(e: Tag): TagDto = TagDto(tagId = e.tagId, label = e.label)

fun TagDto.toEntity(): Tag = Tag(tagId = tagId, label = label)

fun NoteTagDto.Companion.fromEntity(e: NoteTag): NoteTagDto = NoteTagDto(noteId = e.noteId, tagId = e.tagId)

fun NoteTagDto.toEntity(): NoteTag = NoteTag(noteId = noteId, tagId = tagId)

fun TowerFloorDto.Companion.fromEntity(e: TowerFloor): TowerFloorDto = TowerFloorDto(
    id = e.id, sessionId = e.sessionId, builtAt = e.builtAt,
)

fun TowerFloorDto.toEntity(): TowerFloor = TowerFloor(
    id = id, sessionId = sessionId, builtAt = builtAt,
)
