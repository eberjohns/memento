package com.eberjohns.memento.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.eberjohns.memento.core.id.UuidV7Generator
import com.eberjohns.memento.core.time.SystemClock
import com.eberjohns.memento.data.db.LifeOsDatabase
import com.eberjohns.memento.data.db.NoteEntity
import com.eberjohns.memento.data.device.RoomDeviceIdProvider
import com.eberjohns.memento.data.repository.RoomSearchAndTagRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.ceil

@RunWith(AndroidJUnit4::class)
class SearchBenchmarkTest {

    @Test
    fun benchmark10kNotesOrderByRankAndQueryPlan() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = context.getDatabasePath("f02-benchmark.db")
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val db = Room.databaseBuilder<LifeOsDatabase>(context, dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .addCallback(LifeOsDatabase.FTS5_CALLBACK)
            .build()

        try {
            val clock = SystemClock()
            val idGen = UuidV7Generator(clock)
            val deviceId = RoomDeviceIdProvider(db.appMetaDao(), idGen)
            val searchRepo = RoomSearchAndTagRepository(db, db.tagDao(), clock, idGen, deviceId)
            val vocab = listOf(
                "hackathon", "poco", "train", "guitar", "kotlin", "room", "sqlite",
                "poster", "college", "camera", "deadline", "certificate", "budget", "meeting"
            )

            // Seed 10,000 notes directly through DAO inside a transaction-like chunked loop
            val noteDao = db.noteDao()
            for (i in 0 until 10_000) {
                val w1 = vocab[i % vocab.size]
                val w2 = vocab[(i * 7) % vocab.size]
                val body = "Note $i about $w1 and $w2. " + "Synthetic benchmark text. ".repeat(4)
                noteDao.insert(
                    NoteEntity(
                        id = "bench-${i.toString().padStart(5, '0')}",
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
                        noteType = "generic",
                        captureMethod = "typed",
                        occurredAt = 1_700_000_000_000L + i,
                        pinned = false,
                        details = "{\"v\":1}",
                    )
                )
            }

            val plan = searchRepo.explainSearchPlan("hackathon")
            val times = mutableListOf<Double>()
            for (i in 0 until 30) {
                val q = if (i % 2 == 0) vocab[i % vocab.size] else "\"${vocab[i % vocab.size]} and\""
                val t0 = System.nanoTime()
                val res = searchRepo.searchNotes(q)
                times += (System.nanoTime() - t0) / 1_000_000.0
                assertTrue("Expected matches for $q", res.isNotEmpty())
                assertTrue("Deleted notes leaked into search", res.none { it.note.deletedAt != null })
            }

            val sorted = times.sorted()
            val p95 = sorted[(ceil(0.95 * sorted.size).toInt() - 1).coerceIn(0, sorted.lastIndex)]
            Log.i("F02_BENCHMARK", "10k FTS5 ORDER BY rank p95 = %.2f ms | plan = %s".format(p95, plan.joinToString(" ; ")))
            assertTrue("Search p95 ($p95 ms) exceeded 200 ms", p95 < 200.0)
        } finally {
            db.close()
        }
    }
}
