package com.eberjohns.memento.core.model

enum class RelationOrigin {
    MANUAL,
    AUTO,
    SUGGESTED_CONFIRMED,
}

data class Relation(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val sourceType: String,
    val sourceId: String,
    val targetType: String,
    val targetId: String,
    val relationType: String,
    val origin: RelationOrigin,
)
