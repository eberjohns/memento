package com.eberjohns.memento.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.eberjohns.memento.core.model.RecordTag
import com.eberjohns.memento.core.model.Tag

@Entity(
    tableName = "tags",
    indices = [
        Index(value = ["name_normalized"]),
        Index(value = ["deleted_at"]),
    ],
)
data class TagEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long?,
    @ColumnInfo(name = "device_id")
    val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev")
    val syncedRev: Long?,
    @ColumnInfo(name = "server_seq")
    val serverSeq: Long?,
    val name: String,
    @ColumnInfo(name = "name_normalized")
    val nameNormalized: String,
) {
    fun toDomain(): Tag = Tag(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        name = name,
    )
}

@Entity(
    tableName = "record_tags",
    indices = [
        Index(value = ["record_type", "record_id", "deleted_at"]),
        Index(value = ["tag_id", "deleted_at"]),
    ],
)
data class RecordTagEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long?,
    @ColumnInfo(name = "device_id")
    val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev")
    val syncedRev: Long?,
    @ColumnInfo(name = "server_seq")
    val serverSeq: Long?,
    @ColumnInfo(name = "record_type")
    val recordType: String,
    @ColumnInfo(name = "record_id")
    val recordId: String,
    @ColumnInfo(name = "tag_id")
    val tagId: String,
) {
    fun toDomain(): RecordTag = RecordTag(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        recordType = recordType,
        recordId = recordId,
        tagId = tagId,
    )
}
