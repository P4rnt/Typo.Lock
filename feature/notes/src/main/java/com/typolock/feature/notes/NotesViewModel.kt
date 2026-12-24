package com.typolock.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.typolock.domain.model.Note
import com.typolock.domain.model.NoteTag
import com.typolock.domain.repository.NoteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val tags: List<NoteTag> = emptyList(),
    val selectedTagId: String? = null,
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false,
    val isLoading: Boolean = true,
)

/**
 * Notes list state (Phase 9, S13). Search is debounced 300ms, then the
 * FTS match ids filter the (tag-filtered) notes stream — the list stays
 * reactive to pin/delete while a search is active.
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class NotesViewModel(
    private val noteRepository: NoteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NotesUiState())
    val state: StateFlow<NotesUiState> = _state.asStateFlow()

    private val selectedTag = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            noteRepository.observeTags().collect { tags ->
                _state.update { it.copy(tags = tags) }
            }
        }
        viewModelScope.launch {
            combine(selectedTag, searchQuery.debounce(300)) { tag, query -> tag to query }
                .collectLatest { (tag, query) ->
                    val base = noteRepository.observeNotesByTag(tag)
                    if (query.isBlank()) {
                        base.collect { notes ->
                            _state.update { it.copy(notes = notes, isLoading = false) }
                        }
                    } else {
                        val ids = noteRepository.searchIds(query)
                        base.collect { notes ->
                            _state.update {
                                it.copy(
                                    notes = notes.filter { note -> note.id in ids },
                                    isLoading = false,
                                )
                            }
                        }
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        _state.update { it.copy(searchQuery = query) }
    }

    fun setSearchOpen(open: Boolean) {
        if (!open) searchQuery.value = ""
        _state.update {
            it.copy(isSearchOpen = open, searchQuery = if (open) it.searchQuery else "")
        }
    }

    fun selectTag(tagId: String?) {
        selectedTag.value = tagId
        _state.update { it.copy(selectedTagId = tagId) }
    }

    fun createNote(onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = noteRepository.createNote()
            onCreated(id)
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch { noteRepository.setPinned(note.id, !note.pinned) }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { noteRepository.deleteNote(note.id) }
    }

    fun restoreNote(note: Note) {
        viewModelScope.launch { noteRepository.restoreNote(note) }
    }

    class Factory(
        private val noteRepository: NoteRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(NotesViewModel::class.java))
            return NotesViewModel(noteRepository) as T
        }
    }
}
