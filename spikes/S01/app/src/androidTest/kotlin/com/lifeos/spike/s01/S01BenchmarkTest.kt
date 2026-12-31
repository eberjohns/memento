package com.lifeos.spike.s01

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.room.useReaderConnection
import androidx.room.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID
import kotlin.math.ceil
import kotlin.random.Random

@RunWith(AndroidJUnit4::class)
class S01BenchmarkTest {

    @Test
    fun repositoryEnforcesRawTextImmutability() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder<SpikeDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        try {
            val repo = NoteRepository(db.spikeDao())
            val note = NoteEntity(
                id = "01900000-0000-7000-8000-000000000001",
                createdAt = 1000L,
                updatedAt = 1000L,
                deletedAt = null,
                deviceId = "dev-1",
                rev = 1L,
                syncedRev = null,
                serverSeq = null,
                title = "Initial",
                rawText = "Immutable raw capture",
                body = "Immutable raw capture",
            )
            repo.create(note)
            repo.editBody(note.id, "Edited body text", 2000L)

            val loaded = repo.get(note.id)!!
            assertEquals("Immutable raw capture", loaded.rawText)
            assertEquals("Edited body text", loaded.body)
            assertEquals(2L, loaded.rev)
        } finally {
            db.close()
        }
    }

    @Test
    fun migrationV1ToV2WithBackupPreservesData() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("s01-migration-v1-v2.db")
        val backupsDir = File(context.filesDir, "s01-backups")
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()
        backupsDir.deleteRecursively()

        // Create v1 schema manually with realistic data (unicode, long text, soft-deleted row)
        val driver = BundledSQLiteDriver()
        val conn = driver.open(dbFile.absolutePath)
        conn.execSQL(
            """
            CREATE TABLE IF NOT EXISTS notes (
                id TEXT NOT NULL PRIMARY KEY,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                deleted_at INTEGER,
                device_id TEXT NOT NULL,
                rev INTEGER NOT NULL,
                synced_rev INTEGER,
                server_seq INTEGER,
                title TEXT,
                raw_text TEXT NOT NULL,
                body TEXT NOT NULL
            )
            """.trimIndent()
        )
        conn.execSQL("CREATE INDEX IF NOT EXISTS index_notes_deleted_at_updated_at ON notes (deleted_at, updated_at)")
        conn.execSQL(
            """
            CREATE VIRTUAL TABLE IF NOT EXISTS notes_fts4 USING FTS4(
                title TEXT, body TEXT, content=`notes`
            )
            """.trimIndent()
        )
        conn.execSQL(
            """
            CREATE TABLE IF NOT EXISTS relations (
                id TEXT NOT NULL PRIMARY KEY,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                deleted_at INTEGER,
                device_id TEXT NOT NULL,
                rev INTEGER NOT NULL,
                synced_rev INTEGER,
                server_seq INTEGER,
                source_type TEXT NOT NULL,
                source_id TEXT NOT NULL,
                target_type TEXT NOT NULL,
                target_id TEXT NOT NULL,
                relation_type TEXT NOT NULL,
                origin TEXT NOT NULL
            )
            """.trimIndent()
        )
        conn.execSQL("CREATE INDEX IF NOT EXISTS index_relations_source_id_deleted_at ON relations (source_id, deleted_at)")
        conn.execSQL("CREATE INDEX IF NOT EXISTS index_relations_target_id_deleted_at ON relations (target_id, deleted_at)")
        conn.execSQL(
            """
            INSERT INTO notes (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, raw_text, body)
            VALUES ('n1', 100, 100, NULL, 'd1', 1, NULL, NULL, 'Unicode 🚀', 'raw 🚀', 'body 🚀')
            """.trimIndent()
        )
        conn.execSQL(
            """
            INSERT INTO notes (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, raw_text, body)
            VALUES ('n2', 100, 100, 200, 'd1', 2, NULL, NULL, 'Deleted', 'raw del', 'body del')
            """.trimIndent()
        )
        conn.execSQL("PRAGMA user_version = 1")
        conn.close()

        // Pre-migration backup
        val backup = PreMigrationBackup.backupIfNeeded(dbFile, backupsDir, targetVersion = 2)
        assertNotNull(backup)
        assertTrue(backup!!.exists())

        // Open at v2 with MIGRATION_1_2
        val dbV2 = Room.databaseBuilder<SpikeDatabase>(context, dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .addMigrations(SpikeDatabase.MIGRATION_1_2)
            .build()
        try {
            val n1 = dbV2.spikeDao().getNote("n1")
            val n2 = dbV2.spikeDao().getNote("n2")
            assertNotNull(n1)
            assertNotNull(n2)
            assertEquals("raw 🚀", n1!!.rawText)
            assertEquals(null, n1.priority)
            assertEquals(200L, n2!!.deletedAt)
        } finally {
            dbV2.close()
        }
    }

    @Test
    fun benchmark10kNotesAnd20kRelations() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("s01-benchmark.db")
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val db = Room.databaseBuilder<SpikeDatabase>(context, dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .build()

        try {
            val dao = db.spikeDao()
            val rng = Random(42)
            val vocab = listOf(
                "hackathon", "poco", "train", "guitar", "kotlin", "room", "sqlite",
                "poster", "college", "camera", "deadline", "certificate", "budget", "meeting"
            )

            // Create FTS5 virtual table + triggers on the same BundledSQLiteDriver
            db.useWriterConnection { conn ->
                conn.usePrepared(
                    """
                    CREATE VIRTUAL TABLE IF NOT EXISTS notes_fts5 USING fts5(
                        note_id UNINDEXED,
                        title,
                        body,
                        tokenize='unicode61'
                    )
                    """.trimIndent()
                ) { it.step() }
                conn.usePrepared(
                    """
                    CREATE TRIGGER IF NOT EXISTS notes_ai AFTER INSERT ON notes BEGIN
                        INSERT INTO notes_fts5(note_id, title, body) VALUES (new.id, COALESCE(new.title, ''), new.body);
                    END;
                    """.trimIndent()
                ) { it.step() }
            }

            // Seed 10,000 notes
            val notes = ArrayList<NoteEntity>(10_000)
            for (i in 0 until 10_000) {
                val w1 = vocab[i % vocab.size]
                val w2 = vocab[(i * 7) % vocab.size]
                val baseBody = "Note $i about $w1 and $w2. " + "Lorem ipsum dolor sit amet consectetur adipiscing elit. ".repeat(4)
                val body = if (i % 500 == 0) baseBody.repeat(70) else baseBody // a few ~20k char notes
                notes += NoteEntity(
                    id = "note-${i.toString().padStart(5, '0')}",
                    createdAt = 1_700_000_000_000L + i,
                    updatedAt = 1_700_000_000_000L + i,
                    deletedAt = if (i % 200 == 0) 1_700_000_100_000L else null,
                    deviceId = "poco-m2-pro",
                    rev = 1L,
                    syncedRev = null,
                    serverSeq = null,
                    title = "Title $w1 $i",
                    rawText = body,
                    body = body,
                )
            }

            val relations = ArrayList<RelationEntity>(20_000)
            for (i in 0 until 20_000) {
                val src = "note-${rng.nextInt(10_000).toString().padStart(5, '0')}"
                val dst = "note-${rng.nextInt(10_000).toString().padStart(5, '0')}"
                relations += RelationEntity(
                    id = UUID.randomUUID().toString(),
                    createdAt = 1_700_000_000_000L + i,
                    updatedAt = 1_700_000_000_000L + i,
                    deletedAt = null,
                    deviceId = "poco-m2-pro",
                    rev = 1L,
                    syncedRev = null,
                    serverSeq = null,
                    sourceType = "note",
                    sourceId = src,
                    targetType = "note",
                    targetId = dst,
                    relationType = "related_to",
                    origin = "manual",
                )
            }

            val tInsertStart = System.nanoTime()
            notes.chunked(500).forEach { dao.insertNotes(it) }
            relations.chunked(1000).forEach { dao.insertRelations(it) }
            val insertMs = (System.nanoTime() - tInsertStart) / 1_000_000.0

            // Measure FTS4 search (30 queries: prefix + phrase)
            val fts4Times = mutableListOf<Double>()
            for (i in 0 until 30) {
                val q = if (i % 2 == 0) "${vocab[i % vocab.size]}*" else "\"${vocab[i % vocab.size]} and\""
                val t0 = System.nanoTime()
                val res = dao.searchFts4(q)
                fts4Times += (System.nanoTime() - t0) / 1_000_000.0
                assertTrue("FTS4 query '$q' returned empty", res.isNotEmpty())
            }

            // Measure FTS5 search (30 queries: prefix + phrase)
            val fts5Times = mutableListOf<Double>()
            for (i in 0 until 30) {
                val q = if (i % 2 == 0) "${vocab[i % vocab.size]}*" else "\"${vocab[i % vocab.size]} and\""
                val t0 = System.nanoTime()
                val count = db.useReaderConnection { conn ->
                    conn.usePrepared(
                        """
                        SELECT n.id FROM notes n
                        JOIN notes_fts5 f ON n.id = f.note_id
                        WHERE notes_fts5 MATCH ? AND n.deleted_at IS NULL
                        LIMIT 50
                        """.trimIndent()
                    ) { stmt ->
                        stmt.bindText(1, q)
                        var c = 0
                        while (stmt.step()) c++
                        c
                    }
                }
                fts5Times += (System.nanoTime() - t0) / 1_000_000.0
                assertTrue("FTS5 query '$q' returned empty", count > 0)
            }

            // Measure 2-hop neighbors recursive query (30 queries)
            val hopTimes = mutableListOf<Double>()
            for (i in 0 until 30) {
                val startId = "note-${(i * 111).toString().padStart(5, '0')}"
                val t0 = System.nanoTime()
                dao.neighbors2Hop(startId)
                hopTimes += (System.nanoTime() - t0) / 1_000_000.0
            }

            val dbSizeMb = dbFile.length() / (1024.0 * 1024.0)
            val fts4P95 = percentile95(fts4Times)
            val fts5P95 = percentile95(fts5Times)
            val hopP95 = percentile95(hopTimes)

            val summary = buildString {
                appendLine("=== S01_BENCHMARK RESULTS ===")
                appendLine("Insert 10k notes + 20k relations: %.1f ms".format(insertMs))
                appendLine("FTS4 search p95 (ms): %.2f (max %.2f)".format(fts4P95, fts4Times.max()))
                appendLine("FTS5 search p95 (ms): %.2f (max %.2f)".format(fts5P95, fts5Times.max()))
                appendLine("2-hop neighbors p95 (ms): %.2f (max %.2f)".format(hopP95, hopTimes.max()))
                appendLine("DB size at 10k notes + 20k relations: %.2f MB".format(dbSizeMb))
            }
            Log.i("S01_BENCHMARK", summary)
            println(summary)

            assertTrue("FTS5 p95 ($fts5P95 ms) exceeded 200 ms budget", fts5P95 < 200.0)
            assertTrue("2-hop p95 ($hopP95 ms) exceeded 100 ms budget", hopP95 < 100.0)
        } finally {
            db.close()
        }
    }

    private fun percentile95(values: List<Double>): Double {
        val sorted = values.sorted()
        val idx = (ceil(0.95 * sorted.size).toInt() - 1).coerceIn(0, sorted.lastIndex)
        return sorted[idx]
    }
}
