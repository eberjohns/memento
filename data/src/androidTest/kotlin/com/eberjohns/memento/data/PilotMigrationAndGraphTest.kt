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
import com.eberjohns.memento.data.repository.RoomDiaryRepository
import com.eberjohns.memento.data.repository.RoomEventRepository
import com.eberjohns.memento.data.repository.RoomIntakeRepository
import com.eberjohns.memento.data.repository.RoomNoteRepository
import com.eberjohns.memento.data.repository.RoomPlanRepository
import com.eberjohns.memento.data.repository.RoomRelationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PilotMigrationAndGraphTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val dbFile = instrumentation.targetContext.getDatabasePath("pilot-v4-migration.db")

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = dbFile,
        driver = BundledSQLiteDriver(),
        databaseClass = LifeOsDatabase::class,
    )

    @Test
    fun migrationV3ToV4CreatesAllPilotTables() {
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val v3Conn = helper.createDatabase(3)
        v3Conn.execSQL(
            """
            INSERT INTO notes (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, raw_text, body, note_type, capture_method, occurred_at, pinned, details)
            VALUES ('n-v3', 100, 100, NULL, 'dev', 1, NULL, NULL, 'Existing', 'raw', 'body', 'generic', 'typed', 100, 0, '{"v":1}')
            """.trimIndent()
        )
        v3Conn.close()

        val v4Conn = helper.runMigrationsAndValidate(
            version = 4,
            migrations = listOf(LifeOsDatabase.MIGRATION_3_4),
        )
        v4Conn.prepare("SELECT body FROM notes WHERE id = 'n-v3'").use { stmt ->
            assertTrue(stmt.step())
            assertEquals("body", stmt.getText(0))
        }
        v4Conn.close()
    }

    @Test
    fun migrationV4ToV5AddsEventCategoryAndAttachment() {
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val v4Conn = helper.createDatabase(4)
        v4Conn.execSQL(
            """
            INSERT INTO events (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, start_at, end_at, tz, all_day, event_type, location, notes, status, details)
            VALUES ('ev-v4', 100, 100, NULL, 'dev', 1, NULL, NULL, 'Existing Event', 2000, NULL, 'Asia/Kolkata', 0, 'personal', 'Hall', 'Details', 'scheduled', '{}')
            """.trimIndent()
        )
        v4Conn.close()

        val v5Conn = helper.runMigrationsAndValidate(
            version = 5,
            migrations = listOf(LifeOsDatabase.MIGRATION_4_5),
        )
        v5Conn.prepare("SELECT title, category, attachment_uri FROM events WHERE id = 'ev-v4'").use { stmt ->
            assertTrue(stmt.step())
            assertEquals("Existing Event", stmt.getText(0))
            assertEquals("personal", stmt.getText(1))
            assertTrue(stmt.isNull(2))
        }
        v5Conn.close()
    }

    @Test
    fun migrationV5ToV6AddsSubChecklistTimersAndEventExtras() {
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val v5Conn = helper.createDatabase(5)
        v5Conn.execSQL(
            """
            INSERT INTO habits (id, created_at, updated_at, deleted_at, device_id, rev, synced_rev, server_seq, title, schedule, target_minutes, active, details)
            VALUES ('h-v5', 100, 100, NULL, 'dev', 1, NULL, NULL, 'Exercise', 'daily', 30, 1, '{}')
            """.trimIndent()
        )
        v5Conn.close()

        val v6Conn = helper.runMigrationsAndValidate(
            version = 6,
            migrations = listOf(LifeOsDatabase.MIGRATION_5_6),
        )
        v6Conn.prepare("SELECT title, timer_remaining_sec, timer_date FROM habits WHERE id = 'h-v5'").use { stmt ->
            assertTrue(stmt.step())
            assertEquals("Exercise", stmt.getText(0))
            assertTrue(stmt.isNull(1))
            assertTrue(stmt.isNull(2))
        }
        v6Conn.close()
    }

    @Test
    fun graphHabitsDiaryAndIntakeWorkTogether() = runTest {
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
            val relationRepo = RoomRelationRepository(db.relationDao(), clock, idGen, deviceId)
            val planRepo = RoomPlanRepository(db.planDao(), clock, idGen, deviceId)
            val diaryRepo = RoomDiaryRepository(db.diaryDao(), db.planDao(), clock, idGen, deviceId)
            val eventRepo = RoomEventRepository(db.eventDao(), clock, idGen, deviceId)
            val intakeRepo = RoomIntakeRepository(db.intakeDao(), eventRepo, relationRepo, clock, idGen, deviceId)

            // Habit & completion toggle (append-only void)
            val habit = planRepo.createHabit("Read 20 min", targetMinutes = 20)
            planRepo.toggleHabitForDate(habit.id, "2026-12-31", minutes = 20)
            assertEquals(1, planRepo.observeTodayCompletions("2026-12-31").first().size)
            planRepo.toggleHabitForDate(habit.id, "2026-12-31")
            assertEquals(0, planRepo.observeTodayCompletions("2026-12-31").first().size)

            // Checklist & item completion
            val list = planRepo.createChecklist("Daily")
            val item = planRepo.addChecklistItem(list.id, "Pack charger")
            planRepo.toggleChecklistItem(item.id, "2026-12-31")
            assertEquals(1, planRepo.observeTodayCompletions("2026-12-31").first().size)

            // Share intake -> proposal -> confirmed event + derived_from relation
            val proposal = intakeRepo.saveSharedIntakeAndProposal(
                sourceApp = "whatsapp",
                rawText = "Hackathon 15/01/2027 at 10:00 AM",
                ocrText = null,
                uris = emptyList(),
                parsedTitle = "Hackathon",
                parsedStartAt = clock.nowEpochMs() + 3_600_000L,
                parsedLocation = "Main Hall",
            )
            val event = intakeRepo.confirmProposalToEvent(
                proposalId = proposal.id,
                title = "Hackathon",
                startAt = clock.nowEpochMs() + 3_600_000L,
                tz = "Asia/Kolkata",
                location = "Main Hall",
            )
            val links = relationRepo.observeRelationsFor("event", event.id).first()
            assertEquals(1, links.size)
            assertEquals("derived_from", links.first().relationType)

            // Link a note to the event and verify 2-hop neighbors
            val note = noteRepo.createNote("Prep slides")
            relationRepo.link("note", note.id, "event", event.id, "links_to")
            val neighbors = relationRepo.neighbors("note", note.id, depth = 2)
            assertTrue(event.id in neighbors)

            // Diary entry + DayView
            diaryRepo.saveDiaryEntry("2026-12-31", "Good pilot day.")
            val day = diaryRepo.observeDayView("2026-12-31", 0L, Long.MAX_VALUE).first()
            assertEquals("Good pilot day.", day.diaryEntry?.body)
            assertEquals(1, day.notes.size)
            assertEquals(1, day.events.size)
            assertEquals(1, day.completions.size)
        } finally {
            db.close()
        }
    }
}
