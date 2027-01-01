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
    entities = [
        AppMetaEntity::class,
        NoteEntity::class,
        TagEntity::class,
        RecordTagEntity::class,
        RelationEntity::class,
        HabitEntity::class,
        ChecklistEntity::class,
        ChecklistItemEntity::class,
        CompletionEntity::class,
        DiaryEntryEntity::class,
        EventEntity::class,
        ReminderEntity::class,
        IntakeItemEntity::class,
        ProposalEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
abstract class LifeOsDatabase : RoomDatabase() {
    abstract fun appMetaDao(): AppMetaDao
    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao
    abstract fun relationDao(): RelationDao
    abstract fun planDao(): PlanDao
    abstract fun diaryDao(): DiaryDao
    abstract fun eventDao(): EventDao
    abstract fun intakeDao(): IntakeDao

    companion object {
        const val DATABASE_NAME = "memento.db"
        const val CURRENT_VERSION = 6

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

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `relations` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `source_type` TEXT NOT NULL,
                        `source_id` TEXT NOT NULL, `target_type` TEXT NOT NULL, `target_id` TEXT NOT NULL,
                        `relation_type` TEXT NOT NULL, `origin` TEXT NOT NULL, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_relations_source_type_source_id_deleted_at` ON `relations` (`source_type`, `source_id`, `deleted_at`)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_relations_target_type_target_id_deleted_at` ON `relations` (`target_type`, `target_id`, `deleted_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habits` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `title` TEXT NOT NULL,
                        `schedule` TEXT NOT NULL, `target_minutes` INTEGER, `active` INTEGER NOT NULL,
                        `details` TEXT NOT NULL, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_habits_deleted_at_active` ON `habits` (`deleted_at`, `active`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `checklists` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `title` TEXT NOT NULL,
                        `kind` TEXT NOT NULL, `template_id` TEXT, `details` TEXT NOT NULL, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_checklists_deleted_at` ON `checklists` (`deleted_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `checklist_items` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `checklist_id` TEXT NOT NULL,
                        `text` TEXT NOT NULL, `position` INTEGER NOT NULL, `checked_at` INTEGER,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`checklist_id`) REFERENCES `checklists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_checklist_items_checklist_id_deleted_at_position` ON `checklist_items` (`checklist_id`, `deleted_at`, `position`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `completions` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `subject_type` TEXT NOT NULL,
                        `subject_id` TEXT NOT NULL, `occurrence_date` TEXT, `completed_at` INTEGER NOT NULL,
                        `minutes` INTEGER, `progress_pct` INTEGER, `note` TEXT, `voided_at` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_completions_subject_type_subject_id_occurrence_date` ON `completions` (`subject_type`, `subject_id`, `occurrence_date`)")
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_completions_completed_at` ON `completions` (`completed_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `diary_entries` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `entry_date` TEXT NOT NULL,
                        `body` TEXT NOT NULL, `details` TEXT NOT NULL, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_entry_date_deleted_at` ON `diary_entries` (`entry_date`, `deleted_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `events` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `title` TEXT NOT NULL,
                        `start_at` INTEGER NOT NULL, `end_at` INTEGER, `tz` TEXT NOT NULL,
                        `all_day` INTEGER NOT NULL, `event_type` TEXT NOT NULL, `status` TEXT NOT NULL,
                        `location` TEXT, `notes` TEXT, `details` TEXT NOT NULL, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_events_deleted_at_start_at` ON `events` (`deleted_at`, `start_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminders` (
                        `id` TEXT NOT NULL, `subject_type` TEXT NOT NULL, `subject_id` TEXT NOT NULL,
                        `kind` TEXT NOT NULL, `fire_at` INTEGER NOT NULL, `status` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_status_fire_at` ON `reminders` (`status`, `fire_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `intake_items` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `source_app` TEXT,
                        `received_at` INTEGER NOT NULL, `text` TEXT, `uris` TEXT NOT NULL,
                        `status` TEXT NOT NULL, `parsed` TEXT, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_intake_items_status_received_at` ON `intake_items` (`status`, `received_at`)")

                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `proposals` (
                        `id` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER, `device_id` TEXT NOT NULL, `rev` INTEGER NOT NULL,
                        `synced_rev` INTEGER, `server_seq` INTEGER, `target_type` TEXT NOT NULL,
                        `title` TEXT NOT NULL, `start_at` INTEGER, `location` TEXT,
                        `source_text` TEXT, `intake_item_id` TEXT, `status` TEXT NOT NULL,
                        `resulting_record_id` TEXT, PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                connection.execSQL("CREATE INDEX IF NOT EXISTS `index_proposals_status_created_at` ON `proposals` (`status`, `created_at`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `events` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'personal'")
                connection.execSQL("ALTER TABLE `events` ADD COLUMN `attachment_uri` TEXT")
                connection.execSQL("ALTER TABLE `proposals` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'event'")
                connection.execSQL("ALTER TABLE `proposals` ADD COLUMN `attachment_uri` TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `habits` ADD COLUMN `timer_remaining_sec` INTEGER")
                connection.execSQL("ALTER TABLE `habits` ADD COLUMN `timer_date` TEXT")
                connection.execSQL("ALTER TABLE `checklist_items` ADD COLUMN `parent_id` TEXT")
                connection.execSQL("ALTER TABLE `checklist_items` ADD COLUMN `timer_remaining_sec` INTEGER")
                connection.execSQL("ALTER TABLE `checklist_items` ADD COLUMN `timer_date` TEXT")
                connection.execSQL("ALTER TABLE `events` ADD COLUMN `comments` TEXT")
                connection.execSQL("ALTER TABLE `events` ADD COLUMN `extra_photos` TEXT")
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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .addCallback(FTS5_CALLBACK)
                .build()
        }
    }
}
