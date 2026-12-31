package com.eberjohns.memento.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local-only key/value metadata table (schema info, device_id, local settings).
 */
@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey
    val key: String,
    val value: String,
)
