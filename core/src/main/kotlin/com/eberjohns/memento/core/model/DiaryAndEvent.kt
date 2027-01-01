package com.eberjohns.memento.core.model

data class DiaryEntry(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val entryDate: String,
    val body: String,
)

data class Event(
    val id: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val deviceId: String,
    val rev: Long,
    val syncedRev: Long?,
    val serverSeq: Long?,
    val title: String,
    val startAt: Long,
    val endAt: Long?,
    val tz: String,
    val allDay: Boolean,
    val eventType: String,
    val status: String,
    val category: String = "personal",
    val location: String?,
    val notes: String?,
    val attachmentUri: String? = null,
    val comments: String? = null,
    val extraPhotos: String? = null,
)

data class Reminder(
    val id: String,
    val subjectType: String,
    val subjectId: String,
    val kind: String,
    val fireAt: Long,
    val status: String,
)

data class Proposal(
    val id: String,
    val targetType: String,
    val title: String,
    val startAt: Long?,
    val location: String?,
    val category: String = "event",
    val attachmentUri: String? = null,
    val sourceText: String?,
    val intakeItemId: String?,
    val status: String,
    val resultingRecordId: String?,
)

data class DayViewData(
    val date: String,
    val diaryEntry: DiaryEntry?,
    val notes: List<Note>,
    val completions: List<Completion>,
    val events: List<Event>,
)
