package com.lifeos.spike.s01

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import java.io.File

@Database(
    entities = [NoteEntity::class, NoteFts4Entity::class, RelationEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class SpikeDatabase : RoomDatabase() {
    abstract fun spikeDao(): SpikeDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE notes ADD COLUMN priority INTEGER")
            }
        }
    }
}

class NoteRepository(private val dao: SpikeDao) {
    suspend fun create(note: NoteEntity) {
        dao.insertNote(note)
    }

    suspend fun editBody(id: String, newBody: String, nowMs: Long) {
        dao.updateBody(id = id, body = newBody, updatedAt = nowMs)
    }

    suspend fun get(id: String): NoteEntity? = dao.getNote(id)
}

object PreMigrationBackup {
    fun backupIfNeeded(dbFile: File, backupsDir: File, targetVersion: Int): File? {
        if (!dbFile.exists()) return null
        backupsDir.mkdirs()
        val backupFile = File(backupsDir, "pre-migration-v${targetVersion}-${System.currentTimeMillis()}.db")
        dbFile.copyTo(backupFile, overwrite = true)
        val allBackups = backupsDir.listFiles()?.sortedByDescending { it.lastModified() }.orEmpty()
        allBackups.drop(5).forEach { it.delete() }
        return backupFile
    }
}
