package com.typolock.data.export

import kotlinx.serialization.Serializable

/**
 * JSON DTOs for full-data export / import. Kept separate from Room
 * entities so the backup format can evolve without schema migrations.
 */

@Serializable
data class ModeDto(
    val id: String,
    val name: String,
    val iconKey: String,
    val defaultDurationMin: Int,
    val strictDefault: Boolean,
    val frictionType: String = "breathing",
    val isBuiltIn: Boolean,
    val createdAt: Long,
)

@Serializable
data class HabitDto(
    val id: Long,
    val title: String,
    val iconKey: String,
    val scheduleJson: String,
    val targetType: String,
    val targetValue: Int,
    val reminderAt: Long?,
    val linkedFocusMode: String?,
    val sortOrder: Int,
    val archivedAt: Long?,
)

@Serializable
data class HabitLogDto(
    val id: Long,
    val habitId: Long,
    val localDate: String,
    val value: Int,
    val source: String,
    val completedAt: Long,
)

@Serializable
data class FocusSessionDto(
    val id: Long,
    val startedAt: Long,
    val endedAt: Long?,
    val plannedMin: Int,
    val modeId: String,
    val status: String,
    val strict: Boolean,
    val parachuteUsed: Boolean,
)

@Serializable
data class BlockRuleDto(
    val id: Long,
    val packageName: String,
    val label: String,
    val modeId: String,
    val enabled: Boolean,
)

@Serializable
data class AllowlistItemDto(
    val id: Long,
    val packageName: String,
    val label: String,
    val modeId: String,
)

@Serializable
data class PlannerEventDto(
    val id: Long,
    val title: String,
    val startAt: Long,
    val endAt: Long,
    val colourKey: String,
    val reminderAt: Long?,
    val autoBlock: Boolean,
    val modeId: String?,
)

@Serializable
data class NoteDto(
    val id: Long,
    val title: String,
    val body: String,
    val createdAt: Long,
    val updatedAt: Long,
    val pinned: Boolean,
    val wordCount: Int,
)

@Serializable
data class TagDto(
    val tagId: String,
    val label: String,
)

@Serializable
data class NoteTagDto(
    val noteId: Long,
    val tagId: String,
)

@Serializable
data class TowerFloorDto(
    val id: Long,
    val sessionId: Long,
    val builtAt: Long,
)

@Serializable
data class AppDataDto(
    val version: Int = 1,
    val modes: List<ModeDto> = emptyList(),
    val habits: List<HabitDto> = emptyList(),
    val habitLogs: List<HabitLogDto> = emptyList(),
    val focusSessions: List<FocusSessionDto> = emptyList(),
    val blockRules: List<BlockRuleDto> = emptyList(),
    val allowlist: List<AllowlistItemDto> = emptyList(),
    val plannerEvents: List<PlannerEventDto> = emptyList(),
    val notes: List<NoteDto> = emptyList(),
    val tags: List<TagDto> = emptyList(),
    val noteTags: List<NoteTagDto> = emptyList(),
    val towerFloors: List<TowerFloorDto> = emptyList(),
) {
    val recordCount: Int
        get() = modes.size + habits.size + habitLogs.size + focusSessions.size +
            blockRules.size + allowlist.size + plannerEvents.size + notes.size +
            tags.size + noteTags.size + towerFloors.size
}
