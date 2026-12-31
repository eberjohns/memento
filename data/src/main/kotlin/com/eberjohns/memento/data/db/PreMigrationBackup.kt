package com.eberjohns.memento.data.db

import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File

/**
 * Creates a verified pre-migration backup only when the database version is about to increase.
 * Uses VACUUM INTO so any uncheckpointed WAL frames are folded into a self-contained copy,
 * then runs PRAGMA integrity_check on the backup copy before allowing migration to proceed.
 */
object PreMigrationBackup {

    fun backupIfNeeded(
        dbFile: File,
        backupsDir: File,
        targetVersion: Int,
        driver: SQLiteDriver = BundledSQLiteDriver(),
        nowEpochMs: Long = System.currentTimeMillis(),
    ): File? {
        if (!dbFile.exists() || dbFile.length() == 0L) return null

        val sourceConn = driver.open(dbFile.absolutePath)
        val currentVersion = try {
            sourceConn.prepare("PRAGMA user_version").use { stmt ->
                if (stmt.step()) stmt.getLong(0).toInt() else 0
            }
        } catch (t: Throwable) {
            sourceConn.close()
            throw t
        }

        if (currentVersion == 0 || currentVersion >= targetVersion) {
            sourceConn.close()
            return null
        }

        backupsDir.mkdirs()
        val backupFile = File(backupsDir, "pre-migration-v${targetVersion}-$nowEpochMs.db")
        if (backupFile.exists()) backupFile.delete()

        try {
            val escapedPath = backupFile.absolutePath.replace("'", "''")
            sourceConn.prepare("VACUUM INTO '$escapedPath'").use { stmt ->
                stmt.step()
            }
        } finally {
            sourceConn.close()
        }

        // Verify the backup copy is intact before allowing any migration to proceed.
        val verifyConn = driver.open(backupFile.absolutePath)
        val integrityResult = try {
            verifyConn.prepare("PRAGMA integrity_check").use { stmt ->
                if (stmt.step()) stmt.getText(0) else ""
            }
        } finally {
            verifyConn.close()
        }

        if (!integrityResult.equals("ok", ignoreCase = true)) {
            backupFile.delete()
            error("Pre-migration backup integrity check failed: $integrityResult")
        }

        // Keep only the 5 newest pre-migration backups.
        backupsDir.listFiles()
            ?.filter { it.isFile && it.name.startsWith("pre-migration-") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(5)
            ?.forEach { it.delete() }

        return backupFile
    }
}
