package com.eberjohns.memento.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RelationDao {
    @Query(
        """
        SELECT * FROM relations
        WHERE deleted_at IS NULL
          AND ((source_type = :type AND source_id = :id) OR (target_type = :type AND target_id = :id))
        ORDER BY created_at DESC
        """
    )
    fun observeRelationsFor(type: String, id: String): Flow<List<RelationEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(relation: RelationEntity)

    @Query(
        """
        UPDATE relations
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun softDelete(id: String, deletedAt: Long, updatedAt: Long, deviceId: String)

    @Query(
        """
        WITH RECURSIVE hops(node_id, depth) AS (
            SELECT target_id, 1 FROM relations
            WHERE source_id = :startId AND deleted_at IS NULL
            UNION
            SELECT source_id, 1 FROM relations
            WHERE target_id = :startId AND deleted_at IS NULL
            UNION
            SELECT r.target_id, h.depth + 1
            FROM relations r JOIN hops h ON r.source_id = h.node_id
            WHERE h.depth < :maxDepth AND r.deleted_at IS NULL
            UNION
            SELECT r.source_id, h.depth + 1
            FROM relations r JOIN hops h ON r.target_id = h.node_id
            WHERE h.depth < :maxDepth AND r.deleted_at IS NULL
        )
        SELECT DISTINCT node_id FROM hops WHERE node_id != :startId
        """
    )
    suspend fun neighbors(startId: String, maxDepth: Int): List<String>
}

@Dao
interface PlanDao {
    @Query("SELECT * FROM habits WHERE deleted_at IS NULL AND active = 1 ORDER BY created_at ASC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabit(habit: HabitEntity)

    @Query(
        """
        UPDATE habits
        SET title = :title, target_minutes = :targetMinutes, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateHabit(id: String, title: String, targetMinutes: Int?, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE habits
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun softDeleteHabit(id: String, deletedAt: Long, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE habits
        SET timer_remaining_sec = :remainingSec, timer_date = :timerDate, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateHabitTimer(id: String, remainingSec: Int?, timerDate: String?, updatedAt: Long, deviceId: String)

    @Query("SELECT * FROM checklists WHERE deleted_at IS NULL ORDER BY created_at ASC")
    fun observeChecklists(): Flow<List<ChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertChecklist(checklist: ChecklistEntity)

    @Query("SELECT * FROM checklist_items WHERE checklist_id = :checklistId AND deleted_at IS NULL ORDER BY position ASC, created_at ASC")
    fun observeChecklistItems(checklistId: String): Flow<List<ChecklistItemEntity>>

    @Query("SELECT COALESCE(MAX(position), -1) FROM checklist_items WHERE checklist_id = :checklistId AND deleted_at IS NULL")
    suspend fun maxChecklistPosition(checklistId: String): Int

    @Query("SELECT * FROM checklist_items WHERE id = :id LIMIT 1")
    suspend fun getChecklistItem(id: String): ChecklistItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertChecklistItem(item: ChecklistItemEntity)

    @Query(
        """
        UPDATE checklist_items
        SET checked_at = :checkedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun setChecklistItemChecked(id: String, checkedAt: Long?, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE checklist_items
        SET text = :text, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateChecklistItemText(id: String, text: String, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE checklist_items
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id OR parent_id = :id
        """
    )
    suspend fun softDeleteChecklistItem(id: String, deletedAt: Long, updatedAt: Long, deviceId: String)

    @Query("SELECT * FROM checklist_items WHERE parent_id = :parentId AND deleted_at IS NULL")
    suspend fun getChildChecklistItems(parentId: String): List<ChecklistItemEntity>

    @Query(
        """
        UPDATE checklist_items
        SET timer_remaining_sec = :remainingSec, timer_date = :timerDate, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateChecklistItemTimer(id: String, remainingSec: Int?, timerDate: String?, updatedAt: Long, deviceId: String)

    @Query(
        """
        SELECT * FROM completions
        WHERE deleted_at IS NULL AND voided_at IS NULL AND occurrence_date = :localDate
        ORDER BY completed_at DESC
        """
    )
    fun observeCompletionsForDate(localDate: String): Flow<List<CompletionEntity>>

    @Query(
        """
        SELECT * FROM completions
        WHERE deleted_at IS NULL AND voided_at IS NULL
          AND occurrence_date >= :startDate AND occurrence_date <= :endDate
        ORDER BY completed_at DESC
        """
    )
    fun observeCompletionsBetween(startDate: String, endDate: String): Flow<List<CompletionEntity>>

    @Query(
        """
        SELECT * FROM completions
        WHERE subject_type = :subjectType AND subject_id = :subjectId AND occurrence_date = :localDate
          AND deleted_at IS NULL AND voided_at IS NULL
        LIMIT 1
        """
    )
    suspend fun findActiveCompletion(subjectType: String, subjectId: String, localDate: String): CompletionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompletion(completion: CompletionEntity)

    @Query(
        """
        UPDATE completions
        SET voided_at = :voidedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun voidCompletion(id: String, voidedAt: Long, updatedAt: Long, deviceId: String)
}

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entries WHERE entry_date = :localDate AND deleted_at IS NULL LIMIT 1")
    fun observeDiaryEntry(localDate: String): Flow<DiaryEntryEntity?>

    @Query("SELECT * FROM diary_entries WHERE entry_date = :localDate AND deleted_at IS NULL LIMIT 1")
    suspend fun getDiaryEntry(localDate: String): DiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDiaryEntry(entry: DiaryEntryEntity)

    @Query(
        """
        UPDATE diary_entries
        SET body = :body, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateDiaryEntry(id: String, body: String, updatedAt: Long, deviceId: String)

    @Query(
        """
        SELECT * FROM notes
        WHERE deleted_at IS NULL AND occurred_at >= :startMs AND occurred_at < :endMs
        ORDER BY occurred_at DESC
        """
    )
    fun observeNotesInRange(startMs: Long, endMs: Long): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM events
        WHERE deleted_at IS NULL AND start_at >= :startMs AND start_at < :endMs
        ORDER BY start_at ASC
        """
    )
    fun observeEventsInRange(startMs: Long, endMs: Long): Flow<List<EventEntity>>
}

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE deleted_at IS NULL ORDER BY start_at ASC")
    fun observeAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id AND deleted_at IS NULL LIMIT 1")
    suspend fun getEventById(id: String): EventEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvent(event: EventEntity)

    @Query(
        """
        UPDATE events
        SET status = :status, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateStatus(id: String, status: String, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE events
        SET start_at = :startAt, status = 'confirmed', updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun reschedule(id: String, startAt: Long, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE events
        SET deleted_at = :deletedAt, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun softDelete(id: String, deletedAt: Long, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE events
        SET comments = :comments, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateComments(id: String, comments: String?, updatedAt: Long, deviceId: String)

    @Query(
        """
        UPDATE events
        SET extra_photos = :extraPhotos, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateExtraPhotos(id: String, extraPhotos: String?, updatedAt: Long, deviceId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders WHERE status = 'pending' ORDER BY fire_at ASC")
    suspend fun getPendingReminders(): List<ReminderEntity>

    @Query("UPDATE reminders SET status = 'cancelled' WHERE subject_id = :subjectId AND status = 'pending'")
    suspend fun cancelRemindersForSubject(subjectId: String)

    @Query("UPDATE reminders SET status = 'fired' WHERE id = :id")
    suspend fun markReminderFired(id: String)
}

@Dao
interface IntakeDao {
    @Query("SELECT * FROM proposals WHERE deleted_at IS NULL AND status = 'needs_review' ORDER BY created_at DESC")
    fun observePendingProposals(): Flow<List<ProposalEntity>>

    @Query("SELECT * FROM proposals WHERE id = :id LIMIT 1")
    suspend fun getProposal(id: String): ProposalEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertIntakeItem(item: IntakeItemEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProposal(proposal: ProposalEntity)

    @Query(
        """
        UPDATE proposals
        SET status = :status, resulting_record_id = :resultingRecordId, updated_at = :updatedAt, device_id = :deviceId, rev = rev + 1
        WHERE id = :id
        """
    )
    suspend fun updateProposalStatus(
        id: String,
        status: String,
        resultingRecordId: String?,
        updatedAt: Long,
        deviceId: String,
    )
}
