package com.eberjohns.memento.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteSearchResult
import com.eberjohns.memento.core.model.Tag
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val allTags: List<Tag> = emptyList(),
    val selectedTagId: String? = null,
    val results: List<NoteSearchResult> = emptyList(),
    val tagFilteredNotes: List<Note> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val isSearching: Boolean = false,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val searchAndTagRepository: SearchAndTagRepository,
) : ViewModel() {

    private val queryState = MutableStateFlow("")
    private val selectedTagIdState = MutableStateFlow<String?>(null)
    private val resultsState = MutableStateFlow<List<NoteSearchResult>>(emptyList())
    private val recentSearchesState = MutableStateFlow<List<String>>(emptyList())
    private val searchingState = MutableStateFlow(false)

    private var searchJob: Job? = null

    private val tagNotesFlow = selectedTagIdState.flatMapLatest { tagId ->
        if (tagId == null) flowOf(emptyList()) else searchAndTagRepository.observeNotesByTag(tagId)
    }

    val uiState: StateFlow<SearchUiState> = combine(
        queryState,
        searchAndTagRepository.observeAllTags(),
        selectedTagIdState,
        resultsState,
        tagNotesFlow,
        recentSearchesState,
        searchingState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        SearchUiState(
            query = values[0] as String,
            allTags = values[1] as List<Tag>,
            selectedTagId = values[2] as String?,
            results = values[3] as List<NoteSearchResult>,
            tagFilteredNotes = values[4] as List<Note>,
            recentSearches = values[5] as List<String>,
            isSearching = values[6] as Boolean,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(newQuery: String) {
        queryState.value = newQuery
        runSearch(newQuery, selectedTagIdState.value)
    }

    fun onSelectTag(tagId: String?) {
        val next = if (selectedTagIdState.value == tagId) null else tagId
        selectedTagIdState.value = next
        runSearch(queryState.value, next)
    }

    fun onResultOpened(queryUsed: String) {
        val clean = queryUsed.trim()
        if (clean.isNotBlank()) {
            recentSearchesState.value = (listOf(clean) + recentSearchesState.value.filterNot { it == clean }).take(5)
        }
    }

    private fun runSearch(query: String, tagId: String?) {
        searchJob?.cancel()
        if (query.isBlank()) {
            resultsState.value = emptyList()
            searchingState.value = false
            return
        }
        searchJob = viewModelScope.launch {
            searchingState.value = true
            delay(80L)
            resultsState.value = searchAndTagRepository.searchNotes(query = query, tagIdFilter = tagId)
            searchingState.value = false
        }
    }
}
