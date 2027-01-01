package com.typolock.feature.blocker

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.data.session.SessionEndReason
import com.typolock.data.session.SessionManager
import com.typolock.data.session.SessionSummary
import com.typolock.domain.model.Settings
import com.typolock.domain.repository.SettingsRepository
import com.typolock.platform.ActiveSession
import com.typolock.platform.OpenPassStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LockUiState(
    val session: ActiveSession? = null,
    val towerFloorCount: Int = 0,
    val parachutesUsedThisMonth: Int = 0,
    val parachuteLimit: Int = 2,
    val frictionType: String = "breathing",
    val summary: SessionSummary? = null,
    val sessionLoaded: Boolean = false,
) {
    val parachutesLeft: Int get() = (parachuteLimit - parachutesUsedThisMonth).coerceAtLeast(0)
}

/**
 * Lock screen state (Phase 6). Loads the live session, tower count and
 * parachute quota once; finalising (complete / parachute) goes through
 * [SessionManager] so Room, the store and the foreground service stay
 * in sync.
 */
class LockViewModel(
    private val sessionManager: SessionManager,
    private val settingsRepository: SettingsRepository,
    private val passStore: OpenPassStore,
) : ViewModel() {

    private val _state = MutableStateFlow(LockUiState())
    val state: StateFlow<LockUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = sessionManager.getActiveSession()
            val towerFloorCount = sessionManager.getTowerFloorCount()
            val parachutesUsed = sessionManager.getParachutesUsedThisMonth()
            _state.update {
                it.copy(
                    session = session,
                    towerFloorCount = towerFloorCount,
                    parachutesUsedThisMonth = parachutesUsed,
                    sessionLoaded = true,
                )
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { settings: Settings ->
                _state.update {
                    it.copy(
                        parachuteLimit = settings.parachutesPerMonth,
                        frictionType = when (settings.frictionType) {
                            com.typolock.domain.model.FrictionType.MATH -> "math"
                            else -> "breathing"
                        },
                    )
                }
            }
        }
    }

    /** Timer reached zero: complete the session and show the reward screen. */
    fun completeSession() {
        viewModelScope.launch {
            val summary = sessionManager.finalizeSession(SessionEndReason.COMPLETED)
            if (summary != null) _state.update { it.copy(summary = summary) }
        }
    }

    /** End a timer-only session without building a floor or auto-ticking a habit. */
    suspend fun endSession() {
        withContext(Dispatchers.IO) {
            sessionManager.finalizeSession(SessionEndReason.ENDED_EARLY)
        }
    }

    /** Parachute: emergency exit — no floor, no auto-tick. */
    fun useParachute() {
        viewModelScope.launch {
            sessionManager.finalizeSession(SessionEndReason.PARACHUTE)
        }
    }

    /** Friction Pause "Open anyway": grant a 5-minute pass for this app. */
    suspend fun grantOpenPass(packageName: String) {
        withContext(Dispatchers.IO) {
            passStore.save(packageName)
        }
    }

    class Factory(
        private val sessionManager: SessionManager,
        private val settingsRepository: SettingsRepository,
        private val context: Context,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(LockViewModel::class.java))
            return LockViewModel(sessionManager, settingsRepository, OpenPassStore(context)) as T
        }
    }
}
