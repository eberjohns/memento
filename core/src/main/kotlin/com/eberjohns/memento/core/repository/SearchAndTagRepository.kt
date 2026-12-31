package com.eberjohns.memento.core.repository

import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteSearchResult
import com.eberjohns.memento.core.model.Tag
import kotlinx.coroutines.flow.Flow

interface SearchAndTagRepository {
    suspend fun searchNotes(query: String, tagIdFilter: String? = null, limit: Int = 50): List<NoteSearchResult>
    suspend fun explainSearchPlan(query: String): List<String>
    suspend fun rebuildSearchIndex()

    fun observeAllTags(): Flow<List<Tag>>
    fun observeTagsForRecord(recordType: String, recordId: String): Flow<List<Tag>>
    fun observeNotesByTag(tagId: String): Flow<List<Note>>

    suspend fun createOrGetTag(name: String): Tag
    suspend fun renameTag(tagId: String, newName: String)
    suspend fun deleteTag(tagId: String)
    suspend fun addTagToRecord(recordType: String, recordId: String, tagId: String)
    suspend fun removeTagFromRecord(recordType: String, recordId: String, tagId: String)
}
