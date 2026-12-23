package com.typolock.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.launch

/**
 * Onboarding persistence (Phase 4). The pager itself is UI state; this
 * ViewModel only writes the final choices into DataStore. MainActivity
 * observes the settings flow and swaps to the tab shell when
 * onboardingCompleted flips true — Skip and Not-now both end there.
 */
class OnboardingViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    /** Normal finish: goals + step-2 defaults saved, onboarding marked done. */
    fun finish(
        goals: Set<String>,
        defaultDurationMin: Int,
        defaultModeId: String,
        strictDefault: Boolean,
    ) {
        viewModelScope.launch {
            settingsRepository.update { settings ->
                settings.copy(
                    goals = goals.sorted(),
                    defaultDurationMin = defaultDurationMin,
                    defaultModeId = defaultModeId,
                    strictDefault = strictDefault,
                    onboardingCompleted = true,
                )
            }
        }
    }

    /** Skip / Not now: value first, permission later — just mark done. */
    fun finishSkipping() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(onboardingCompleted = true) }
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(OnboardingViewModel::class.java))
            return OnboardingViewModel(settingsRepository) as T
        }
    }
}
