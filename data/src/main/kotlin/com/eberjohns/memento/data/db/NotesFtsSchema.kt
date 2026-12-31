package com.eberjohns.memento.data.db

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Manages the standalone FTS5 virtual table (holding its own text copy) and
 * its insert/update/delete triggers on [notes].
 * Created both on fresh install (onCreate callback) and during v2 -> v3 migration.
 */
object NotesFtsSchema {

    fun createFts5TableAndTriggers(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE VIRTUAL TABLE IF NOT EXISTS `notes_fts` USING fts5(
                note_id UNINDEXED,
                title,
                body,
                tokenize='unicode61'
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS `notes_fts_ai` AFTER INSERT ON `notes`
            WHEN new.deleted_at IS NULL
            BEGIN
                INSERT INTO notes_fts(note_id, title, body)
                VALUES (new.id, COALESCE(new.title, ''), new.body);
            END
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS `notes_fts_au` AFTER UPDATE ON `notes`
            BEGIN
                DELETE FROM notes_fts WHERE note_id = old.id;
                INSERT INTO notes_fts(note_id, title, body)
                SELECT new.id, COALESCE(new.title, ''), new.body
                WHERE new.deleted_at IS NULL;
            END
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TRIGGER IF NOT EXISTS `notes_fts_ad` AFTER DELETE ON `notes`
            BEGIN
                DELETE FROM notes_fts WHERE note_id = old.id;
            END
            """.trimIndent()
        )
    }

    fun rebuild(connection: SQLiteConnection) {
        connection.execSQL("DELETE FROM notes_fts")
        connection.execSQL(
            """
            INSERT INTO notes_fts(note_id, title, body)
            SELECT id, COALESCE(title, ''), body
            FROM notes
            WHERE deleted_at IS NULL
            """.trimIndent()
        )
    }
}
