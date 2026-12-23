package com.typolock.domain.planner

/** Category colour keys for time blocks (PLAN S12: 5 category colours). */
enum class PlannerColour(val key: String, val label: String) {
    ORANGE("orange", "Study"),
    BLUE("blue", "Work"),
    GREEN("green", "Health"),
    PURPLE("purple", "Personal"),
    GRAY("gray", "Other"),
    ;

    companion object {
        /** Orange is the study default (PLAN S12). */
        val DEFAULT: PlannerColour = ORANGE

        fun fromKey(key: String?): PlannerColour =
            entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/**
 * A time block on the Plan Day Timeline (PLAN S11/S12). [autoBlock]
 * means an alarm starts a focus session at [startAt] (consent is the
 * S12 toggle itself). [modeId] is null for plain blocks.
 */
data class PlannerEvent(
    val id: Long = 0,
    val title: String,
    val startAt: Long,
    val endAt: Long,
    val colourKey: String = PlannerColour.DEFAULT.key,
    val reminderAt: Long? = null,
    val autoBlock: Boolean = false,
    val modeId: String? = null,
) {
    val colour: PlannerColour get() = PlannerColour.fromKey(colourKey)

    /** Session length in whole minutes (min 1) — drives Auto-Block. */
    val durationMin: Int
        get() = ((endAt - startAt) / 60_000L).toInt().coerceAtLeast(1)

    val isValid: Boolean
        get() = title.isNotBlank() && endAt > startAt
}
