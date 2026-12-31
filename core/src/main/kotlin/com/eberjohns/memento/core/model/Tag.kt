package com.eberjohns.memento.core.model

data class Tag(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val name: String,
)

data class RecordTag(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val recordType: String,
    val recordId: String,
    val tagId: String,
)

data class NoteSearchResult(
    val note: Note,
    val snippet: String,
    val tags: List<Tag> = emptyList(),
)
