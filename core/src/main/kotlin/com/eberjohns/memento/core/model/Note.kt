package com.eberjohns.memento.core.model

import kotlinx.serialization.Serializable

enum class NoteType {
    GENERIC,
    MOMENT,
    SONG,
    MEDIA,
    RESEARCH,
    REFERENCE,
    DIARY_EXTRA,
}

enum class CaptureMethod {
    TYPED,
    VOICE,
    SHARED,
    IMPORT,
}

@Serializable
data class NoteDetails(
    val v: Int = 1,
)

/**
 * Domain model for a captured note.
 * [rawText] is written once at creation and never modified by edits.
 */
data class Note(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val title: String?,
    val rawText: String,
    val body: String,
    val noteType: NoteType,
    val captureMethod: CaptureMethod,
    val occurredAt: Long,
    val pinned: Boolean,
    val details: NoteDetails,
)
