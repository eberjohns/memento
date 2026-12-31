package com.eberjohns.memento.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.repository.DraftStore
import com.eberjohns.memento.core.repository.NoteDraft
import com.eberjohns.memento.core.repository.NoteRepository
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
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

class HomeViewModel(
    private val noteRepository: NoteRepository,
    private val draftStore: DraftStore,
) : ViewModel() {

    private val initialDraft = draftStore.loadDraft()
    private val draftState = MutableStateFlow(initialDraft)
    private val savingState = MutableStateFlow(false)
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        draftState,
        noteRepository.observeRecentNotes(limit = 10),
        savingState,
        errorState,
    ) { draft, notes, isSaving, error ->
        HomeUiState(
            draftTitle = draft.title,
            draftBody = draft.body,
            recentNotes = notes,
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

    fun onSaveNote() {
        val draft = draftState.value
        if (draft.body.isBlank() || savingState.value) return

        viewModelScope.launch {
            savingState.value = true
            errorState.value = null
            runCatching {
                noteRepository.createNote(
                    text = draft.body.trim(),
                    title = draft.title.trim().ifBlank { null },
                )
            }.onSuccess {
                draftStore.clearDraft()
                draftState.value = NoteDraft()
            }.onFailure { err ->
                errorState.value = err.message ?: "Could not save note. Your draft is still safe."
            }
            savingState.value = false
        }
    }

    fun onDismissError() {
        errorState.value = null
    }
}
