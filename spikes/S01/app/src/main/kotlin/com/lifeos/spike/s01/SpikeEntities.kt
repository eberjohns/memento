package com.lifeos.spike.s01

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["deleted_at", "updated_at"]),
    ],
)
data class NoteEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    val title: String?,
    @ColumnInfo(name = "raw_text") val rawText: String,
    val body: String,
    val priority: Int? = null,
)

@Fts4(contentEntity = NoteEntity::class)
@Entity(tableName = "notes_fts4")
data class NoteFts4Entity(
    val title: String?,
    val body: String,
)

@Entity(
    tableName = "relations",
    indices = [
        Index(value = ["source_id", "deleted_at"]),
        Index(value = ["target_id", "deleted_at"]),
    ],
)
data class RelationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "source_type") val sourceType: String,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "relation_type") val relationType: String,
    val origin: String,
)
