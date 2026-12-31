package com.eberjohns.memento.app.feature.search

import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteSearchResult
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.core.model.Tag
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FakeSearchAndTagRepo : SearchAndTagRepository {
    private val sampleNote = Note(
        id = "n1",
        createdAt = 1000L,
        updatedAt = 1000L,
        deletedAt = null,
        deviceId = "dev",
        rev = 1L,
        syncedRev = null,
        serverSeq = null,
        title = "Fts Note",
        rawText = "Kotlin FTS5",
        body = "Kotlin FTS5",
        noteType = NoteType.GENERIC,
        captureMethod = CaptureMethod.TYPED,
        occurredAt = 1000L,
        pinned = false,
        details = NoteDetails(),
    )

    override suspend fun searchNotes(query: String, tagIdFilter: String?, limit: Int): List<NoteSearchResult> {
        return if (query.contains("Kotlin", ignoreCase = true)) {
            listOf(NoteSearchResult(sampleNote, "[Kotlin] FTS5"))
        } else {
            emptyList()
        }
    }

    override suspend fun explainSearchPlan(query: String): List<String> = listOf("SCAN notes_fts VIRTUAL TABLE")
    override suspend fun rebuildSearchIndex() {}
    override fun observeAllTags(): Flow<List<Tag>> = MutableStateFlow(emptyList())
    override fun observeTagsForRecord(recordType: String, recordId: String): Flow<List<Tag>> = MutableStateFlow(emptyList())
    override fun observeNotesByTag(tagId: String): Flow<List<Note>> = MutableStateFlow(emptyList())
    override suspend fun createOrGetTag(name: String): Tag = error("unused")
    override suspend fun renameTag(tagId: String, newName: String) {}
    override suspend fun deleteTag(tagId: String) {}
    override suspend fun addTagToRecord(recordType: String, recordId: String, tagId: String) {}
    override suspend fun removeTagFromRecord(recordType: String, recordId: String, tagId: String) {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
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
    fun queryReturnsRankedResultsAndRecordsRecentSearch() = runTest(dispatcher) {
        val vm = SearchViewModel(FakeSearchAndTagRepo())
        val job = backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()

        vm.onQueryChange("Kotlin")
        advanceTimeBy(200L)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.results.size)
        vm.onResultOpened("Kotlin")
        advanceUntilIdle()
        assertEquals(listOf("Kotlin"), vm.uiState.value.recentSearches)
        job.cancel()
    }
}
