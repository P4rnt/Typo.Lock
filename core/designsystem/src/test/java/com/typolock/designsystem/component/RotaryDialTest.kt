package com.typolock.designsystem.component

import org.junit.Assert.assertEquals
import org.junit.Test

/** Phase 1: dial snap logic — pure function, no Android UI involved. */
class RotaryDialTest {

    @Test
    fun snapsDownBelowHalfStep() {
        assertEquals(45, snapDurationMinutes(47))
        assertEquals(45, snapDurationMinutes(46))
    }

    @Test
    fun snapsUpAtHalfStep() {
        assertEquals(50, snapDurationMinutes(48))
        assertEquals(50, snapDurationMinutes(49))
    }

    @Test
    fun clampsToDialRange() {
        assertEquals(DIAL_MIN_MINUTES, snapDurationMinutes(0))
        assertEquals(DIAL_MIN_MINUTES, snapDurationMinutes(2))
        assertEquals(DIAL_MAX_MINUTES, snapDurationMinutes(300))
        assertEquals(DIAL_MAX_MINUTES, snapDurationMinutes(239))
    }

    @Test
    fun presetsStayOnGrid() {
        listOf(25, 45, 60, 90).forEach { preset ->
            assertEquals(preset, snapDurationMinutes(preset))
        }
    }
}
