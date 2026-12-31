package com.eberjohns.memento.core.repository

import kotlinx.serialization.Serializable
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class BackupManifest(
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val appVersion: String,
    val createdAt: Long,
    val deviceId: String,
    val counts: Map<String, Int>,
    val sha256: Map<String, String>,
) {
    companion object {
        const val CURRENT_FORMAT_VERSION = 1
    }
}

data class BackupPreview(
    val manifest: BackupManifest,
)

interface BackupRepository {
    suspend fun exportToStream(output: OutputStream, appVersion: String): BackupManifest
    suspend fun previewArchive(input: InputStream): BackupPreview
    suspend fun restoreFromStream(input: InputStream): BackupManifest
}
