package com.typolock.feature.focus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Phase 5: Suitcase cap — 5 apps max, no more. */
class AllowlistRulesTest {

    @Test
    fun capIsFive() {
        assertEquals(5, AllowlistRules.MAX)
    }

    @Test
    fun canAddBelowCap() {
        assertTrue(AllowlistRules.canAdd(0))
        assertTrue(AllowlistRules.canAdd(4))
    }

    @Test
    fun cannotAddAtCap() {
        assertFalse(AllowlistRules.canAdd(5))
        assertFalse(AllowlistRules.canAdd(6))
    }

    @Test
    fun validityRange() {
        assertTrue(AllowlistRules.isValid(0))
        assertTrue(AllowlistRules.isValid(5))
        assertFalse(AllowlistRules.isValid(6))
        assertFalse(AllowlistRules.isValid(-1))
    }
}
