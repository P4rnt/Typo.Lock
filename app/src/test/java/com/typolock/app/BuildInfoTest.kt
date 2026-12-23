package com.typolock.app

import com.typolock.common.BuildInfo
import org.junit.Assert.assertEquals
import org.junit.Test

/** Phase 0 smoke test: the app module links against :core:common. */
class BuildInfoTest {
    @Test
    fun appIdIsTypoLock() {
        assertEquals("com.typolock.app", BuildInfo.APP_ID)
        assertEquals("TYPO·LOCK", BuildInfo.APP_NAME)
    }
}
