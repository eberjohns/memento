package com.eberjohns.memento.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags WHERE deleted_at IS NULL ORDER BY name_normalized ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM tags WHERE name_normalized = :normalized AND deleted_at IS NULL LIMIT 1")
    suspend fun findActiveByNormalizedName(normalized: String): TagEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTag(tag: TagEntity)

    @Query(
        """
        UPDATE tags
        SET name = :name, name_normalized = :normalized, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :tagId
        """
    )
    suspend fun renameTag(tagId: String, name: String, normalized: String, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE tags
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :tagId
        """
    )
    suspend fun softDeleteTag(tagId: String, deletedAt: Long, updatedAt: Long, deviceId: String)

    @Query(
        """
        SELECT t.* FROM tags t
        JOIN record_tags rt ON t.id = rt.tag_id
        WHERE rt.record_type = :recordType AND rt.record_id = :recordId
          AND rt.deleted_at IS NULL AND t.deleted_at IS NULL
        ORDER BY t.name_normalized ASC
        """
    )
    fun observeTagsForRecord(recordType: String, recordId: String): Flow<List<TagEntity>>

    @Query(
        """
        SELECT t.* FROM tags t
        JOIN record_tags rt ON t.id = rt.tag_id
        WHERE rt.record_type = :recordType AND rt.record_id = :recordId
          AND rt.deleted_at IS NULL AND t.deleted_at IS NULL
        ORDER BY t.name_normalized ASC
        """
    )
    suspend fun getTagsForRecord(recordType: String, recordId: String): List<TagEntity>

    @Query(
        """
        SELECT n.* FROM notes n
        JOIN record_tags rt ON n.id = rt.record_id
        WHERE rt.record_type = 'note' AND rt.tag_id = :tagId
          AND rt.deleted_at IS NULL AND n.deleted_at IS NULL
        ORDER BY n.pinned DESC, n.occurred_at DESC, n.created_at DESC
        """
    )
    fun observeNotesByTag(tagId: String): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM record_tags
        WHERE record_type = :recordType AND record_id = :recordId AND tag_id = :tagId
        LIMIT 1
        """
    )
    suspend fun findRecordTag(recordType: String, recordId: String, tagId: String): RecordTagEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRecordTag(recordTag: RecordTagEntity)

    @Query(
        """
        UPDATE record_tags
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE record_type = :recordType AND record_id = :recordId AND tag_id = :tagId AND deleted_at IS NULL
        """
    )
    suspend fun softDeleteRecordTag(
        recordType: String,
        recordId: String,
        tagId: String,
        deletedAt: Long,
        updatedAt: Long,
        deviceId: String,
    )

    @Query(
        """
        UPDATE record_tags
        SET deleted_at = NULL, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun restoreRecordTag(id: String, updatedAt: Long, deviceId: String)
}
