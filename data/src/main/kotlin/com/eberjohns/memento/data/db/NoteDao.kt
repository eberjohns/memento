package com.eberjohns.memento.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query(
        """
        SELECT * FROM notes
        WHERE deleted_at IS NULL
        ORDER BY pinned DESC, occurred_at DESC, created_at DESC
        """
    )
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM notes
        WHERE deleted_at IS NULL
        ORDER BY pinned DESC, occurred_at DESC, created_at DESC
        LIMIT :limit
        """
    )
    fun observeRecentNotes(limit: Int): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM notes
        WHERE deleted_at IS NOT NULL
        ORDER BY deleted_at DESC
        """
    )
    fun observeTrashedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    fun observeNote(id: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(note: NoteEntity)

    // Intentionally never updates raw_text.
    @Query(
        """
        UPDATE notes
        SET title = :title, body = :body, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateContent(id: String, title: String?, body: String, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE notes
        SET pinned = :pinned, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun setPinned(id: String, pinned: Boolean, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE notes
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun setDeletedAt(id: String, deletedAt: Long?, updatedAt: Long, deviceId: String)

    @Query("DELETE FROM notes WHERE deleted_at IS NOT NULL")
    suspend fun deleteAllTrashed()
}
