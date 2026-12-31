package com.eberjohns.memento.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.Tag
import com.eberjohns.memento.core.repository.DraftStore
import com.eberjohns.memento.core.repository.NoteDraft
import com.eberjohns.memento.core.repository.NoteRepository
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val draftTitle: String = "",
    val draftBody: String = "",
    val recentNotes: List<Note> = emptyList(),
    val allTags: List<Tag> = emptyList(),
    val confirmedTagIds: Set<String> = emptySet(),
    val hashQuery: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

class HomeViewModel(
    private val noteRepository: NoteRepository,
    private val draftStore: DraftStore,
    private val searchAndTagRepository: SearchAndTagRepository? = null,
) : ViewModel() {

    private val initialDraft = draftStore.loadDraft()
    private val draftState = MutableStateFlow(initialDraft)
    private val confirmedTagsState = MutableStateFlow<Set<String>>(emptySet())
    private val savingState = MutableStateFlow(false)
    private val errorState = MutableStateFlow<String?>(null)

    private val allTagsFlow = searchAndTagRepository?.observeAllTags()
        ?: MutableStateFlow(emptyList())

    val uiState: StateFlow<HomeUiState> = combine(
        draftState,
        noteRepository.observeRecentNotes(limit = 10),
        allTagsFlow,
        confirmedTagsState,
        savingState,
        errorState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val draft = values[0] as NoteDraft
        @Suppress("UNCHECKED_CAST")
        val notes = values[1] as List<Note>
        @Suppress("UNCHECKED_CAST")
        val tags = values[2] as List<Tag>
        @Suppress("UNCHECKED_CAST")
        val confirmedIds = values[3] as Set<String>
        val isSaving = values[4] as Boolean
        val error = values[5] as String?

        HomeUiState(
            draftTitle = draft.title,
            draftBody = draft.body,
            recentNotes = notes,
            allTags = tags,
            confirmedTagIds = confirmedIds,
            hashQuery = extractTrailingHashTag(draft.body),
            isSaving = isSaving,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HomeUiState(
            draftTitle = initialDraft.title,
            draftBody = initialDraft.body,
        ),
    )

    fun onDraftTitleChange(title: String) {
        draftState.update { current ->
            val next = current.copy(title = title)
            draftStore.saveDraft(next)
            next
        }
    }

    fun onDraftBodyChange(body: String) {
        draftState.update { current ->
            val next = current.copy(body = body)
            draftStore.saveDraft(next)
            next
        }
    }

    fun onConfirmExistingTag(tagId: String) {
        confirmedTagsState.update { current ->
            if (tagId in current) current - tagId else current + tagId
        }
    }

    fun onCreateAndConfirmTag(name: String) {
        val repo = searchAndTagRepository ?: return
        viewModelScope.launch {
            val tag = repo.createOrGetTag(name)
            confirmedTagsState.update { it + tag.id }
        }
    }

    fun onSaveNote() {
        val draft = draftState.value
        if (draft.body.isBlank() || savingState.value) return

        viewModelScope.launch {
            savingState.value = true
            errorState.value = null
            runCatching {
                val created = noteRepository.createNote(
                    text = draft.body.trim(),
                    title = draft.title.trim().ifBlank { null },
                )
                val tagIds = confirmedTagsState.value
                if (tagIds.isNotEmpty() && searchAndTagRepository != null) {
                    tagIds.forEach { tagId ->
                        searchAndTagRepository.addTagToRecord("note", created.id, tagId)
                    }
                }
            }.onSuccess {
                draftStore.clearDraft()
                draftState.value = NoteDraft()
                confirmedTagsState.value = emptySet()
            }.onFailure { err ->
                errorState.value = err.message ?: "Could not save note. Your draft is still safe."
            }
            savingState.value = false
        }
    }

    fun onDismissError() {
        errorState.value = null
    }

    private fun extractTrailingHashTag(body: String): String? {
        val match = Regex("(?:^|\\s)#([A-Za-z0-9_-]*)$").find(body) ?: return null
        return match.groupValues[1]
    }
}
