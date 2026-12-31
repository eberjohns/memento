package com.eberjohns.memento.data.repository

import android.content.Context
import androidx.room.immediateTransaction
import androidx.room.useReaderConnection
import androidx.room.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.repository.BackupManifest
import com.eberjohns.memento.core.repository.BackupPreview
import com.eberjohns.memento.core.repository.BackupRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.db.NotesFtsSchema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

@Serializable
private data class ExportNoteRow(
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
    val noteType: String,
    val captureMethod: String,
    val occurredAt: Long,
    val pinned: Boolean,
    val details: String,
)

@Serializable
private data class ExportTagRow(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val name: String,
    val nameNormalized: String,
)

@Serializable
private data class ExportRecordTagRow(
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

class RoomBackupRepository(
    private val context: Context,
    private val database: LifeOsDatabase,
    private val clock: Clock,
    private val deviceIdProvider: DeviceIdProvider,
) : BackupRepository {

    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
    }

    override suspend fun exportToStream(output: OutputStream, appVersion: String): BackupManifest =
        withContext(Dispatchers.IO) {
            val notes = readAllNotes()
            val tags = readAllTags()
            val recordTags = readAllRecordTags()

            val entityPayloads = linkedMapOf(
                "notes.json" to json.encodeToString(notes).toByteArray(Charsets.UTF_8),
                "tags.json" to json.encodeToString(tags).toByteArray(Charsets.UTF_8),
                "record_tags.json" to json.encodeToString(recordTags).toByteArray(Charsets.UTF_8),
            )

            val manifest = BackupManifest(
                formatVersion = BackupManifest.CURRENT_FORMAT_VERSION,
                appVersion = appVersion,
                createdAt = clock.nowEpochMs(),
                deviceId = deviceIdProvider.getOrCreateDeviceId(),
                counts = mapOf(
                    "notes" to notes.size,
                    "tags" to tags.size,
                    "record_tags" to recordTags.size,
                ),
                sha256 = entityPayloads.mapValues { (_, bytes) -> sha256Hex(bytes) },
            )
            val manifestBytes = json.encodeToString(manifest).toByteArray(Charsets.UTF_8)

            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(manifestBytes)
                zip.closeEntry()

                entityPayloads.forEach { (name, bytes) ->
                    zip.putNextEntry(ZipEntry(name))
                    zip.write(bytes)
                    zip.closeEntry()
                }
            }
            manifest
        }

    override suspend fun previewArchive(input: InputStream): BackupPreview =
        withContext(Dispatchers.IO) {
            val entries = readZipEntries(input)
            val manifest = parseAndValidateManifest(entries)
            BackupPreview(manifest = manifest)
        }

    override suspend fun restoreFromStream(input: InputStream): BackupManifest =
        withContext(Dispatchers.IO) {
            val entries = readZipEntries(input)
            val manifest = parseAndValidateManifest(entries)

            val notesBytes = entries["notes.json"] ?: error("Missing notes.json in archive.")
            val tagsBytes = entries["tags.json"] ?: error("Missing tags.json in archive.")
            val recordTagsBytes = entries["record_tags.json"] ?: error("Missing record_tags.json in archive.")

            val notes = json.decodeFromString<List<ExportNoteRow>>(notesBytes.toString(Charsets.UTF_8))
            val tags = json.decodeFromString<List<ExportTagRow>>(tagsBytes.toString(Charsets.UTF_8))
            val recordTags = json.decodeFromString<List<ExportRecordTagRow>>(recordTagsBytes.toString(Charsets.UTF_8))

            // Create an automatic pre-restore backup of the current live DB if it's file-backed.
            createPreRestoreBackupIfPresent()

            database.useWriterConnection { conn ->
                conn.immediateTransaction {
                    usePrepared("DELETE FROM record_tags") { it.step() }
                    usePrepared("DELETE FROM tags") { it.step() }
                    usePrepared("DELETE FROM notes") { it.step() }

                    notes.forEach { n ->
                        usePrepared(
                            """
                            INSERT INTO notes (
                                id, created_at, updated_at, deleted_at, device_id, rev,
                                synced_rev, server_seq, title, raw_text, body, note_type,
                                capture_method, occurred_at, pinned, details
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """.trimIndent()
                        ) { stmt ->
                            stmt.bindText(1, n.id)
                            stmt.bindLong(2, n.createdAt)
                            stmt.bindLong(3, n.updatedAt)
                            if (n.deletedAt == null) stmt.bindNull(4) else stmt.bindLong(4, n.deletedAt)
                            stmt.bindText(5, n.deviceId)
                            stmt.bindLong(6, n.rev)
                            if (n.syncedRev == null) stmt.bindNull(7) else stmt.bindLong(7, n.syncedRev)
                            if (n.serverSeq == null) stmt.bindNull(8) else stmt.bindLong(8, n.serverSeq)
                            if (n.title == null) stmt.bindNull(9) else stmt.bindText(9, n.title)
                            stmt.bindText(10, n.rawText)
                            stmt.bindText(11, n.body)
                            stmt.bindText(12, n.noteType)
                            stmt.bindText(13, n.captureMethod)
                            stmt.bindLong(14, n.occurredAt)
                            stmt.bindLong(15, if (n.pinned) 1L else 0L)
                            stmt.bindText(16, n.details)
                            stmt.step()
                        }
                    }

                    tags.forEach { t ->
                        usePrepared(
                            """
                            INSERT INTO tags (
                                id, created_at, updated_at, deleted_at, device_id, rev,
                                synced_rev, server_seq, name, name_normalized
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """.trimIndent()
                        ) { stmt ->
                            stmt.bindText(1, t.id)
                            stmt.bindLong(2, t.createdAt)
                            stmt.bindLong(3, t.updatedAt)
                            if (t.deletedAt == null) stmt.bindNull(4) else stmt.bindLong(4, t.deletedAt)
                            stmt.bindText(5, t.deviceId)
                            stmt.bindLong(6, t.rev)
                            if (t.syncedRev == null) stmt.bindNull(7) else stmt.bindLong(7, t.syncedRev)
                            if (t.serverSeq == null) stmt.bindNull(8) else stmt.bindLong(8, t.serverSeq)
                            stmt.bindText(9, t.name)
                            stmt.bindText(10, t.nameNormalized)
                            stmt.step()
                        }
                    }

                    recordTags.forEach { rt ->
                        usePrepared(
                            """
                            INSERT INTO record_tags (
                                id, created_at, updated_at, deleted_at, device_id, rev,
                                synced_rev, server_seq, record_type, record_id, tag_id
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """.trimIndent()
                        ) { stmt ->
                            stmt.bindText(1, rt.id)
                            stmt.bindLong(2, rt.createdAt)
                            stmt.bindLong(3, rt.updatedAt)
                            if (rt.deletedAt == null) stmt.bindNull(4) else stmt.bindLong(4, rt.deletedAt)
                            stmt.bindText(5, rt.deviceId)
                            stmt.bindLong(6, rt.rev)
                            if (rt.syncedRev == null) stmt.bindNull(7) else stmt.bindLong(7, rt.syncedRev)
                            if (rt.serverSeq == null) stmt.bindNull(8) else stmt.bindLong(8, rt.serverSeq)
                            stmt.bindText(9, rt.recordType)
                            stmt.bindText(10, rt.recordId)
                            stmt.bindText(11, rt.tagId)
                            stmt.step()
                        }
                    }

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
            manifest
        }

    private suspend fun readAllNotes(): List<ExportNoteRow> = database.useReaderConnection { conn ->
        conn.usePrepared(
            """
            SELECT id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq,
                   title, raw_text, body, note_type, capture_method, occurred_at, pinned, details
            FROM notes
            ORDER BY created_at ASC
            """.trimIndent()
        ) { stmt ->
            val list = mutableListOf<ExportNoteRow>()
            while (stmt.step()) {
                list += ExportNoteRow(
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
                    noteType = stmt.getText(11),
                    captureMethod = stmt.getText(12),
                    occurredAt = stmt.getLong(13),
                    pinned = stmt.getLong(14) != 0L,
                    details = stmt.getText(15),
                )
            }
            list
        }
    }

    private suspend fun readAllTags(): List<ExportTagRow> = database.useReaderConnection { conn ->
        conn.usePrepared(
            """
            SELECT id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq,
                   name, name_normalized
            FROM tags
            ORDER BY created_at ASC
            """.trimIndent()
        ) { stmt ->
            val list = mutableListOf<ExportTagRow>()
            while (stmt.step()) {
                list += ExportTagRow(
                    id = stmt.getText(0),
                    createdAt = stmt.getLong(1),
                    updatedAt = stmt.getLong(2),
                    deletedAt = if (stmt.isNull(3)) null else stmt.getLong(3),
                    deviceId = stmt.getText(4),
                    rev = stmt.getLong(5),
                    syncedRev = if (stmt.isNull(6)) null else stmt.getLong(6),
                    serverSeq = if (stmt.isNull(7)) null else stmt.getLong(7),
                    name = stmt.getText(8),
                    nameNormalized = stmt.getText(9),
                )
            }
            list
        }
    }

    private suspend fun readAllRecordTags(): List<ExportRecordTagRow> = database.useReaderConnection { conn ->
        conn.usePrepared(
            """
            SELECT id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq,
                   record_type, record_id, tag_id
            FROM record_tags
            ORDER BY created_at ASC
            """.trimIndent()
        ) { stmt ->
            val list = mutableListOf<ExportRecordTagRow>()
            while (stmt.step()) {
                list += ExportRecordTagRow(
                    id = stmt.getText(0),
                    createdAt = stmt.getLong(1),
                    updatedAt = stmt.getLong(2),
                    deletedAt = if (stmt.isNull(3)) null else stmt.getLong(3),
                    deviceId = stmt.getText(4),
                    rev = stmt.getLong(5),
                    syncedRev = if (stmt.isNull(6)) null else stmt.getLong(6),
                    serverSeq = if (stmt.isNull(7)) null else stmt.getLong(7),
                    recordType = stmt.getText(8),
                    recordId = stmt.getText(9),
                    tagId = stmt.getText(10),
                )
            }
            list
        }
    }

    private fun readZipEntries(input: InputStream): Map<String, ByteArray> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory) {
                    val out = ByteArrayOutputStream()
                    zip.copyTo(out)
                    entries[entry.name] = out.toByteArray()
                }
                zip.closeEntry()
            }
        }
        return entries
    }

    private fun parseAndValidateManifest(entries: Map<String, ByteArray>): BackupManifest {
        val manifestBytes = entries["manifest.json"]
            ?: error("Invalid .memento archive: missing manifest.json. Your current data was not changed.")
        val manifest = runCatching {
            json.decodeFromString<BackupManifest>(manifestBytes.toString(Charsets.UTF_8))
        }.getOrElse {
            error("Invalid manifest.json in archive. Your current data was not changed.")
        }

        if (manifest.formatVersion > BackupManifest.CURRENT_FORMAT_VERSION) {
            error(
                "This backup was created by a newer version of Memento (format v${manifest.formatVersion}). " +
                    "Please update the app. Your current data was not changed."
            )
        }

        manifest.sha256.forEach { (fileName, expectedHash) ->
            val bytes = entries[fileName]
                ?: error("Corrupt archive: missing $fileName. Your current data was not changed.")
            val actualHash = sha256Hex(bytes)
            if (!actualHash.equals(expectedHash, ignoreCase = true)) {
                error("Corrupt archive: checksum mismatch for $fileName. Your current data was not changed.")
            }
        }

        return manifest
    }

    private fun createPreRestoreBackupIfPresent() {
        val dbFile = context.getDatabasePath(LifeOsDatabase.DATABASE_NAME)
        if (!dbFile.exists() || dbFile.length() == 0L) return
        val backupsDir = File(context.filesDir, "backups")
        backupsDir.mkdirs()
        val backupFile = File(backupsDir, "pre-restore-${clock.nowEpochMs()}.db")
        if (backupFile.exists()) backupFile.delete()
        val driver = BundledSQLiteDriver()
        val conn = driver.open(dbFile.absolutePath)
        try {
            val escaped = backupFile.absolutePath.replace("'", "''")
            conn.prepare("VACUUM INTO '$escaped'").use { it.step() }
        } finally {
            conn.close()
        }
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
