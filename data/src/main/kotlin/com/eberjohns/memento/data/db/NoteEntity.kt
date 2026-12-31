package com.eberjohns.memento.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["deleted_at", "pinned", "occurred_at"]),
        Index(value = ["updated_at"]),
    ],
)
data class NoteEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long?,
    @ColumnInfo(name = "device_id")
    val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev")
    val syncedRev: Long?,
    @ColumnInfo(name = "server_seq")
    val serverSeq: Long?,
    val title: String?,
    @ColumnInfo(name = "raw_text")
    val rawText: String,
    val body: String,
    @ColumnInfo(name = "note_type")
    val noteType: String,
    @ColumnInfo(name = "capture_method")
    val captureMethod: String,
    @ColumnInfo(name = "occurred_at")
    val occurredAt: Long,
    val pinned: Boolean,
    val details: String,
) {
    fun toDomain(json: Json = DEFAULT_JSON): Note = Note(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        title = title,
        rawText = rawText,
        body = body,
        noteType = NoteType.entries.firstOrNull { it.name.equals(noteType, ignoreCase = true) }
            ?: NoteType.GENERIC,
        captureMethod = CaptureMethod.entries.firstOrNull { it.name.equals(captureMethod, ignoreCase = true) }
            ?: CaptureMethod.TYPED,
        occurredAt = occurredAt,
        pinned = pinned,
        details = runCatching { json.decodeFromString<NoteDetails>(details) }.getOrDefault(NoteDetails()),
    )

    companion object {
        private val DEFAULT_JSON = Json { ignoreUnknownKeys = true }

        fun fromDomain(note: Note, json: Json = DEFAULT_JSON): NoteEntity = NoteEntity(
            id = note.id,
            createdAt = note.createdAt,
            updatedAt = note.updatedAt,
            deletedAt = note.deletedAt,
            deviceId = note.deviceId,
            rev = note.rev,
            syncedRev = note.syncedRev,
            serverSeq = note.serverSeq,
            title = note.title,
            rawText = note.rawText,
            body = note.body,
            noteType = note.noteType.name.lowercase(),
            captureMethod = note.captureMethod.name.lowercase(),
            occurredAt = note.occurredAt,
            pinned = note.pinned,
            details = json.encodeToString(note.details),
        )
    }
}
