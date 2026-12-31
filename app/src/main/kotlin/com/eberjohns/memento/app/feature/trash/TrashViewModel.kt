package com.eberjohns.memento.app.feature.trash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TrashUiState(
    val trashedNotes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
)

class TrashViewModel(
    private val noteRepository: NoteRepository,
) : ViewModel() {

    val uiState: StateFlow<TrashUiState> = noteRepository.observeTrashedNotes()
        .map { TrashUiState(trashedNotes = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = TrashUiState(),
        )

    fun onRestore(noteId: String) {
        viewModelScope.launch {
            noteRepository.restore(noteId)
        }
    }

    fun onEmptyTrash() {
        viewModelScope.launch {
            noteRepository.emptyTrash()
        }
    }
}
