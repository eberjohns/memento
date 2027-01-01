package com.eberjohns.memento.core.model

data class Habit(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val title: String,
    val targetMinutes: Int?,
    val active: Boolean,
    val timerRemainingSec: Int? = null,
    val timerDate: String? = null,
)

data class Checklist(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val title: String,
    val kind: String,
)

data class ChecklistItem(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val checklistId: String,
    val text: String,
    val position: Int,
    val checkedAt: Long?,
    val parentId: String? = null,
    val timerRemainingSec: Int? = null,
    val timerDate: String? = null,
)

data class Completion(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val subjectType: String,
    val subjectId: String,
    val occurrenceDate: String?,
    val completedAt: Long,
    val minutes: Int?,
    val note: String?,
    val voidedAt: Long?,
)
