package com.typolock.feature.notes

import com.typolock.domain.model.Note
import com.typolock.domain.model.NoteTag
import com.typolock.domain.model.Settings
import com.typolock.domain.repository.NoteRepository
import com.typolock.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Autosave debounce behaviour (PLAN S14: 2s idle → save). Fakes are
 * in-memory; virtual time drives the ViewModel's Main dispatcher.
 */
class EditorViewModelTest {

    @Test
    fun autosaveDebouncesTwoSeconds() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeNoteRepository()
            repository.seed(Note(id = 7, title = "A", body = "B", createdAt = 0, updatedAt = 0))
            val viewModel = EditorViewModel(repository, FakeSettingsRepository(), 7)
            advanceUntilIdle()
            assertEquals("B", viewModel.state.value.note?.body)

            viewModel.onEdited("A", "hello")
            advanceTimeBy(1_999)
            assertEquals(0, repository.saveCount)

            // Typing again resets the 2s timer.
            viewModel.onEdited("A", "hello world")
            advanceTimeBy(1_999)
            assertEquals(0, repository.saveCount)

            advanceTimeBy(1)
            advanceUntilIdle()
            assertEquals(1, repository.saveCount)
            assertEquals("hello world", repository.lastSaved?.body)
            assertEquals(SaveState.SAVED, viewModel.state.value.saveState)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun flushSavePersistsImmediately() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repository = FakeNoteRepository()
            repository.seed(Note(id = 7, title = "A", body = "B", createdAt = 0, updatedAt = 0))
            val viewModel = EditorViewModel(repository, FakeSettingsRepository(), 7)
            advanceUntilIdle()

            viewModel.onEdited("A", "draft")
            viewModel.flushSave()
            advanceUntilIdle()

            assertEquals(1, repository.saveCount)
            assertEquals("draft", repository.lastSaved?.body)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun toggleSoundFlipsSetting() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val settings = FakeSettingsRepository()
            val repository = FakeNoteRepository()
            repository.seed(Note(id = 7, title = "", body = "", createdAt = 0, updatedAt = 0))
            val viewModel = EditorViewModel(repository, settings, 7)
            advanceUntilIdle()

            viewModel.toggleSound()
            advanceUntilIdle()

            assertEquals(true, settings.current.soundEnabled)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class FakeNoteRepository : NoteRepository {
        private val store = mutableMapOf<Long, Note>()

        var saveCount: Int = 0
        var lastSaved: Note? = null

        fun seed(note: Note) {
            store[note.id] = note
        }

        override fun observeNotes(): Flow<List<Note>> = flowOf(store.values.toList())

        override fun observeNotesByTag(tagId: String?): Flow<List<Note>> =
            flowOf(store.values.toList())

        override fun observeTags(): Flow<List<NoteTag>> = flowOf(emptyList())

        override suspend fun searchIds(query: String): Set<Long> = emptySet()

        override suspend fun getNote(id: Long): Note? = store[id]

        override suspend fun createNote(): Long = 1L

        override suspend fun saveNote(note: Note): Note {
            saveCount++
            lastSaved = note
            store[note.id] = note
            return note
        }

        override suspend fun setPinned(id: Long, pinned: Boolean) = Unit

        override suspend fun deleteNote(id: Long) {
            store.remove(id)
        }

        override suspend fun restoreNote(note: Note) {
            store[note.id] = note
        }
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val backing = MutableStateFlow(Settings())

        val current: Settings get() = backing.value

        override val settings: Flow<Settings> = backing

        override suspend fun update(transform: (Settings) -> Settings) {
            backing.value = transform(backing.value)
        }

        override suspend fun resetAll() = Unit
    }
}
