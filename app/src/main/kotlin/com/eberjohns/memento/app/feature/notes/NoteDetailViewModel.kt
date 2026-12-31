package com.eberjohns.memento.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteDetailUiState(
    val note: Note? = null,
    val title: String = "",
    val body: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedMessage: String? = null,
    val errorMessage: String? = null,
)

class NoteDetailViewModel(
    private val noteId: String,
    private val noteRepository: NoteRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    private var initializedFields = false

    init {
        viewModelScope.launch {
            noteRepository.observeNote(noteId).collect { note ->
                _uiState.update { current ->
                    if (note == null) {
                        current.copy(note = null, isLoading = false)
                    } else if (!initializedFields) {
                        initializedFields = true
                        current.copy(
                            note = note,
                            title = note.title ?: "",
                            body = note.body,
                            isLoading = false,
                        )
                    } else {
                        current.copy(note = note, isLoading = false)
                    }
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, savedMessage = null) }
    }

    fun onBodyChange(body: String) {
        _uiState.update { it.copy(body = body, savedMessage = null) }
    }

    fun onSave(onSuccess: () -> Unit = {}) {
        val current = _uiState.value
        if (current.body.isBlank() || current.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                noteRepository.updateNote(
                    id = noteId,
                    title = current.title.trim().ifBlank { null },
                    body = current.body,
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, savedMessage = "Saved") }
                onSuccess()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = err.message ?: "Could not save changes.",
                    )
                }
            }
        }
    }

    fun onTogglePin() {
        val currentNote = _uiState.value.note ?: return
        viewModelScope.launch {
            noteRepository.setPinned(currentNote.id, !currentNote.pinned)
        }
    }

    fun onDelete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            noteRepository.softDelete(noteId)
            onDeleted()
        }
    }

    fun onUndoDelete() {
        viewModelScope.launch {
            noteRepository.restore(noteId)
        }
    }
}
