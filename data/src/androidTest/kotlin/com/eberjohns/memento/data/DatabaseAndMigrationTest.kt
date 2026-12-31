package com.eberjohns.memento.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eberjohns.memento.core.id.UuidV7Generator
import com.eberjohns.memento.core.time.SystemClock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.db.PreMigrationBackup
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class DatabaseAndMigrationTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val testDbFile = instrumentation.targetContext.getDatabasePath("migration-smoke-test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = testDbFile,
        driver = BundledSQLiteDriver(),
        databaseClass = LifeOsDatabase::class,
    )

    @Test
    fun databaseOpensAndDeviceIdPersists() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder<LifeOsDatabase>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        try {
            val provider = RoomDeviceIdProvider(db.appMetaDao(), UuidV7Generator(SystemClock()))
            val id1 = provider.getOrCreateDeviceId()
            val id2 = provider.getOrCreateDeviceId()

            assertNotNull(id1)
            assertEquals(id1, id2)
            assertEquals(id1, db.appMetaDao().getValue("device_id"))
        } finally {
            db.close()
        }
    }

    @Test
    fun migrationV1ToV2PreservesAppMetaAndCreatesNotes() {
        testDbFile.parentFile?.mkdirs()
        if (testDbFile.exists()) testDbFile.delete()

        val v1Conn = helper.createDatabase(1)
        v1Conn.execSQL("INSERT INTO app_meta (`key`, `value`) VALUES ('device_id', 'test-device-1')")
        v1Conn.close()

        val v2Conn = helper.runMigrationsAndValidate(
            version = 2,
            migrations = listOf(LifeOsDatabase.MIGRATION_1_2),
        )
        v2Conn.prepare("SELECT value FROM app_meta WHERE `key` = 'device_id'").use { stmt ->
            assertTrue(stmt.step())
            assertEquals("test-device-1", stmt.getText(0))
        }
        v2Conn.execSQL(
            """
            INSERT INTO notes (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, raw_text, body, note_type, capture_method, occurred_at, pinned, details)
            VALUES ('n1', 100, 100, NULL, 'test-device-1', 1, NULL, NULL, NULL, 'raw', 'body', 'generic', 'typed', 100, 0, '{"v":1}')
            """.trimIndent()
        )
        v2Conn.close()
    }

    @Test
    fun preMigrationBackupCapturesUncheckpointedWalAndSkipsSameVersion() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("wal-backup-test.db")
        val backupsDir = File(context.filesDir, "wal-backups-test")
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()
        File("${dbFile.absolutePath}-wal").delete()
        File("${dbFile.absolutePath}-shm").delete()
        backupsDir.deleteRecursively()

        val driver = BundledSQLiteDriver()
        val conn = driver.open(dbFile.absolutePath)
        conn.execSQL("PRAGMA journal_mode = WAL")
        conn.execSQL("PRAGMA wal_autocheckpoint = 0")
        conn.execSQL("CREATE TABLE IF NOT EXISTS app_meta (`key` TEXT NOT NULL PRIMARY KEY, `value` TEXT NOT NULL)")
        conn.execSQL("INSERT INTO app_meta (`key`, `value`) VALUES ('wal_key', 'uncheckpointed_value')")
        conn.execSQL("PRAGMA user_version = 1")
        // Keep connection open or close without manual checkpoint; WAL frames exist.
        conn.close()

        // Should create backup because currentVersion (1) < targetVersion (2)
        val backup = PreMigrationBackup.backupIfNeeded(
            dbFile = dbFile,
            backupsDir = backupsDir,
            targetVersion = 2,
            driver = driver,
        )
        assertNotNull(backup)
        assertTrue(backup!!.exists())

        // Verify backup has the WAL-inserted row and passes integrity_check
        val backupConn = driver.open(backup.absolutePath)
        try {
            backupConn.prepare("PRAGMA integrity_check").use { stmt ->
                assertTrue(stmt.step())
                assertEquals("ok", stmt.getText(0))
            }
            backupConn.prepare("SELECT value FROM app_meta WHERE `key` = 'wal_key'").use { stmt ->
                assertTrue(stmt.step())
                assertEquals("uncheckpointed_value", stmt.getText(0))
            }
        } finally {
            backupConn.close()
        }

        // Calling again when targetVersion == 1 (not increasing) should be a no-op
        val skipped = PreMigrationBackup.backupIfNeeded(
            dbFile = dbFile,
            backupsDir = backupsDir,
            targetVersion = 1,
            driver = driver,
        )
        assertNull(skipped)
    }
}
