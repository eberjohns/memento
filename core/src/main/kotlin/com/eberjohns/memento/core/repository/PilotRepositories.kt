package com.eberjohns.memento.core.repository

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
import kotlinx.coroutines.flow.Flow

interface RelationRepository {
    fun observeRelationsFor(recordType: String, recordId: String): Flow<List<Relation>>
    suspend fun link(
        sourceType: String,
        sourceId: String,
        targetType: String,
        targetId: String,
        relationType: String,
        origin: RelationOrigin = RelationOrigin.MANUAL,
    ): Relation
    suspend fun unlink(relationId: String)
    suspend fun neighbors(recordType: String, recordId: String, depth: Int = 2): List<String>
}

interface PlanRepository {
    fun observeActiveHabits(): Flow<List<Habit>>
    fun observeTodayCompletions(localDate: String): Flow<List<Completion>>
    fun observeCompletionsBetween(startDate: String, endDate: String): Flow<List<Completion>>
    fun observeChecklists(): Flow<List<Checklist>>
    fun observeChecklistItems(checklistId: String): Flow<List<ChecklistItem>>
    suspend fun createHabit(title: String, targetMinutes: Int? = null): Habit
    suspend fun updateHabit(habitId: String, title: String, targetMinutes: Int?)
    suspend fun softDeleteHabit(habitId: String)
    suspend fun saveHabitTimerRemaining(habitId: String, remainingSec: Int?, localDate: String)
    suspend fun toggleHabitForDate(habitId: String, localDate: String, minutes: Int? = null)
    suspend fun createChecklist(title: String, kind: String = "daily"): Checklist
    suspend fun addChecklistItem(checklistId: String, text: String, parentId: String? = null): ChecklistItem
    suspend fun updateChecklistItemText(itemId: String, text: String)
    suspend fun softDeleteChecklistItem(itemId: String)
    suspend fun saveChecklistTimerRemaining(itemId: String, remainingSec: Int?, localDate: String)
    suspend fun toggleChecklistItem(itemId: String, localDate: String)
    suspend fun recordTimedCompletion(
        subjectType: String,
        subjectId: String,
        localDate: String,
        minutes: Int,
        note: String? = null,
    )
}

interface DiaryRepository {
    fun observeDayView(localDate: String, dayStartMs: Long, dayEndMs: Long): Flow<DayViewData>
    suspend fun saveDiaryEntry(localDate: String, body: String): DiaryEntry
}

interface EventRepository {
    fun observeAllEvents(): Flow<List<Event>>
    suspend fun getEventById(id: String): Event?
    suspend fun createEvent(
        title: String,
        startAt: Long,
        endAt: Long? = null,
        tz: String,
        allDay: Boolean = false,
        eventType: String = "personal",
        category: String = "personal",
        location: String? = null,
        notes: String? = null,
        attachmentUri: String? = null,
        reminderMinutesBefore: Int? = 30,
    ): Event
    suspend fun updateEventStatus(id: String, status: String)
    suspend fun rescheduleEvent(id: String, newStartAt: Long, reminderMinutesBefore: Int? = 30)
    suspend fun addEventComment(id: String, comment: String)
    suspend fun addEventPhoto(id: String, photoPath: String)
    suspend fun softDeleteEvent(id: String)
    suspend fun getPendingReminders(): List<Reminder>
    suspend fun markReminderFired(id: String)
}

interface IntakeRepository {
    fun observePendingProposals(): Flow<List<Proposal>>
    suspend fun saveSharedIntakeAndProposal(
        sourceApp: String?,
        rawText: String?,
        ocrText: String?,
        uris: List<String>,
        parsedTitle: String,
        parsedStartAt: Long?,
        parsedLocation: String?,
        category: String = "event",
        attachmentUri: String? = null,
    ): Proposal
    suspend fun confirmProposalToEvent(
        proposalId: String,
        title: String,
        startAt: Long,
        tz: String,
        location: String?,
        notes: String? = null,
        category: String = "event",
        reminderMinutesBefore: Int? = 30,
    ): Event
    suspend fun dismissProposal(proposalId: String)
}
