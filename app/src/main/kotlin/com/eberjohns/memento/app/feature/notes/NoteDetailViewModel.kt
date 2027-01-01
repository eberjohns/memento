package com.eberjohns.memento.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.Event
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.Relation
import com.eberjohns.memento.core.model.Tag
import com.eberjohns.memento.core.repository.EventRepository
import com.eberjohns.memento.core.repository.NoteRepository
import com.eberjohns.memento.core.repository.RelationRepository
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteDetailUiState(
    val note: Note? = null,
    val title: String = "",
    val body: String = "",
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val tags: List<Tag> = emptyList(),
    val relations: List<Relation> = emptyList(),
    val availableEvents: List<Event> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedMessage: String? = null,
    val errorMessage: String? = null,
)

class NoteDetailViewModel(
    private val noteId: String,
    private val noteRepository: NoteRepository,
    private val searchAndTagRepository: SearchAndTagRepository? = null,
    private val relationRepository: RelationRepository? = null,
    private val eventRepository: EventRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    private var initializedFields = false
    private var autoSaveJob: Job? = null
    private val undoStack = ArrayDeque<Pair<String, String>>()
    private val redoStack = ArrayDeque<Pair<String, String>>()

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
        if (searchAndTagRepository != null) {
            viewModelScope.launch {
                searchAndTagRepository.observeTagsForRecord("note", noteId).collect { noteTags ->
                    _uiState.update { it.copy(tags = noteTags) }
                }
            }
        }
        if (relationRepository != null) {
            viewModelScope.launch {
                relationRepository.observeRelationsFor("note", noteId).collect { rels ->
                    _uiState.update { it.copy(relations = rels) }
                }
            }
        }
        if (eventRepository != null) {
            viewModelScope.launch {
                eventRepository.observeAllEvents().collect { evs ->
                    _uiState.update { it.copy(availableEvents = evs) }
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        val cur = _uiState.value
        if (cur.title == title) return
        pushUndo(cur.title, cur.body)
        _uiState.update {
            it.copy(
                title = title,
                canUndo = undoStack.isNotEmpty(),
                canRedo = false,
                savedMessage = "Saving...",
            )
        }
        scheduleAutoSave()
    }

    fun onBodyChange(body: String) {
        val cur = _uiState.value
        if (cur.body == body) return
        pushUndo(cur.title, cur.body)
        _uiState.update {
            it.copy(
                body = body,
                canUndo = undoStack.isNotEmpty(),
                canRedo = false,
                savedMessage = "Saving...",
            )
        }
        scheduleAutoSave()
    }

    fun onUndo() {
        val prev = undoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        redoStack.addLast(cur.title to cur.body)
        _uiState.update {
            it.copy(
                title = prev.first,
                body = prev.second,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                savedMessage = "Saving...",
            )
        }
        scheduleAutoSave()
    }

    fun onRedo() {
        val next = redoStack.removeLastOrNull() ?: return
        val cur = _uiState.value
        undoStack.addLast(cur.title to cur.body)
        _uiState.update {
            it.copy(
                title = next.first,
                body = next.second,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                savedMessage = "Saving...",
            )
        }
        scheduleAutoSave()
    }

    private fun pushUndo(title: String, body: String) {
        undoStack.addLast(title to body)
        if (undoStack.size > 50) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(450L)
            onSave()
        }
    }

    fun onSave(onSuccess: () -> Unit = {}) {
        autoSaveJob?.cancel()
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

    fun onAddTag(name: String) {
        val repo = searchAndTagRepository ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            val tag = repo.createOrGetTag(name)
            repo.addTagToRecord("note", noteId, tag.id)
        }
    }

    fun onRemoveTag(tagId: String) {
        val repo = searchAndTagRepository ?: return
        viewModelScope.launch {
            repo.removeTagFromRecord("note", noteId, tagId)
        }
    }

    fun onLinkToEvent(eventId: String) {
        val repo = relationRepository ?: return
        viewModelScope.launch {
            repo.link(
                sourceType = "note",
                sourceId = noteId,
                targetType = "event",
                targetId = eventId,
                relationType = "links_to",
            )
        }
    }

    fun onUnlink(relationId: String) {
        val repo = relationRepository ?: return
        viewModelScope.launch {
            repo.unlink(relationId)
        }
    }

    fun onUndoDelete() {
        viewModelScope.launch {
            noteRepository.restore(noteId)
        }
    }
}
