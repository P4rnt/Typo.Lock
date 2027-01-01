package com.typolock.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.data.session.SessionManager
import com.typolock.designsystem.component.snapDurationMinutes
import com.typolock.platform.ActiveSession
import com.typolock.domain.model.AppEntry
import com.typolock.domain.model.FocusMode
import com.typolock.domain.repository.FocusRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FocusUiState(
    val modes: List<FocusMode> = emptyList(),
    val selectedModeId: String? = null,
    val durationMinutes: Int = 45,
    val allowlist: List<AppEntry> = emptyList(),
    val blocklist: List<AppEntry> = emptyList(),
    val installedApps: List<AppEntry> = emptyList(),
    val isLoading: Boolean = true,
) {
    val selectedMode: FocusMode? get() = modes.firstOrNull { it.id == selectedModeId }
}

/**
 * Focus Home state (Phase 5, S04). Modes / allowlist / blocklist come
 * from [FocusRepository]; the default mode comes from onboarding
 * settings. The LOCK button itself starts in Phase 6 — this ViewModel
 * only owns setup state.
 */
class FocusViewModel(
    private val focusRepository: FocusRepository,
    settingsRepository: SettingsRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            var preferredModeId: String? = null
            settingsRepository.settings.collectLatest { settings ->
                preferredModeId = settings.defaultModeId
                // Re-evaluate selection once modes have loaded.
                _state.value.modes.firstOrNull { it.id == preferredModeId }
                    ?.let { selectMode(it.id, keepDuration = false) }
            }
        }
        viewModelScope.launch {
            focusRepository.observeModes().collectLatest { modes ->
                _state.update { state ->
                    state.copy(modes = modes, isLoading = false)
                }
                val current = _state.value.selectedModeId
                if (current == null || modes.none { it.id == current }) {
                    modes.firstOrNull()?.let { selectMode(it.id, keepDuration = false) }
                }
            }
        }
        viewModelScope.launch {
            _state.collectLatest { state ->
                val modeId = state.selectedModeId ?: return@collectLatest
                focusRepository.observeAllowlist(modeId).collectLatest { entries ->
                    _state.update { it.copy(allowlist = entries) }
                }
            }
        }
        viewModelScope.launch {
            _state.collectLatest { state ->
                val modeId = state.selectedModeId ?: return@collectLatest
                focusRepository.observeBlocklist(modeId).collectLatest { entries ->
                    _state.update { it.copy(blocklist = entries) }
                }
            }
        }
        viewModelScope.launch {
            // Best-effort: on some OEM builds the package query can throw;
            // the picker simply stays empty instead of crashing Focus Home.
            val apps = runCatching { focusRepository.getInstalledApps() }.getOrDefault(emptyList())
            _state.update { it.copy(installedApps = apps) }
        }
    }

    private fun selectMode(modeId: String, keepDuration: Boolean) {
        val mode = _state.value.modes.firstOrNull { it.id == modeId } ?: return
        _state.update {
            it.copy(
                selectedModeId = modeId,
                durationMinutes = if (keepDuration) it.durationMinutes else mode.defaultDurationMin,
            )
        }
    }

    fun onModeSelected(modeId: String) = selectMode(modeId, keepDuration = false)

    fun onDurationChange(minutes: Int) {
        _state.update { it.copy(durationMinutes = snapDurationMinutes(minutes)) }
    }

    fun saveAllowlist(entries: List<AppEntry>) {
        val modeId = _state.value.selectedModeId ?: return
        if (!AllowlistRules.isValid(entries.size)) return
        viewModelScope.launch {
            runCatching { focusRepository.setAllowlist(modeId, entries) }
        }
    }

    fun saveBlocklist(entries: List<AppEntry>) {
        val modeId = _state.value.selectedModeId ?: return
        viewModelScope.launch {
            runCatching { focusRepository.setBlocklist(modeId, entries) }
        }
    }

    fun createMode(
        name: String,
        iconKey: String,
        defaultDurationMin: Int,
        strictDefault: Boolean,
        frictionType: String,
    ) {
        viewModelScope.launch {
            val created = focusRepository.createMode(
                FocusMode(
                    id = "",
                    name = name.trim(),
                    iconKey = iconKey,
                    defaultDurationMin = defaultDurationMin,
                    strictDefault = strictDefault,
                    frictionType = frictionType,
                    isBuiltIn = false,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            selectMode(created.id, keepDuration = false)
        }
    }

    fun updateMode(mode: FocusMode) {
        viewModelScope.launch { focusRepository.updateMode(mode) }
    }

    /** Start a real session via [SessionManager] and hand the session to the caller (opens LockActivity). */
    fun startLockSession(onStarted: (ActiveSession) -> Unit) {
        val state = _state.value
        val mode = state.selectedMode ?: return
        viewModelScope.launch {
            val session = sessionManager.startSession(
                modeId = mode.id,
                modeName = mode.name,
                durationMin = state.durationMinutes,
                strict = mode.strictDefault,
                allowlist = state.allowlist,
                blocklist = state.blocklist,
            )
            onStarted(session)
        }
    }

    fun deleteMode(modeId: String) {
        viewModelScope.launch {
            if (focusRepository.deleteMode(modeId) && _state.value.selectedModeId == modeId) {
                _state.value.modes.firstOrNull()?.let { selectMode(it.id, keepDuration = false) }
            }
        }
    }

    class Factory(
        private val focusRepository: FocusRepository,
        private val settingsRepository: SettingsRepository,
        private val sessionManager: SessionManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FocusViewModel::class.java))
            return FocusViewModel(focusRepository, settingsRepository, sessionManager) as T
        }
    }
}
