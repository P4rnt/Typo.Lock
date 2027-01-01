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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FocusUiState(
    val modes: List<FocusMode> = emptyList(),
    val selectedModeId: String? = null,
    val durationMinutes: Int = 45,
    val allowlist: List<AppEntry> = emptyList(),
    val blocklist: List<AppEntry> = emptyList(),
    val installedApps: List<AppEntry> = emptyList(),
    val activeSession: ActiveSession? = null,
    val isLoading: Boolean = true,
    /** Best current habit streak (real value for the top-bar pill). */
    val bestStreakDays: Int = 0,
) {
    val selectedMode: FocusMode? get() = modes.firstOrNull { it.id == selectedModeId }
}

internal data class ModeAppContents(
    val allowlist: List<AppEntry>,
    val blocklist: List<AppEntry>,
)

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
    private val profileRepository: com.typolock.domain.repository.ProfileRepository? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    init {
        refreshActiveSession()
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
            observeModeApps(
                selectedModeId = _state.map { it.selectedModeId },
                allowlistFor = focusRepository::observeAllowlist,
                blocklistFor = focusRepository::observeBlocklist,
            ).collect { contents ->
                _state.update { current ->
                    if (current.allowlist == contents.allowlist &&
                        current.blocklist == contents.blocklist
                    ) {
                        current
                    } else {
                        current.copy(
                            allowlist = contents.allowlist,
                            blocklist = contents.blocklist,
                        )
                    }
                }
            }
        }
        viewModelScope.launch {
            _state.update { it.copy(installedApps = focusRepository.getInstalledApps()) }
        }
        // Real streak for the top-bar pill (was hardcoded to 14).
        profileRepository?.let { repo ->
            viewModelScope.launch {
                repo.observeStats().collectLatest { stats ->
                    _state.update { it.copy(bestStreakDays = stats.bestStreakDays) }
                }
            }
        }
    }

    /** Refresh the live session after returning from a timer or lock screen. */
    fun refreshActiveSession() {
        val session = sessionManager.getActiveSession()
            ?.takeIf { it.endsAt > System.currentTimeMillis() }
        _state.update { it.copy(activeSession = session) }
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
    fun startLockSession(
        blockingEnabled: Boolean = true,
        onStarted: (ActiveSession) -> Unit,
    ) {
        val state = _state.value
        val mode = state.selectedMode ?: return
        viewModelScope.launch {
            val existing = sessionManager.getActiveSession()
                ?.takeIf { it.endsAt > System.currentTimeMillis() }
            if (existing != null) {
                _state.update { it.copy(activeSession = existing) }
                onStarted(existing)
                return@launch
            }
            val session = sessionManager.startSession(
                modeId = mode.id,
                modeName = mode.name,
                durationMin = state.durationMinutes,
                strict = mode.strictDefault,
                allowlist = state.allowlist,
                blocklist = state.blocklist,
                blockingEnabled = blockingEnabled,
            )
            _state.update { it.copy(activeSession = session) }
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
        private val profileRepository: com.typolock.domain.repository.ProfileRepository? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(FocusViewModel::class.java))
            return FocusViewModel(focusRepository, settingsRepository, sessionManager, profileRepository) as T
        }
    }
}

/**
 * Watches only the selected mode, not the whole UI state. Room emits a new
 * list whenever allowlist/blocklist changes; feeding that list back into
 * the same state must not subscribe to the repository again and again.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun observeModeApps(
    selectedModeId: Flow<String?>,
    allowlistFor: (String) -> Flow<List<AppEntry>>,
    blocklistFor: (String) -> Flow<List<AppEntry>>,
): Flow<ModeAppContents> = selectedModeId
    .distinctUntilChanged()
    .flatMapLatest { modeId ->
        if (modeId == null) {
            flowOf(ModeAppContents(emptyList(), emptyList()))
        } else {
            combine(
                allowlistFor(modeId),
                blocklistFor(modeId),
            ) { allowlist, blocklist ->
                ModeAppContents(allowlist, blocklist)
            }
        }
    }
