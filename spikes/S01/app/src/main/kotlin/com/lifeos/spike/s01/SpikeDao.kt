package com.lifeos.spike.s01

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SpikeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRelations(relations: List<RelationEntity>)

    @Query("SELECT * FROM notes WHERE id = :id LIMIT 1")
    suspend fun getNote(id: String): NoteEntity?

    // Intentionally updates only body, updated_at, and rev — never raw_text.
    @Query("UPDATE notes SET body = :body, updated_at = :updatedAt, rev = rev + 1 WHERE id = :id")
    suspend fun updateBody(id: String, body: String, updatedAt: Long)

    @Query(
        """
        SELECT notes.id FROM notes
        JOIN notes_fts4 ON notes.rowid = notes_fts4.rowid
        WHERE notes_fts4 MATCH :query AND notes.deleted_at IS NULL
        LIMIT 50
        """
    )
    suspend fun searchFts4(query: String): List<String>

    @Query(
        """
        WITH RECURSIVE hops(node_id, depth) AS (
            SELECT target_id, 1 FROM relations
            WHERE source_id = :startId AND deleted_at IS NULL
            UNION
            SELECT source_id, 1 FROM relations
            WHERE target_id = :startId AND deleted_at IS NULL
            UNION
            SELECT r.target_id, h.depth + 1
            FROM relations r
            JOIN hops h ON r.source_id = h.node_id
            WHERE h.depth < 2 AND r.deleted_at IS NULL
            UNION
            SELECT r.source_id, h.depth + 1
            FROM relations r
            JOIN hops h ON r.target_id = h.node_id
            WHERE h.depth < 2 AND r.deleted_at IS NULL
        )
        SELECT DISTINCT node_id FROM hops WHERE node_id != :startId
        """
    )
    suspend fun neighbors2Hop(startId: String): List<String>
}
