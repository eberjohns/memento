package com.eberjohns.memento.app.feature.notes

import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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

private class FakeNotesRepo : NoteRepository {
    val items = MutableStateFlow(
        listOf(
            Note(
                id = "n1",
                createdAt = 1000L,
                updatedAt = 1000L,
                deletedAt = null,
                deviceId = "dev",
                rev = 1L,
                syncedRev = null,
                serverSeq = null,
                title = "Initial",
                rawText = "Raw text",
                body = "Raw text",
                noteType = NoteType.GENERIC,
                captureMethod = CaptureMethod.TYPED,
                occurredAt = 1000L,
                pinned = false,
                details = NoteDetails(),
            )
        )
    )

    override fun observeActiveNotes(): Flow<List<Note>> = items
    override fun observeRecentNotes(limit: Int): Flow<List<Note>> = items.map { it.take(limit) }
    override fun observeTrashedNotes(): Flow<List<Note>> = MutableStateFlow(emptyList())
    override fun observeNote(id: String): Flow<Note?> = items.map { list -> list.find { it.id == id } }
    override suspend fun createNote(text: String, title: String?, noteType: NoteType, captureMethod: CaptureMethod): Note =
        items.value.first()

    override suspend fun updateNote(id: String, title: String?, body: String) {
        items.value = items.value.map {
            if (it.id == id) it.copy(title = title, body = body, rev = it.rev + 1) else it
        }
    }

    override suspend fun setPinned(id: String, pinned: Boolean) {
        items.value = items.value.map {
            if (it.id == id) it.copy(pinned = pinned, rev = it.rev + 1) else it
        }
    }

    override suspend fun softDelete(id: String) {}
    override suspend fun restore(id: String) {}
    override suspend fun emptyTrash() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelsTest {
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
    fun notesListTogglesPin() = runTest {
        val repo = FakeNotesRepo()
        val vm = NotesListViewModel(repo)
        val job = backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.onTogglePin(vm.uiState.value.notes.first())
        advanceUntilIdle()

        assertTrue(repo.items.value.first().pinned)
        job.cancel()
    }

    @Test
    fun noteDetailEditsBodyWithoutChangingRawText() = runTest {
        val repo = FakeNotesRepo()
        val vm = NoteDetailViewModel("n1", repo)
        advanceUntilIdle()

        vm.onTitleChange("Updated Title")
        vm.onBodyChange("Updated Body")
        var saved = false
        vm.onSave { saved = true }
        advanceUntilIdle()

        assertTrue(saved)
        val updated = repo.items.value.first()
        assertEquals("Raw text", updated.rawText)
        assertEquals("Updated Title", updated.title)
        assertEquals("Updated Body", updated.body)
        assertEquals(2L, updated.rev)
    }
}
