package com.eberjohns.memento.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
)

class NotesListViewModel(
    private val noteRepository: NoteRepository,
) : ViewModel() {

    val uiState: StateFlow<NotesListUiState> = noteRepository.observeActiveNotes()
        .map { NotesListUiState(notes = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = NotesListUiState(),
        )

    fun onTogglePin(note: Note) {
        viewModelScope.launch {
            noteRepository.setPinned(note.id, !note.pinned)
        }
    }

    fun onCreateBlankNote(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val note = noteRepository.createNote(text = " ")
            onCreated(note.id)
        }
    }
}
