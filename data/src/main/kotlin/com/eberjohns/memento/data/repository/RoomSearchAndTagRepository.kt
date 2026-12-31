package com.eberjohns.memento.data.repository

import androidx.room.immediateTransaction
import androidx.room.useReaderConnection
import androidx.room.useWriterConnection
import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteSearchResult
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.core.model.Tag
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.db.NotesFtsSchema
import com.eberjohns.memento.data.db.RecordTagEntity
import com.eberjohns.memento.data.db.TagDao
import com.eberjohns.memento.data.db.TagEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class RoomSearchAndTagRepository(
    private val database: LifeOsDatabase,
    private val tagDao: TagDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : SearchAndTagRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun searchNotes(
        query: String,
        tagIdFilter: String?,
        limit: Int,
    ): List<NoteSearchResult> {
        val ftsQuery = buildFtsQuery(query)
        if (ftsQuery.isBlank()) return emptyList()

        val sql = buildString {
            append(
                """
                SELECT n.id, n.created_at, n.updated_at, n.deleted_at, n.device_id, n.rev,
                       n.synced_rev, n.server_seq, n.title, n.raw_text, n.body, n.note_type,
                       n.capture_method, n.occurred_at, n.pinned, n.details,
                       snippet(notes_fts, -1, '[', ']', '...', 16) AS snip
                FROM notes_fts
                JOIN notes n ON n.id = notes_fts.note_id
                """.trimIndent()
            )
            if (tagIdFilter != null) {
                append("\nJOIN record_tags rt ON rt.record_id = n.id AND rt.record_type = 'note' AND rt.tag_id = ? AND rt.deleted_at IS NULL")
            }
            append("\nWHERE notes_fts MATCH ? AND n.deleted_at IS NULL")
            append("\nORDER BY rank")
            append("\nLIMIT ?")
        }

        val rows = database.useReaderConnection { conn ->
            conn.usePrepared(sql) { stmt ->
                var idx = 1
                if (tagIdFilter != null) {
                    stmt.bindText(idx++, tagIdFilter)
                }
                stmt.bindText(idx++, ftsQuery)
                stmt.bindLong(idx, limit.toLong())

                val results = mutableListOf<Pair<Note, String>>()
                while (stmt.step()) {
                    val note = Note(
                        id = stmt.getText(0),
                        createdAt = stmt.getLong(1),
                        updatedAt = stmt.getLong(2),
                        deletedAt = if (stmt.isNull(3)) null else stmt.getLong(3),
                        deviceId = stmt.getText(4),
                        rev = stmt.getLong(5),
                        syncedRev = if (stmt.isNull(6)) null else stmt.getLong(6),
                        serverSeq = if (stmt.isNull(7)) null else stmt.getLong(7),
                        title = if (stmt.isNull(8)) null else stmt.getText(8),
                        rawText = stmt.getText(9),
                        body = stmt.getText(10),
                        noteType = NoteType.entries.firstOrNull { it.name.equals(stmt.getText(11), true) } ?: NoteType.GENERIC,
                        captureMethod = CaptureMethod.entries.firstOrNull { it.name.equals(stmt.getText(12), true) } ?: CaptureMethod.TYPED,
                        occurredAt = stmt.getLong(13),
                        pinned = stmt.getLong(14) != 0L,
                        details = runCatching { json.decodeFromString<NoteDetails>(stmt.getText(15)) }
                            .getOrDefault(NoteDetails()),
                    )
                    val snippet = if (stmt.isNull(16)) "" else stmt.getText(16)
                    results += note to snippet
                }
                results
            }
        }

        return rows.map { (note, snippet) ->
            val tags = tagDao.getTagsForRecord("note", note.id).map { it.toDomain() }
            NoteSearchResult(note = note, snippet = snippet, tags = tags)
        }
    }

    override suspend fun explainSearchPlan(query: String): List<String> {
        val ftsQuery = buildFtsQuery(query)
        if (ftsQuery.isBlank()) return emptyList()
        return database.useReaderConnection { conn ->
            conn.usePrepared(
                """
                EXPLAIN QUERY PLAN
                SELECT n.id
                FROM notes_fts
                JOIN notes n ON n.id = notes_fts.note_id
                WHERE notes_fts MATCH ? AND n.deleted_at IS NULL
                ORDER BY rank
                LIMIT 50
                """.trimIndent()
            ) { stmt ->
                stmt.bindText(1, ftsQuery)
                val plan = mutableListOf<String>()
                while (stmt.step()) {
                    plan += stmt.getText(3)
                }
                plan
            }
        }
    }

    override suspend fun rebuildSearchIndex() {
        database.useWriterConnection { conn ->
            conn.immediateTransaction {
                usePrepared("DELETE FROM notes_fts") { it.step() }
                usePrepared(
                    """
                    INSERT INTO notes_fts(note_id, title, body)
                    SELECT id, COALESCE(title, ''), body
                    FROM notes
                    WHERE deleted_at IS NULL
                    """.trimIndent()
                ) { it.step() }
            }
        }
    }

    override fun observeAllTags(): Flow<List<Tag>> =
        tagDao.observeAllTags().map { list -> list.map { it.toDomain() } }

    override fun observeTagsForRecord(recordType: String, recordId: String): Flow<List<Tag>> =
        tagDao.observeTagsForRecord(recordType, recordId).map { list -> list.map { it.toDomain() } }

    override fun observeNotesByTag(tagId: String): Flow<List<Note>> =
        tagDao.observeNotesByTag(tagId).map { list -> list.map { it.toDomain() } }

    override suspend fun createOrGetTag(name: String): Tag {
        val clean = name.trim().removePrefix("#")
        require(clean.isNotBlank()) { "Tag name cannot be blank" }
        val normalized = clean.lowercase()
        val existing = tagDao.findActiveByNormalizedName(normalized)
        if (existing != null) return existing.toDomain()

        val now = clock.nowEpochMs()
        val entity = TagEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            name = clean,
            nameNormalized = normalized,
        )
        tagDao.insertTag(entity)
        return entity.toDomain()
    }

    override suspend fun renameTag(tagId: String, newName: String) {
        val clean = newName.trim().removePrefix("#")
        require(clean.isNotBlank()) { "Tag name cannot be blank" }
        tagDao.renameTag(
            tagId = tagId,
            name = clean,
            normalized = clean.lowercase(),
            updatedAt = clock.nowEpochMs(),
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun deleteTag(tagId: String) {
        val now = clock.nowEpochMs()
        tagDao.softDeleteTag(
            tagId = tagId,
            deletedAt = now,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun addTagToRecord(recordType: String, recordId: String, tagId: String) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val existing = tagDao.findRecordTag(recordType, recordId, tagId)
        when {
            existing == null -> {
                tagDao.insertRecordTag(
                    RecordTagEntity(
                        id = idGenerator.newId(),
                        createdAt = now,
                        updatedAt = now,
                        deletedAt = null,
                        deviceId = deviceId,
                        rev = 1L,
                        syncedRev = null,
                        serverSeq = null,
                        recordType = recordType,
                        recordId = recordId,
                        tagId = tagId,
                    )
                )
            }
            existing.deletedAt != null -> {
                tagDao.restoreRecordTag(existing.id, updatedAt = now, deviceId = deviceId)
            }
        }
    }

    override suspend fun removeTagFromRecord(recordType: String, recordId: String, tagId: String) {
        val now = clock.nowEpochMs()
        tagDao.softDeleteRecordTag(
            recordType = recordType,
            recordId = recordId,
            tagId = tagId,
            deletedAt = now,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    internal fun buildFtsQuery(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""
        // Preserve explicit quoted phrase queries, otherwise turn tokens into safe prefix terms.
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length >= 2) {
            return trimmed
        }
        val tokens = trimmed.split(Regex("\\s+"))
            .map { it.replace("\"", "").trim() }
            .filter { it.isNotBlank() }
        return tokens.joinToString(" ") { token ->
            if (token.endsWith("*")) token else "\"$token\"*"
        }
    }
}
