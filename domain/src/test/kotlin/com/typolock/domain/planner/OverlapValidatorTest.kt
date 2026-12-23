package com.typolock.domain.planner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlapValidatorTest {

    private fun event(
        id: Long = 0,
        start: Long,
        end: Long,
        autoBlock: Boolean = true,
        title: String = "Block",
    ) = PlannerEvent(id = id, title = title, startAt = start, endAt = end, autoBlock = autoBlock)

    @Test
    fun detectsStrictOverlap() {
        assertTrue(OverlapValidator.overlaps(event(start = 100, end = 200), event(start = 150, end = 250)))
        assertTrue(OverlapValidator.overlaps(event(start = 100, end = 300), event(start = 120, end = 130)))
    }

    @Test
    fun touchingEdgesDoNotOverlap() {
        assertTrue(!OverlapValidator.overlaps(event(start = 100, end = 200), event(start = 200, end = 300)))
        assertTrue(!OverlapValidator.overlaps(event(start = 200, end = 300), event(start = 100, end = 200)))
    }

    @Test
    fun plainBlocksNeverConflict() {
        val candidate = event(start = 100, end = 200, autoBlock = false)
        val existing = listOf(event(id = 1, start = 150, end = 250))
        assertNull(OverlapValidator.firstConflict(candidate, existing))
        assertTrue(OverlapValidator.conflicts(candidate, existing).isEmpty())
    }

    @Test
    fun firstConflictIsEarliestAutoBlock() {
        val candidate = event(start = 100, end = 500)
        val existing = listOf(
            event(id = 2, start = 300, end = 400, title = "Later"),
            event(id = 1, start = 120, end = 200, title = "Earlier"),
            event(id = 3, start = 600, end = 700, title = "No overlap"),
        )
        assertEquals("Earlier", OverlapValidator.firstConflict(candidate, existing)?.title)
    }

    @Test
    fun sameEventDoesNotConflictWithItself() {
        val candidate = event(id = 5, start = 100, end = 200)
        assertNull(OverlapValidator.firstConflict(candidate, listOf(candidate)))
    }

    @Test
    fun nonAutoBlockExistingIsIgnored() {
        val candidate = event(start = 100, end = 200)
        val existing = listOf(event(id = 1, start = 150, end = 250, autoBlock = false))
        assertNull(OverlapValidator.firstConflict(candidate, existing))
    }
}
