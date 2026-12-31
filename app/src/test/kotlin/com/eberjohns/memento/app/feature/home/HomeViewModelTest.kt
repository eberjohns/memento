package com.eberjohns.memento.app.feature.home

import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.core.repository.DraftStore
import com.eberjohns.memento.core.repository.NoteDraft
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeDraftStore(initial: NoteDraft = NoteDraft()) : DraftStore {
    var current: NoteDraft = initial
    override fun loadDraft(): NoteDraft = current
    override fun saveDraft(draft: NoteDraft) {
        current = draft
    }
    override fun clearDraft() {
        current = NoteDraft()
    }
}

private class FakeNoteRepository : NoteRepository {
    private val notes = MutableStateFlow<List<Note>>(emptyList())
    private var seq = 0

    override fun observeActiveNotes(): Flow<List<Note>> = notes.map { list -> list.filter { it.deletedAt == null } }
    override fun observeRecentNotes(limit: Int): Flow<List<Note>> = observeActiveNotes().map { it.take(limit) }
    override fun observeTrashedNotes(): Flow<List<Note>> = notes.map { list -> list.filter { it.deletedAt != null } }
    override fun observeNote(id: String): Flow<Note?> = notes.map { list -> list.find { it.id == id } }

    override suspend fun createNote(
        text: String,
        title: String?,
        noteType: NoteType,
        captureMethod: CaptureMethod,
    ): Note {
        val created = Note(
            id = "note-${++seq}",
            createdAt = 1000L,
            updatedAt = 1000L,
            deletedAt = null,
            deviceId = "test-dev",
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            title = title,
            rawText = text,
            body = text,
            noteType = noteType,
            captureMethod = captureMethod,
            occurredAt = 1000L,
            pinned = false,
            details = NoteDetails(),
        )
        notes.value = listOf(created) + notes.value
        return created
    }

    override suspend fun updateNote(id: String, title: String?, body: String) {}
    override suspend fun setPinned(id: String, pinned: Boolean) {}
    override suspend fun softDelete(id: String) {}
    override suspend fun restore(id: String) {}
    override suspend fun emptyTrash() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun restoresDraftAndSavesNoteClearingDraft() = runTest {
        val draftStore = FakeDraftStore(NoteDraft(title = "Saved draft", body = "Recovered text"))
        val repo = FakeNoteRepository()
        val vm = HomeViewModel(repo, draftStore)

        val collectJob = backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()

        assertEquals("Saved draft", vm.uiState.value.draftTitle)
        assertEquals("Recovered text", vm.uiState.value.draftBody)

        vm.onSaveNote()
        advanceUntilIdle()

        assertEquals("", vm.uiState.value.draftTitle)
        assertEquals("", vm.uiState.value.draftBody)
        assertEquals("", draftStore.current.body)
        assertEquals(1, repo.observeActiveNotes().first().size)
        assertTrue(vm.uiState.value.recentNotes.isNotEmpty())
        collectJob.cancel()
    }
}
