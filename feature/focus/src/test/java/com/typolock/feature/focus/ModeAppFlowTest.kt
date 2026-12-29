package com.typolock.feature.focus

import com.typolock.domain.model.AppEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ModeAppFlowTest {

    @Test
    fun listUpdatesDoNotResubscribeToTheSameMode() = runTest {
        val state = MutableStateFlow(FocusUiState(selectedModeId = "study"))
        val allowlist = MutableStateFlow(listOf(AppEntry("example.one", "One")))
        val blocklist = MutableStateFlow<List<AppEntry>>(emptyList())
        var allowlistSubscriptions = 0
        var blocklistSubscriptions = 0

        backgroundScope.launch {
            observeModeApps(
                selectedModeId = state.map { it.selectedModeId },
                allowlistFor = {
                    allowlistSubscriptions++
                    allowlist
                },
                blocklistFor = {
                    blocklistSubscriptions++
                    blocklist
                },
            ).collect { contents ->
                state.update { current ->
                    current.copy(
                        allowlist = contents.allowlist,
                        blocklist = contents.blocklist,
                    )
                }
            }
        }
        runCurrent()
        advanceUntilIdle()

        assertEquals(1, allowlistSubscriptions)
        assertEquals(1, blocklistSubscriptions)

        repeat(3) { index ->
            allowlist.value = allowlist.value + AppEntry("example.$index", "App $index")
            advanceUntilIdle()
        }

        assertEquals(1, allowlistSubscriptions)
        assertEquals(1, blocklistSubscriptions)
        assertEquals(4, state.value.allowlist.size)
    }
}
