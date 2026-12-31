package com.eberjohns.memento.core.repository

import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteType
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeActiveNotes(): Flow<List<Note>>
    fun observeRecentNotes(limit: Int = 10): Flow<List<Note>>
    fun observeTrashedNotes(): Flow<List<Note>>
    fun observeNote(id: String): Flow<Note?>

    suspend fun createNote(
        text: String,
        title: String? = null,
        noteType: NoteType = NoteType.GENERIC,
        captureMethod: CaptureMethod = CaptureMethod.TYPED,
    ): Note

    suspend fun updateNote(id: String, title: String?, body: String)
    suspend fun setPinned(id: String, pinned: Boolean)
    suspend fun softDelete(id: String)
    suspend fun restore(id: String)
    suspend fun emptyTrash()
}
