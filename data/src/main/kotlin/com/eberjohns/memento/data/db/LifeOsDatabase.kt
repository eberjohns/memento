package com.eberjohns.memento.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import java.io.File

/**
 * Main local-first Room database for Memento.
 * Uses BundledSQLiteDriver so SQLite behavior and FTS5 are consistent across devices.
 */
@Database(
    entities = [AppMetaEntity::class, NoteEntity::class, TagEntity::class, RecordTagEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class LifeOsDatabase : RoomDatabase() {
    abstract fun appMetaDao(): AppMetaDao
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao

    companion object {
        const val DATABASE_NAME = "memento.db"
        const val CURRENT_VERSION = 3

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notes` (
                        `id` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        `device_id` TEXT NOT NULL,
                        `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER,
                        `server_seq` INTEGER,
                        `title` TEXT,
                        `raw_text` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `note_type` TEXT NOT NULL,
                        `capture_method` TEXT NOT NULL,
                        `occurred_at` INTEGER NOT NULL,
                        `pinned` INTEGER NOT NULL,
                        `details` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_notes_deleted_at_pinned_occurred_at` ON `notes` (`deleted_at`, `pinned`, `occurred_at`)"
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_notes_updated_at` ON `notes` (`updated_at`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tags` (
                        `id` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        `device_id` TEXT NOT NULL,
                        `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER,
                        `server_seq` INTEGER,
                        `name` TEXT NOT NULL,
                        `name_normalized` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tags_name_normalized` ON `tags` (`name_normalized`)"
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_tags_deleted_at` ON `tags` (`deleted_at`)"
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `record_tags` (
                        `id` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        `device_id` TEXT NOT NULL,
                        `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER,
                        `server_seq` INTEGER,
                        `record_type` TEXT NOT NULL,
                        `record_id` TEXT NOT NULL,
                        `tag_id` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_record_tags_record_type_record_id_deleted_at` ON `record_tags` (`record_type`, `record_id`, `deleted_at`)"
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_record_tags_tag_id_deleted_at` ON `record_tags` (`tag_id`, `deleted_at`)"
                )
                NotesFtsSchema.createFts5TableAndTriggers(connection)
                NotesFtsSchema.rebuild(connection)
            }
        }

        val FTS5_CALLBACK = object : Callback() {
            override fun onCreate(connection: SQLiteConnection) {
                super.onCreate(connection)
                NotesFtsSchema.createFts5TableAndTriggers(connection)
            }
        }

        fun create(context: Context): LifeOsDatabase {
            val appContext = context.applicationContext
            val dbFile = appContext.getDatabasePath(DATABASE_NAME)
            val backupsDir = File(appContext.filesDir, "backups")
            PreMigrationBackup.backupIfNeeded(
                dbFile = dbFile,
                backupsDir = backupsDir,
                targetVersion = CURRENT_VERSION,
            )

            return Room.databaseBuilder<LifeOsDatabase>(
                context = appContext,
                name = DATABASE_NAME,
            )
                .setDriver(BundledSQLiteDriver())
                .setQueryCoroutineContext(Dispatchers.IO)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(FTS5_CALLBACK)
                .build()
        }
    }
}
