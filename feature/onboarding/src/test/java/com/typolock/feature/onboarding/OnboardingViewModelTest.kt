package com.typolock.feature.onboarding

import com.typolock.domain.model.Settings
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Phase 4: finish persists goals + defaults and flips onboardingCompleted. */
class OnboardingViewModelTest {

    private class FakeSettingsRepository : SettingsRepository {
        val state = MutableStateFlow(Settings())
        override val settings: Flow<Settings> = state
        override suspend fun update(transform: (Settings) -> Settings) {
            state.update(transform)
        }

        override suspend fun resetAll() {
            state.value = Settings()
        }
    }

    @Before
    fun setUp() = Dispatchers.setMain(Dispatchers.Unconfined)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun finishPersistsSelections() = runTest {
        val repo = FakeSettingsRepository()
        val viewModel = OnboardingViewModel(repo)

        viewModel.finish(
            goals = setOf("study", "less_scrolling"),
            defaultDurationMin = 60,
            defaultModeId = "work",
            strictDefault = true,
        )
        advanceUntilIdle()

        val saved = repo.state.value
        assertEquals(listOf("less_scrolling", "study"), saved.goals)
        assertEquals(60, saved.defaultDurationMin)
        assertEquals("work", saved.defaultModeId)
        assertTrue(saved.strictDefault)
        assertTrue(saved.onboardingCompleted)
    }

    @Test
    fun finishSkippingOnlyMarksCompleted() = runTest {
        val repo = FakeSettingsRepository()
        val viewModel = OnboardingViewModel(repo)

        viewModel.finishSkipping()
        advanceUntilIdle()

        assertTrue(repo.state.value.onboardingCompleted)
        assertEquals(emptyList<String>(), repo.state.value.goals)
    }
}
