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
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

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
    fun migrationHarnessCreatesV1Schema() {
        testDbFile.parentFile?.mkdirs()
        if (testDbFile.exists()) testDbFile.delete()

        val connection = helper.createDatabase(1)
        connection.execSQL("INSERT INTO app_meta (`key`, `value`) VALUES ('smoke', 'ok')")
        connection.close()
    }
}
