package com.eberjohns.memento.data

import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.data.db.NoteDao
import com.eberjohns.memento.data.db.NoteEntity
import com.eberjohns.memento.data.repository.RoomNoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeNoteDao : NoteDao {
    private val notes = MutableStateFlow<Map<String, NoteEntity>>(emptyMap())

    override fun observeActiveNotes(): Flow<List<NoteEntity>> = notes.map { map ->
        map.values.filter { it.deletedAt == null }
            .sortedWith(compareByDescending<NoteEntity> { it.pinned }.thenByDescending { it.occurredAt })
    }

    override fun observeRecentNotes(limit: Int): Flow<List<NoteEntity>> =
        observeActiveNotes().map { it.take(limit) }

    override fun observeTrashedNotes(): Flow<List<NoteEntity>> = notes.map { map ->
        map.values.filter { it.deletedAt != null }.sortedByDescending { it.deletedAt }
    }

    override fun observeNote(id: String): Flow<NoteEntity?> = notes.map { it[id] }

    override suspend fun getById(id: String): NoteEntity? = notes.value[id]

    override suspend fun insert(note: NoteEntity) {
        notes.value = notes.value + (note.id to note)
    }

    override suspend fun updateContent(
        id: String,
        title: String?,
        body: String,
        updatedAt: Long,
        deviceId: String,
    ) {
        val current = notes.value[id] ?: return
        notes.value = notes.value + (
            id to current.copy(
                title = title,
                body = body,
                updatedAt = updatedAt,
                deviceId = deviceId,
                rev = current.rev + 1,
            )
        )
    }

    override suspend fun setPinned(id: String, pinned: Boolean, updatedAt: Long, deviceId: String) {
        val current = notes.value[id] ?: return
        notes.value = notes.value + (
            id to current.copy(
                pinned = pinned,
                updatedAt = updatedAt,
                deviceId = deviceId,
                rev = current.rev + 1,
            )
        )
    }

    override suspend fun setDeletedAt(id: String, deletedAt: Long?, updatedAt: Long, deviceId: String) {
        val current = notes.value[id] ?: return
        notes.value = notes.value + (
            id to current.copy(
                deletedAt = deletedAt,
                updatedAt = updatedAt,
                deviceId = deviceId,
                rev = current.rev + 1,
            )
        )
    }

    override suspend fun deleteAllTrashed() {
        notes.value = notes.value.filterValues { it.deletedAt == null }
    }
}

private class TestClock(var now: Long = 1_000L) : Clock {
    override fun nowEpochMs(): Long = now
}

private class TestIdGen : IdGenerator {
    private var seq = 0
    override fun newId(): String = "id-${++seq}"
}

private class TestDeviceIdProvider(private val id: String = "dev-1") : DeviceIdProvider {
    override suspend fun getOrCreateDeviceId(): String = id
}

class RoomNoteRepositoryTest {

    @Test
    fun rawTextRemainsImmutableAcrossManyEditsAndRevBumps() = runTest {
        val dao = FakeNoteDao()
        val clock = TestClock(1_000L)
        val repo = RoomNoteRepository(dao, clock, TestIdGen(), TestDeviceIdProvider("dev-poco"))

        val created = repo.createNote(text = "Original raw thought", title = null)
        assertEquals("Original raw thought", created.rawText)
        assertEquals("Original raw thought", created.body)
        assertEquals(1L, created.rev)
        assertEquals("dev-poco", created.deviceId)

        clock.now = 2_000L
        repo.updateNote(created.id, title = "Edited title", body = "First edit")
        clock.now = 3_000L
        repo.updateNote(created.id, title = "Second title", body = "Second edit")
        clock.now = 4_000L
        repo.setPinned(created.id, true)

        val loaded = repo.observeNote(created.id).first()!!
        assertEquals("Original raw thought", loaded.rawText)
        assertEquals("Second title", loaded.title)
        assertEquals("Second edit", loaded.body)
        assertTrue(loaded.pinned)
        assertEquals(4L, loaded.rev)
        assertEquals(4_000L, loaded.updatedAt)
        assertEquals("dev-poco", loaded.deviceId)
    }

    @Test
    fun softDeleteRestoreAndEmptyTrashUpdateStateAndRev() = runTest {
        val dao = FakeNoteDao()
        val clock = TestClock(1_000L)
        val repo = RoomNoteRepository(dao, clock, TestIdGen(), TestDeviceIdProvider())

        val note = repo.createNote("Keep me")
        clock.now = 2_000L
        repo.softDelete(note.id)

        assertTrue(repo.observeActiveNotes().first().isEmpty())
        val trashed = repo.observeTrashedNotes().first()
        assertEquals(1, trashed.size)
        assertEquals(2L, trashed.first().rev)
        assertEquals(2_000L, trashed.first().deletedAt)

        clock.now = 3_000L
        repo.restore(note.id)
        val restored = repo.observeNote(note.id).first()!!
        assertNull(restored.deletedAt)
        assertEquals(3L, restored.rev)

        clock.now = 4_000L
        repo.softDelete(note.id)
        repo.emptyTrash()
        assertNull(repo.observeNote(note.id).first())
        assertNotNull(note.id)
    }
}
