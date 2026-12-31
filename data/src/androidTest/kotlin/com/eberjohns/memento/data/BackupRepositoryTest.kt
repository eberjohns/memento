package com.eberjohns.memento.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.eberjohns.memento.core.id.UuidV7Generator
import com.eberjohns.memento.core.time.SystemClock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import com.eberjohns.memento.data.repository.RoomBackupRepository
import com.eberjohns.memento.data.repository.RoomNoteRepository
import com.eberjohns.memento.data.repository.RoomSearchAndTagRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {

    private fun openInMemoryDb(context: Context): LifeOsDatabase =
        Room.inMemoryDatabaseBuilder<LifeOsDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .addCallback(LifeOsDatabase.FTS5_CALLBACK)
            .build()

    @Test
    fun roundTripExportWipeRestorePreservesAllEntitiesAndRawText() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceDb = openInMemoryDb(context)
        val targetDb = openInMemoryDb(context)

        try {
            val clock = SystemClock()
            val idGen = UuidV7Generator(clock)
            val deviceId = RoomDeviceIdProvider(sourceDb.appMetaDao(), idGen)
            val noteRepo = RoomNoteRepository(sourceDb.noteDao(), clock, idGen, deviceId)
            val tagRepo = RoomSearchAndTagRepository(sourceDb, sourceDb.tagDao(), clock, idGen, deviceId)
            val backupRepo = RoomBackupRepository(context, sourceDb, clock, deviceId)

            val n1 = noteRepo.createNote("Original raw 🚀", title = "Keep")
            noteRepo.updateNote(n1.id, title = "Keep edited", body = "Edited body 🚀")
            val n2 = noteRepo.createNote("To trash")
            noteRepo.softDelete(n2.id)

            val tag = tagRepo.createOrGetTag("memento")
            tagRepo.addTagToRecord("note", n1.id, tag.id)

            val zipOut = ByteArrayOutputStream()
            val manifest = backupRepo.exportToStream(zipOut, appVersion = "0.1.0")
            assertEquals(2, manifest.counts["notes"])
            assertEquals(1, manifest.counts["tags"])
            assertEquals(1, manifest.counts["record_tags"])

            // Restore into empty targetDb
            val targetBackupRepo = RoomBackupRepository(
                context,
                targetDb,
                clock,
                RoomDeviceIdProvider(targetDb.appMetaDao(), idGen),
            )
            targetBackupRepo.restoreFromStream(ByteArrayInputStream(zipOut.toByteArray()))

            val restoredNote = targetDb.noteDao().getById(n1.id)!!
            assertEquals("Original raw 🚀", restoredNote.rawText)
            assertEquals("Edited body 🚀", restoredNote.body)
            assertEquals("Keep edited", restoredNote.title)
            assertEquals(2L, restoredNote.rev)

            val restoredTrashed = targetDb.noteDao().observeTrashedNotes().first()
            assertEquals(1, restoredTrashed.size)
            assertEquals(n2.id, restoredTrashed.first().id)

            val restoredSearch = RoomSearchAndTagRepository(
                targetDb,
                targetDb.tagDao(),
                clock,
                idGen,
                RoomDeviceIdProvider(targetDb.appMetaDao(), idGen),
            )
            assertEquals(1, restoredSearch.searchNotes("Edited").size)
            assertEquals(1, restoredSearch.observeTagsForRecord("note", n1.id).first().size)
        } finally {
            sourceDb.close()
            targetDb.close()
        }
    }

    @Test
    fun corruptAndFutureArchivesFailSafelyWithoutWipingData() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = openInMemoryDb(context)
        try {
            val clock = SystemClock()
            val idGen = UuidV7Generator(clock)
            val deviceId = RoomDeviceIdProvider(db.appMetaDao(), idGen)
            val noteRepo = RoomNoteRepository(db.noteDao(), clock, idGen, deviceId)
            val backupRepo = RoomBackupRepository(context, db, clock, deviceId)

            val existing = noteRepo.createNote("Must not be lost")

            // 1. Missing manifest
            val emptyZip = ByteArrayOutputStream().apply {
                ZipOutputStream(this).use { zip ->
                    zip.putNextEntry(ZipEntry("notes.json"))
                    zip.write("[]".toByteArray())
                    zip.closeEntry()
                }
            }.toByteArray()
            val missingManifestResult = runCatching {
                backupRepo.restoreFromStream(ByteArrayInputStream(emptyZip))
            }
            assertTrue(missingManifestResult.isFailure)

            // 2. Future format version
            val futureZip = ByteArrayOutputStream().apply {
                ZipOutputStream(this).use { zip ->
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(
                        """{"formatVersion":999,"appVersion":"9.0","createdAt":1,"deviceId":"d","counts":{},"sha256":{}}"""
                            .toByteArray()
                    )
                    zip.closeEntry()
                }
            }.toByteArray()
            val futureResult = runCatching {
                backupRepo.restoreFromStream(ByteArrayInputStream(futureZip))
            }
            assertTrue(futureResult.isFailure)

            // Existing data is untouched
            assertEquals("Must not be lost", db.noteDao().getById(existing.id)?.body)
        } finally {
            db.close()
        }
    }
}
