package com.typolock.domain.planner

/**
 * Overlap check for time blocks (PLAN S12, decision D7): when two
 * Auto-Block events overlap, the first one wins. The caller shows a
 * warning and keeps the earlier event — the new one is refused
 * (never silently dropped).
 */
object OverlapValidator {

    /** True when [candidate] strictly overlaps [existing] (touching edges OK). */
    fun overlaps(candidate: PlannerEvent, existing: PlannerEvent): Boolean =
        candidate.startAt < existing.endAt && existing.startAt < candidate.endAt

    /**
     * Returns the first existing event that conflicts with [candidate],
     * or null when the candidate fits. A candidate is refused only
     * against Auto-Block events or when itself Auto-Block — plain
     * blocks can sit next to anything.
     */
    fun firstConflict(candidate: PlannerEvent, existing: List<PlannerEvent>): PlannerEvent? {
        if (!candidate.autoBlock) return null
        return existing
            .filter { it.id != candidate.id && it.autoBlock }
            .filter { overlaps(candidate, it) }
            .minByOrNull { it.startAt }
    }

    /** All existing events conflicting with [candidate] (sorted by start). */
    fun conflicts(candidate: PlannerEvent, existing: List<PlannerEvent>): List<PlannerEvent> {
        if (!candidate.autoBlock) return emptyList()
        return existing
            .filter { it.id != candidate.id && it.autoBlock }
            .filter { overlaps(candidate, it) }
            .sortedBy { it.startAt }
    }
}
