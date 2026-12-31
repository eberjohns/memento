package com.eberjohns.memento.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.room.useWriterConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eberjohns.memento.core.id.UuidV7Generator
import com.eberjohns.memento.core.time.SystemClock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import com.eberjohns.memento.data.repository.RoomNoteRepository
import com.eberjohns.memento.data.repository.RoomSearchAndTagRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Fts5AndTagTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val dbFile = instrumentation.targetContext.getDatabasePath("fts5-migration-test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = dbFile,
        driver = BundledSQLiteDriver(),
        databaseClass = LifeOsDatabase::class,
    )

    @Test
    fun migrationV2ToV3CreatesFts5TriggersAndTagsAndIndexesExistingNotes() {
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val v2Conn = helper.createDatabase(2)
        v2Conn.execSQL(
            """
            INSERT INTO notes (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, raw_text, body, note_type, capture_method, occurred_at, pinned, details)
            VALUES ('n-mig', 100, 100, NULL, 'dev', 1, NULL, NULL, 'Migrated', 'raw migrated 🚀', 'body migrated 🚀', 'generic', 'typed', 100, 0, '{"v":1}')
            """.trimIndent()
        )
        v2Conn.close()

        val v3Conn = helper.runMigrationsAndValidate(
            version = 3,
            migrations = listOf(LifeOsDatabase.MIGRATION_2_3),
        )
        v3Conn.prepare("SELECT note_id FROM notes_fts WHERE notes_fts MATCH 'migrated'").use { stmt ->
            assertTrue(stmt.step())
            assertEquals("n-mig", stmt.getText(0))
        }
        v3Conn.close()
    }

    @Test
    fun fts5TriggersRebuildRankPlanAndTagRulesWork() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder<LifeOsDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .addCallback(LifeOsDatabase.FTS5_CALLBACK)
            .build()
        try {
            val clock = SystemClock()
            val idGen = UuidV7Generator(clock)
            val deviceId = RoomDeviceIdProvider(db.appMetaDao(), idGen)
            val noteRepo = RoomNoteRepository(db.noteDao(), clock, idGen, deviceId)
            val searchRepo = RoomSearchAndTagRepository(db, db.tagDao(), clock, idGen, deviceId)

            val note = noteRepo.createNote(text = "Alpha beta café naïve phrase", title = "FtsTitle")
            // Prefix & phrase & unicode search
            assertEquals(1, searchRepo.searchNotes("Alph").size)
            assertEquals(1, searchRepo.searchNotes("\"Alpha beta\"").size)
            assertEquals(1, searchRepo.searchNotes("café").size)

            // Explain query plan uses FTS5 virtual table
            val plan = searchRepo.explainSearchPlan("Alpha")
            assertTrue(plan.any { it.contains("notes_fts", ignoreCase = true) })

            // Update reflects in FTS5 without changing raw_text
            noteRepo.updateNote(note.id, title = "UpdatedTitle", body = "Gamma delta")
            assertTrue(searchRepo.searchNotes("Alpha").isEmpty())
            assertEquals(1, searchRepo.searchNotes("Gamma").size)

            // Soft delete removes from FTS5; restore puts it back
            noteRepo.softDelete(note.id)
            assertTrue(searchRepo.searchNotes("Gamma").isEmpty())
            noteRepo.restore(note.id)
            assertEquals(1, searchRepo.searchNotes("Gamma").size)

            // Rebuild recovers from corrupt/cleared FTS5
            db.useWriterConnection { conn ->
                conn.usePrepared("DELETE FROM notes_fts") { it.step() }
            }
            assertTrue(searchRepo.searchNotes("Gamma").isEmpty())
            searchRepo.rebuildSearchIndex()
            assertEquals(1, searchRepo.searchNotes("Gamma").size)

            // Tag CRUD: rename does not touch note.rawText; removeTag soft-deletes record_tags
            val tag = searchRepo.createOrGetTag("Kotlin")
            searchRepo.addTagToRecord("note", note.id, tag.id)
            assertEquals(1, searchRepo.observeTagsForRecord("note", note.id).first().size)

            searchRepo.renameTag(tag.id, "KotlinMultiplatform")
            val renamed = searchRepo.observeTagsForRecord("note", note.id).first().first()
            assertEquals("KotlinMultiplatform", renamed.name)
            assertEquals("Alpha beta café naïve phrase", db.noteDao().getById(note.id)!!.rawText)

            searchRepo.removeTagFromRecord("note", note.id, tag.id)
            assertTrue(searchRepo.observeTagsForRecord("note", note.id).first().isEmpty())
            val rtRow = db.tagDao().findRecordTag("note", note.id, tag.id)!!
            assertTrue(rtRow.deletedAt != null)
        } finally {
            db.close()
        }
    }
}
