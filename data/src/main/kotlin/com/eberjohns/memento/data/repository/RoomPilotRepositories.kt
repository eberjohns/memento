package com.eberjohns.memento.data.repository

import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.id.IdGenerator
import com.eberjohns.memento.core.model.Checklist
import com.eberjohns.memento.core.model.ChecklistItem
import com.eberjohns.memento.core.model.Completion
import com.eberjohns.memento.core.model.DayViewData
import com.eberjohns.memento.core.model.DiaryEntry
import com.eberjohns.memento.core.model.Event
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.core.model.Relation
import com.eberjohns.memento.core.model.RelationOrigin
import com.eberjohns.memento.core.model.Reminder
import com.eberjohns.memento.core.repository.DiaryRepository
import com.eberjohns.memento.core.repository.EventRepository
import com.eberjohns.memento.core.repository.IntakeRepository
import com.eberjohns.memento.core.repository.PlanRepository
import com.eberjohns.memento.core.repository.RelationRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.data.db.ChecklistEntity
import com.eberjohns.memento.data.db.ChecklistItemEntity
import com.eberjohns.memento.data.db.CompletionEntity
import com.eberjohns.memento.data.db.DiaryDao
import com.eberjohns.memento.data.db.DiaryEntryEntity
import com.eberjohns.memento.data.db.EventDao
import com.eberjohns.memento.data.db.EventEntity
import com.eberjohns.memento.data.db.HabitEntity
import com.eberjohns.memento.data.db.IntakeDao
import com.eberjohns.memento.data.db.IntakeItemEntity
import com.eberjohns.memento.data.db.PlanDao
import com.eberjohns.memento.data.db.ProposalEntity
import com.eberjohns.memento.data.db.RelationDao
import com.eberjohns.memento.data.db.RelationEntity
import com.eberjohns.memento.data.db.ReminderEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RoomRelationRepository(
    private val dao: RelationDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : RelationRepository {

    override fun observeRelationsFor(recordType: String, recordId: String): Flow<List<Relation>> =
        dao.observeRelationsFor(recordType, recordId).map { list -> list.map { it.toDomain() } }

    override suspend fun link(
        sourceType: String,
        sourceId: String,
        targetType: String,
        targetId: String,
        relationType: String,
        origin: RelationOrigin,
    ): Relation {
        val now = clock.nowEpochMs()
        val entity = RelationEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            sourceType = sourceType,
            sourceId = sourceId,
            targetType = targetType,
            targetId = targetId,
            relationType = relationType,
            origin = origin.name.lowercase(),
        )
        dao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun unlink(relationId: String) {
        val now = clock.nowEpochMs()
        dao.softDelete(
            id = relationId,
            deletedAt = now,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun neighbors(recordType: String, recordId: String, depth: Int): List<String> =
        dao.neighbors(recordId, depth)
}

class RoomPlanRepository(
    private val dao: PlanDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : PlanRepository {

    override fun observeActiveHabits(): Flow<List<Habit>> =
        dao.observeActiveHabits().map { list -> list.map { it.toDomain() } }

    override fun observeTodayCompletions(localDate: String): Flow<List<Completion>> =
        dao.observeCompletionsForDate(localDate).map { list -> list.map { it.toDomain() } }

    override fun observeCompletionsBetween(startDate: String, endDate: String): Flow<List<Completion>> =
        dao.observeCompletionsBetween(startDate, endDate).map { list -> list.map { it.toDomain() } }

    override fun observeChecklists(): Flow<List<Checklist>> =
        dao.observeChecklists().map { list -> list.map { it.toDomain() } }

    override fun observeChecklistItems(checklistId: String): Flow<List<ChecklistItem>> =
        dao.observeChecklistItems(checklistId).map { list -> list.map { it.toDomain() } }

    override suspend fun createHabit(title: String, targetMinutes: Int?): Habit {
        val now = clock.nowEpochMs()
        val entity = HabitEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            title = title.trim(),
            schedule = "{\"type\":\"daily\"}",
            targetMinutes = targetMinutes,
            active = true,
            details = "{\"v\":1}",
        )
        dao.insertHabit(entity)
        return entity.toDomain()
    }

    override suspend fun toggleHabitForDate(habitId: String, localDate: String, minutes: Int?) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val existing = dao.findActiveCompletion("habit", habitId, localDate)
        if (existing != null) {
            dao.voidCompletion(existing.id, voidedAt = now, updatedAt = now, deviceId = deviceId)
        } else {
            dao.insertCompletion(
                CompletionEntity(
                    id = idGenerator.newId(),
                    createdAt = now,
                    updatedAt = now,
                    deletedAt = null,
                    deviceId = deviceId,
                    rev = 1L,
                    syncedRev = null,
                    serverSeq = null,
                    subjectType = "habit",
                    subjectId = habitId,
                    occurrenceDate = localDate,
                    completedAt = now,
                    minutes = minutes,
                    progressPct = 100,
                    note = null,
                    voidedAt = null,
                )
            )
        }
    }

    override suspend fun createChecklist(title: String, kind: String): Checklist {
        val now = clock.nowEpochMs()
        val entity = ChecklistEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            title = title.trim(),
            kind = kind,
            templateId = null,
            details = "{\"v\":1}",
        )
        dao.insertChecklist(entity)
        return entity.toDomain()
    }

    override suspend fun addChecklistItem(checklistId: String, text: String, parentId: String?): ChecklistItem {
        val now = clock.nowEpochMs()
        val pos = dao.maxChecklistPosition(checklistId) + 1
        val entity = ChecklistItemEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            checklistId = checklistId,
            text = text.trim(),
            position = pos,
            checkedAt = null,
            parentId = parentId,
        )
        dao.insertChecklistItem(entity)
        return entity.toDomain()
    }

    override suspend fun updateHabit(habitId: String, title: String, targetMinutes: Int?) {
        val now = clock.nowEpochMs()
        dao.updateHabit(
            id = habitId,
            title = title.trim(),
            targetMinutes = targetMinutes,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun softDeleteHabit(habitId: String) {
        val now = clock.nowEpochMs()
        dao.softDeleteHabit(
            id = habitId,
            deletedAt = now,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun saveHabitTimerRemaining(habitId: String, remainingSec: Int?, localDate: String) {
        val now = clock.nowEpochMs()
        dao.updateHabitTimer(
            id = habitId,
            remainingSec = remainingSec,
            timerDate = if (remainingSec != null) localDate else null,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun saveChecklistTimerRemaining(itemId: String, remainingSec: Int?, localDate: String) {
        val now = clock.nowEpochMs()
        dao.updateChecklistItemTimer(
            id = itemId,
            remainingSec = remainingSec,
            timerDate = if (remainingSec != null) localDate else null,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun updateChecklistItemText(itemId: String, text: String) {
        val now = clock.nowEpochMs()
        dao.updateChecklistItemText(
            id = itemId,
            text = text.trim(),
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun softDeleteChecklistItem(itemId: String) {
        val now = clock.nowEpochMs()
        dao.softDeleteChecklistItem(
            id = itemId,
            deletedAt = now,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun recordTimedCompletion(
        subjectType: String,
        subjectId: String,
        localDate: String,
        minutes: Int,
        note: String?,
    ) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        dao.insertCompletion(
            CompletionEntity(
                id = idGenerator.newId(),
                createdAt = now,
                updatedAt = now,
                deletedAt = null,
                deviceId = deviceId,
                rev = 1L,
                syncedRev = null,
                serverSeq = null,
                subjectType = subjectType,
                subjectId = subjectId,
                occurrenceDate = localDate,
                completedAt = now,
                minutes = minutes,
                progressPct = 100,
                note = note,
                voidedAt = null,
            )
        )
    }

    override suspend fun toggleChecklistItem(itemId: String, localDate: String) {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val item = dao.getChecklistItem(itemId) ?: return
        val nextChecked = if (item.checkedAt == null) now else null
        dao.setChecklistItemChecked(itemId, nextChecked, updatedAt = now, deviceId = deviceId)

        val existing = dao.findActiveCompletion("checklist_item", itemId, localDate)
        if (nextChecked == null && existing != null) {
            dao.voidCompletion(existing.id, voidedAt = now, updatedAt = now, deviceId = deviceId)
        } else if (nextChecked != null && existing == null) {
            dao.insertCompletion(
                CompletionEntity(
                    id = idGenerator.newId(),
                    createdAt = now,
                    updatedAt = now,
                    deletedAt = null,
                    deviceId = deviceId,
                    rev = 1L,
                    syncedRev = null,
                    serverSeq = null,
                    subjectType = "checklist_item",
                    subjectId = itemId,
                    occurrenceDate = localDate,
                    completedAt = now,
                    minutes = null,
                    progressPct = 100,
                    note = item.text,
                    voidedAt = null,
                )
            )
        }

        val parentId = item.parentId
        if (parentId != null) {
            val siblings = dao.getChildChecklistItems(parentId)
            val allChecked = siblings.isNotEmpty() && siblings.all {
                if (it.id == itemId) nextChecked != null else it.checkedAt != null
            }
            val parent = dao.getChecklistItem(parentId)
            if (parent != null && allChecked && parent.checkedAt == null) {
                dao.setChecklistItemChecked(parentId, now, updatedAt = now, deviceId = deviceId)
            } else if (parent != null && !allChecked && parent.checkedAt != null) {
                dao.setChecklistItemChecked(parentId, null, updatedAt = now, deviceId = deviceId)
            }
        }
    }
}

class RoomDiaryRepository(
    private val diaryDao: DiaryDao,
    private val planDao: PlanDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : DiaryRepository {

    override fun observeDayView(localDate: String, dayStartMs: Long, dayEndMs: Long): Flow<DayViewData> {
        return combine(
            diaryDao.observeDiaryEntry(localDate),
            diaryDao.observeNotesInRange(dayStartMs, dayEndMs),
            planDao.observeCompletionsForDate(localDate),
            diaryDao.observeEventsInRange(dayStartMs, dayEndMs),
        ) { diary, notes, completions, events ->
            DayViewData(
                date = localDate,
                diaryEntry = diary?.toDomain(),
                notes = notes.map { it.toDomain() },
                completions = completions.map { it.toDomain() },
                events = events.map { it.toDomain() },
            )
        }
    }

    override suspend fun saveDiaryEntry(localDate: String, body: String): DiaryEntry {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val existing = diaryDao.getDiaryEntry(localDate)
        return if (existing != null) {
            diaryDao.updateDiaryEntry(existing.id, body, updatedAt = now, deviceId = deviceId)
            existing.toDomain().copy(body = body, updatedAt = now, deviceId = deviceId, rev = existing.rev + 1)
        } else {
            val entity = DiaryEntryEntity(
                id = idGenerator.newId(),
                createdAt = now,
                updatedAt = now,
                deletedAt = null,
                deviceId = deviceId,
                rev = 1L,
                syncedRev = null,
                serverSeq = null,
                entryDate = localDate,
                body = body,
                details = "{\"v\":1}",
            )
            diaryDao.insertDiaryEntry(entity)
            entity.toDomain()
        }
    }
}

class RoomEventRepository(
    private val eventDao: EventDao,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : EventRepository {

    override fun observeAllEvents(): Flow<List<Event>> =
        eventDao.observeAllEvents().map { list -> list.map { it.toDomain() } }

    override suspend fun getEventById(id: String): Event? =
        eventDao.getEventById(id)?.toDomain()

    override suspend fun createEvent(
        title: String,
        startAt: Long,
        endAt: Long?,
        tz: String,
        allDay: Boolean,
        eventType: String,
        category: String,
        location: String?,
        notes: String?,
        attachmentUri: String?,
        reminderMinutesBefore: Int?,
    ): Event {
        val now = clock.nowEpochMs()
        val entity = EventEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            title = title.trim(),
            startAt = startAt,
            endAt = endAt,
            tz = tz,
            allDay = allDay,
            eventType = eventType,
            status = "confirmed",
            category = category,
            location = location?.trim()?.ifBlank { null },
            notes = notes?.trim()?.ifBlank { null },
            attachmentUri = attachmentUri,
            details = "{\"v\":1}",
        )
        eventDao.insertEvent(entity)

        if (reminderMinutesBefore != null) {
            val fireAt = startAt - reminderMinutesBefore * 60_000L
            if (fireAt > now) {
                eventDao.insertReminder(
                    ReminderEntity(
                        id = idGenerator.newId(),
                        subjectType = "event",
                        subjectId = entity.id,
                        kind = "custom",
                        fireAt = fireAt,
                        status = "pending",
                    )
                )
            }
        }
        return entity.toDomain()
    }

    override suspend fun updateEventStatus(id: String, status: String) {
        val now = clock.nowEpochMs()
        eventDao.updateStatus(id, status, updatedAt = now, deviceId = deviceIdProvider.getOrCreateDeviceId())
        if (status == "completed" || status == "cancelled") {
            eventDao.cancelRemindersForSubject(id)
        }
    }

    override suspend fun rescheduleEvent(id: String, newStartAt: Long, reminderMinutesBefore: Int?) {
        val now = clock.nowEpochMs()
        eventDao.reschedule(id, newStartAt, updatedAt = now, deviceId = deviceIdProvider.getOrCreateDeviceId())
        eventDao.cancelRemindersForSubject(id)
        if (reminderMinutesBefore != null) {
            val fireAt = newStartAt - reminderMinutesBefore * 60_000L
            if (fireAt > now) {
                eventDao.insertReminder(
                    ReminderEntity(
                        id = idGenerator.newId(),
                        subjectType = "event",
                        subjectId = id,
                        kind = "custom",
                        fireAt = fireAt,
                        status = "pending",
                    )
                )
            }
        }
    }

    override suspend fun softDeleteEvent(id: String) {
        val now = clock.nowEpochMs()
        eventDao.softDelete(id, deletedAt = now, updatedAt = now, deviceId = deviceIdProvider.getOrCreateDeviceId())
        eventDao.cancelRemindersForSubject(id)
    }

    override suspend fun addEventComment(id: String, comment: String) {
        if (comment.isBlank()) return
        val ev = eventDao.getEventById(id) ?: return
        val existing = ev.comments.orEmpty()
        val updated = if (existing.isBlank()) comment.trim() else "$existing\n${comment.trim()}"
        eventDao.updateComments(
            id = id,
            comments = updated,
            updatedAt = clock.nowEpochMs(),
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun addEventPhoto(id: String, photoPath: String) {
        if (photoPath.isBlank()) return
        val ev = eventDao.getEventById(id) ?: return
        val current = ev.extraPhotos?.split("\n")?.filter { it.isNotBlank() }.orEmpty()
        val updated = (current + photoPath).distinct().joinToString("\n")
        eventDao.updateExtraPhotos(
            id = id,
            extraPhotos = updated,
            updatedAt = clock.nowEpochMs(),
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }

    override suspend fun getPendingReminders(): List<Reminder> =
        eventDao.getPendingReminders().map { it.toDomain() }

    override suspend fun markReminderFired(id: String) {
        eventDao.markReminderFired(id)
    }
}

class RoomIntakeRepository(
    private val intakeDao: IntakeDao,
    private val eventRepository: EventRepository,
    private val relationRepository: RelationRepository,
    private val clock: Clock,
    private val idGenerator: IdGenerator,
    private val deviceIdProvider: DeviceIdProvider,
) : IntakeRepository {

    override fun observePendingProposals(): Flow<List<Proposal>> =
        intakeDao.observePendingProposals().map { list -> list.map { it.toDomain() } }

    override suspend fun saveSharedIntakeAndProposal(
        sourceApp: String?,
        rawText: String?,
        ocrText: String?,
        uris: List<String>,
        parsedTitle: String,
        parsedStartAt: Long?,
        parsedLocation: String?,
        category: String,
        attachmentUri: String?,
    ): Proposal {
        val now = clock.nowEpochMs()
        val deviceId = deviceIdProvider.getOrCreateDeviceId()
        val intakeId = idGenerator.newId()
        val combinedText = listOfNotNull(rawText?.trim(), ocrText?.trim())
            .filter { it.isNotBlank() }
            .joinToString("\n\n")
            .ifBlank { null }

        intakeDao.insertIntakeItem(
            IntakeItemEntity(
                id = intakeId,
                createdAt = now,
                updatedAt = now,
                deletedAt = null,
                deviceId = deviceId,
                rev = 1L,
                syncedRev = null,
                serverSeq = null,
                sourceApp = sourceApp,
                receivedAt = now,
                text = combinedText,
                uris = Json.encodeToString(uris),
                status = "parsed",
                parsed = null,
            )
        )

        val proposal = ProposalEntity(
            id = idGenerator.newId(),
            createdAt = now,
            updatedAt = now,
            deletedAt = null,
            deviceId = deviceId,
            rev = 1L,
            syncedRev = null,
            serverSeq = null,
            targetType = "event",
            title = parsedTitle,
            startAt = parsedStartAt,
            location = parsedLocation,
            category = category,
            attachmentUri = attachmentUri,
            sourceText = combinedText,
            intakeItemId = intakeId,
            status = "needs_review",
            resultingRecordId = null,
        )
        intakeDao.insertProposal(proposal)
        return proposal.toDomain()
    }

    override suspend fun confirmProposalToEvent(
        proposalId: String,
        title: String,
        startAt: Long,
        tz: String,
        location: String?,
        notes: String?,
        category: String,
        reminderMinutesBefore: Int?,
    ): Event {
        val proposal = intakeDao.getProposal(proposalId)
        val event = eventRepository.createEvent(
            title = title,
            startAt = startAt,
            tz = tz,
            category = category,
            location = location,
            notes = notes?.takeIf { it.isNotBlank() } ?: proposal?.sourceText,
            attachmentUri = proposal?.attachmentUri,
            reminderMinutesBefore = reminderMinutesBefore,
        )
        val now = clock.nowEpochMs()
        intakeDao.updateProposalStatus(
            id = proposalId,
            status = "confirmed",
            resultingRecordId = event.id,
            updatedAt = now,
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
        if (proposal?.intakeItemId != null) {
            relationRepository.link(
                sourceType = "event",
                sourceId = event.id,
                targetType = "intake_item",
                targetId = proposal.intakeItemId,
                relationType = "derived_from",
                origin = RelationOrigin.AUTO,
            )
        }
        return event
    }

    override suspend fun dismissProposal(proposalId: String) {
        intakeDao.updateProposalStatus(
            id = proposalId,
            status = "dismissed",
            resultingRecordId = null,
            updatedAt = clock.nowEpochMs(),
            deviceId = deviceIdProvider.getOrCreateDeviceId(),
        )
    }
}
