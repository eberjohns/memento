package com.eberjohns.memento.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.eberjohns.memento.core.model.Checklist
import com.eberjohns.memento.core.model.ChecklistItem
import com.eberjohns.memento.core.model.Completion
import com.eberjohns.memento.core.model.DiaryEntry
import com.eberjohns.memento.core.model.Event
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.core.model.Relation
import com.eberjohns.memento.core.model.RelationOrigin
import com.eberjohns.memento.core.model.Reminder

@Entity(
    tableName = "relations",
    indices = [
        Index(value = ["source_type", "source_id", "deleted_at"]),
        Index(value = ["target_type", "target_id", "deleted_at"]),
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
) {
    fun toDomain(): Relation = Relation(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        sourceType = sourceType,
        sourceId = sourceId,
        targetType = targetType,
        targetId = targetId,
        relationType = relationType,
        origin = RelationOrigin.entries.firstOrNull { it.name.equals(origin, ignoreCase = true) }
            ?: RelationOrigin.MANUAL,
    )
}

@Entity(
    tableName = "habits",
    indices = [Index(value = ["deleted_at", "active"])],
)
data class HabitEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    val title: String,
    val schedule: String,
    @ColumnInfo(name = "target_minutes") val targetMinutes: Int?,
    val active: Boolean,
    @ColumnInfo(name = "timer_remaining_sec") val timerRemainingSec: Int? = null,
    @ColumnInfo(name = "timer_date") val timerDate: String? = null,
    val details: String,
) {
    fun toDomain(): Habit = Habit(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        title = title,
        targetMinutes = targetMinutes,
        active = active,
        timerRemainingSec = timerRemainingSec,
        timerDate = timerDate,
    )
}

@Entity(
    tableName = "checklists",
    indices = [Index(value = ["deleted_at"])],
)
data class ChecklistEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    val title: String,
    val kind: String,
    @ColumnInfo(name = "template_id") val templateId: String?,
    val details: String,
) {
    fun toDomain(): Checklist = Checklist(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        title = title,
        kind = kind,
    )
}

@Entity(
    tableName = "checklist_items",
    foreignKeys = [
        ForeignKey(
            entity = ChecklistEntity::class,
            parentColumns = ["id"],
            childColumns = ["checklist_id"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index(value = ["checklist_id", "deleted_at", "position"])],
)
data class ChecklistItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "checklist_id") val checklistId: String,
    val text: String,
    val position: Int,
    @ColumnInfo(name = "checked_at") val checkedAt: Long?,
    @ColumnInfo(name = "parent_id") val parentId: String? = null,
    @ColumnInfo(name = "timer_remaining_sec") val timerRemainingSec: Int? = null,
    @ColumnInfo(name = "timer_date") val timerDate: String? = null,
) {
    fun toDomain(): ChecklistItem = ChecklistItem(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        checklistId = checklistId,
        text = text,
        position = position,
        checkedAt = checkedAt,
        parentId = parentId,
        timerRemainingSec = timerRemainingSec,
        timerDate = timerDate,
    )
}

@Entity(
    tableName = "completions",
    indices = [
        Index(value = ["subject_type", "subject_id", "occurrence_date"]),
        Index(value = ["completed_at"]),
    ],
)
data class CompletionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "subject_type") val subjectType: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "occurrence_date") val occurrenceDate: String?,
    @ColumnInfo(name = "completed_at") val completedAt: Long,
    val minutes: Int?,
    @ColumnInfo(name = "progress_pct") val progressPct: Int?,
    val note: String?,
    @ColumnInfo(name = "voided_at") val voidedAt: Long?,
) {
    fun toDomain(): Completion = Completion(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        subjectType = subjectType,
        subjectId = subjectId,
        occurrenceDate = occurrenceDate,
        completedAt = completedAt,
        minutes = minutes,
        note = note,
        voidedAt = voidedAt,
    )
}

@Entity(
    tableName = "diary_entries",
    indices = [Index(value = ["entry_date", "deleted_at"])],
)
data class DiaryEntryEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "entry_date") val entryDate: String,
    val body: String,
    val details: String,
) {
    fun toDomain(): DiaryEntry = DiaryEntry(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        entryDate = entryDate,
        body = body,
    )
}

@Entity(
    tableName = "events",
    indices = [Index(value = ["deleted_at", "start_at"])],
)
data class EventEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    val title: String,
    @ColumnInfo(name = "start_at") val startAt: Long,
    @ColumnInfo(name = "end_at") val endAt: Long?,
    val tz: String,
    @ColumnInfo(name = "all_day") val allDay: Boolean,
    @ColumnInfo(name = "event_type") val eventType: String,
    val status: String,
    val category: String = "personal",
    val location: String?,
    val notes: String?,
    @ColumnInfo(name = "attachment_uri") val attachmentUri: String? = null,
    val comments: String? = null,
    @ColumnInfo(name = "extra_photos") val extraPhotos: String? = null,
    val details: String,
) {
    fun toDomain(): Event = Event(
        id = id,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt,
        deviceId = deviceId,
        rev = rev,
        syncedRev = syncedRev,
        serverSeq = serverSeq,
        title = title,
        startAt = startAt,
        endAt = endAt,
        tz = tz,
        allDay = allDay,
        eventType = eventType,
        status = status,
        category = category,
        location = location,
        notes = notes,
        attachmentUri = attachmentUri,
        comments = comments,
        extraPhotos = extraPhotos,
    )
}

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["status", "fire_at"])],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "subject_type") val subjectType: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    val kind: String,
    @ColumnInfo(name = "fire_at") val fireAt: Long,
    val status: String,
) {
    fun toDomain(): Reminder = Reminder(
        id = id,
        subjectType = subjectType,
        subjectId = subjectId,
        kind = kind,
        fireAt = fireAt,
        status = status,
    )
}

@Entity(
    tableName = "intake_items",
    indices = [Index(value = ["status", "received_at"])],
)
data class IntakeItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "source_app") val sourceApp: String?,
    @ColumnInfo(name = "received_at") val receivedAt: Long,
    val text: String?,
    val uris: String,
    val status: String,
    val parsed: String?,
)

@Entity(
    tableName = "proposals",
    indices = [Index(value = ["status", "created_at"])],
)
data class ProposalEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
    @ColumnInfo(name = "device_id") val deviceId: String,
    val rev: Long,
    @ColumnInfo(name = "synced_rev") val syncedRev: Long?,
    @ColumnInfo(name = "server_seq") val serverSeq: Long?,
    @ColumnInfo(name = "target_type") val targetType: String,
    val title: String,
    @ColumnInfo(name = "start_at") val startAt: Long?,
    val location: String?,
    val category: String = "event",
    @ColumnInfo(name = "attachment_uri") val attachmentUri: String? = null,
    @ColumnInfo(name = "source_text") val sourceText: String?,
    @ColumnInfo(name = "intake_item_id") val intakeItemId: String?,
    val status: String,
    @ColumnInfo(name = "resulting_record_id") val resultingRecordId: String?,
) {
    fun toDomain(): Proposal = Proposal(
        id = id,
        targetType = targetType,
        title = title,
        startAt = startAt,
        location = location,
        category = category,
        attachmentUri = attachmentUri,
        sourceText = sourceText,
        intakeItemId = intakeItemId,
        status = status,
        resultingRecordId = resultingRecordId,
    )
}
