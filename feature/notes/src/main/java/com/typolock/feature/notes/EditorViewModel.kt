package com.typolock.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.domain.model.Note
import com.typolock.domain.model.Settings
import com.typolock.domain.model.SoundPack
import com.typolock.domain.repository.NoteRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Autosave lifecycle shown in the editor top bar (PLAN S14). */
enum class SaveState { EDITING, SAVING, SAVED }

data class EditorUiState(
    val note: Note? = null,
    val saveState: SaveState = SaveState.SAVED,
)

/**
 * Typewriter editor state (Phase 9, S14). Keystrokes go through a 2s
 * debounce: EDITING while typing, SAVING during the write, SAVED after.
 * [flushSave] persists immediately when the editor closes so the last
 * words are never lost to the debounce window.
 */
class EditorViewModel(
    private val noteRepository: NoteRepository,
    private val settingsRepository: SettingsRepository,
    private val noteId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    /** Sound pack / enabled / haptics, shared with Settings. */
    val settings: StateFlow<Settings> = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Settings(),
    )

    private var saveJob: Job? = null
    private var pendingTitle: String = ""
    private var pendingBody: String = ""
    private var dirty: Boolean = false

    init {
        viewModelScope.launch {
            val note = noteRepository.getNote(noteId)
            if (note != null) {
                pendingTitle = note.title
                pendingBody = note.body
                _state.update { it.copy(note = note) }
            }
        }
    }

    /** Called on every keystroke; the actual write is debounced 2s. */
    fun onEdited(title: String, body: String) {
        pendingTitle = title
        pendingBody = body
        dirty = true
        _state.update { it.copy(saveState = SaveState.EDITING) }
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(AUTOSAVE_DEBOUNCE_MS)
            persist()
        }
    }

    /** Immediate save — the editor is closing (back navigation). */
    fun flushSave() {
        saveJob?.cancel()
        saveJob = null
        if (dirty) {
            viewModelScope.launch { persist() }
        }
    }

    private suspend fun persist() {
        val current = _state.value.note ?: return
        _state.update { it.copy(saveState = SaveState.SAVING) }
        val saved = noteRepository.saveNote(
            current.copy(title = pendingTitle, body = pendingBody),
        )
        dirty = false
        _state.update { it.copy(note = saved, saveState = SaveState.SAVED) }
    }

    fun toggleSound() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(soundEnabled = !it.soundEnabled) }
        }
    }

    /** Picking a pack also turns sound on — the user just asked to hear it. */
    fun setSoundPack(pack: SoundPack) {
        viewModelScope.launch {
            settingsRepository.update { it.copy(soundPack = pack, soundEnabled = true) }
        }
    }

    class Factory(
        private val noteRepository: NoteRepository,
        private val settingsRepository: SettingsRepository,
        private val noteId: Long,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(EditorViewModel::class.java))
            return EditorViewModel(noteRepository, settingsRepository, noteId) as T
        }
    }

    private companion object {
        const val AUTOSAVE_DEBOUNCE_MS = 2_000L
    }
}
