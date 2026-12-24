package com.typolock.domain.profile

/**
 * Tower levels (Phase 10, S15). Thresholds are floor counts —
 * one completed session builds one floor (PLAN decision defaults).
 */
enum class Level(val displayName: String, val minFloors: Int) {
    NOVICE("Novice", 0),
    FOCUSED("Focused", 10),
    MONK("Monk", 25),
    ZEN_MASTER("Zen Master", 50),
}

object LevelCalculator {

    fun levelFor(floors: Int): Level =
        Level.entries.last { floors >= it.minFloors }

    /** Floors still needed for the next level, or null at max level. */
    fun floorsToNext(floors: Int): Int? {
        val next = Level.entries.firstOrNull { it.minFloors > floors } ?: return null
        return next.minFloors - floors
    }

    /** 0f..1f progress from the current level toward the next one. */
    fun progressToNext(floors: Int): Float {
        val current = levelFor(floors)
        val next = Level.entries.firstOrNull { it.minFloors > floors } ?: return 1f
        val span = (next.minFloors - current.minFloors).toFloat()
        return ((floors - current.minFloors) / span).coerceIn(0f, 1f)
    }
}
