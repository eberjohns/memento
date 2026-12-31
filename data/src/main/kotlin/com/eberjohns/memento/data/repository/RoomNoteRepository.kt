package com.eberjohns.memento.data.repository

import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.core.repository.NoteRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.data.db.NoteDao
import com.eberjohns.memento.data.db.NoteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomNoteRepository(
    private val noteDao: NoteDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : NoteRepository {

    override fun observeActiveNotes(): Flow<List<Note>> =
        noteDao.observeActiveNotes().map { list -> list.map { it.toDomain() } }

    override fun observeRecentNotes(limit: Int): Flow<List<Note>> =
        noteDao.observeRecentNotes(limit).map { list -> list.map { it.toDomain() } }

    override fun observeTrashedNotes(): Flow<List<Note>> =
        noteDao.observeTrashedNotes().map { list -> list.map { it.toDomain() } }

    override fun observeNote(id: String): Flow<Note?> =
        noteDao.observeNote(id).map { it?.toDomain() }

    override suspend fun createNote(
        text: String,
        title: String?,
        noteType: NoteType,
        captureMethod: CaptureMethod,
    ): Note {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val note = Note(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceId,
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            title = title?.takeIf { it.isNotBlank() },
            rawText = text,
            body = text,
            noteType = noteType,
            captureMethod = captureMethod,
            occurredAt = now,
            pinned = false,
            details = NoteDetails(),
        )
        noteDao.insert(NoteEntity.fromDomain(note))
        return note
    }

    override suspend fun updateNote(id: String, title: String?, body: String) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        noteDao.updateContent(
            id = id,
            title = title?.takeIf { it.isNotBlank() },
            body = body,
            updatedAt = now,
            deviceId = deviceId,
        )
    }

    override suspend fun setPinned(id: String, pinned: Boolean) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        noteDao.setPinned(id = id, pinned = pinned, updatedAt = now, deviceId = deviceId)
    }

    override suspend fun softDelete(id: String) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        noteDao.setDeletedAt(id = id, deletedAt = now, updatedAt = now, deviceId = deviceId)
    }

    override suspend fun restore(id: String) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        noteDao.setDeletedAt(id = id, deletedAt = null, updatedAt = now, deviceId = deviceId)
    }

    override suspend fun emptyTrash() {
        noteDao.deleteAllTrashed()
    }
}
