package com.eberjohns.memento.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

/**
 * Main local-first Room database for LifeOS.
 * Uses BundledSQLiteDriver so SQLite behavior and FTS5 are consistent across devices.
 */
@Database(
    entities = [AppMetaEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class LifeOsDatabase : RoomDatabase() {
    abstract fun appMetaDao(): AppMetaDao

    companion object {
        const val DATABASE_NAME = "memento.db"

        fun create(context: Context): LifeOsDatabase {
            return Room.databaseBuilder<LifeOsDatabase>(
                context = context.applicationContext,
                name = DATABASE_NAME,
            )
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .build()
        }
    }
}
