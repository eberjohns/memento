package com.eberjohns.memento.app.feature.plan

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.app.reminders.ReminderScheduler
import com.eberjohns.memento.core.model.Checklist
import com.eberjohns.memento.core.model.ChecklistItem
import com.eberjohns.memento.core.model.Completion
import com.eberjohns.memento.core.model.Event
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.core.repository.EventRepository
import com.eberjohns.memento.core.repository.IntakeRepository
import com.eberjohns.memento.core.repository.PlanRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PlanUiState(
    val todayDate: String = "",
    val habits: List<Habit> = emptyList(),
    val todayCompletions: List<Completion> = emptyList(),
    val checklists: List<Checklist> = emptyList(),
    val activeChecklistItems: List<ChecklistItem> = emptyList(),
    val events: List<Event> = emptyList(),
    val pendingProposals: List<Proposal> = emptyList(),
    val selectedSubTab: Int = 0, // 0 = Today (Habits & Checklists), 1 = Calendar (Events & Proposals)
)

@OptIn(ExperimentalCoroutinesApi::class)
class PlanViewModel(
    private val context: Context,
    private val planRepository: PlanRepository,
    private val eventRepository: EventRepository,
    private val intakeRepository: IntakeRepository,
) : ViewModel() {

    private val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private val subTabState = MutableStateFlow(0)

    private val firstChecklistItemsFlow = planRepository.observeChecklists().flatMapLatest { lists ->
        val first = lists.firstOrNull()
        if (first == null) flowOf(emptyList()) else planRepository.observeChecklistItems(first.id)
    }

    val uiState: StateFlow<PlanUiState> = combine(
        planRepository.observeActiveHabits(),
        planRepository.observeTodayCompletions(todayDate),
        planRepository.observeChecklists(),
        firstChecklistItemsFlow,
        eventRepository.observeAllEvents(),
        intakeRepository.observePendingProposals(),
        subTabState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        PlanUiState(
            todayDate = todayDate,
            habits = values[0] as List<Habit>,
            todayCompletions = values[1] as List<Completion>,
            checklists = values[2] as List<Checklist>,
            activeChecklistItems = values[3] as List<ChecklistItem>,
            events = values[4] as List<Event>,
            pendingProposals = values[5] as List<Proposal>,
            selectedSubTab = values[6] as Int,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlanUiState(todayDate = todayDate),
    )

    fun onSelectSubTab(tab: Int) {
        subTabState.value = tab
    }

    fun onCreateHabit(title: String, targetMinutes: Int?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            planRepository.createHabit(title = title, targetMinutes = targetMinutes)
        }
    }

    fun onToggleHabit(habit: Habit) {
        viewModelScope.launch {
            planRepository.toggleHabitForDate(habit.id, todayDate, habit.targetMinutes)
        }
    }

    fun onAddDailyChecklistItem(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val currentLists = uiState.value.checklists
            val checklist = currentLists.firstOrNull() ?: planRepository.createChecklist("Daily Checklist", "daily")
            planRepository.addChecklistItem(checklist.id, text)
        }
    }

    fun onToggleChecklistItem(itemId: String) {
        viewModelScope.launch {
            planRepository.toggleChecklistItem(itemId, todayDate)
        }
    }

    fun onCreateEvent(
        title: String,
        startAtMs: Long,
        location: String?,
        reminderMinutesBefore: Int? = 30,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            eventRepository.createEvent(
                title = title,
                startAt = startAtMs,
                tz = TimeZone.getDefault().id,
                location = location,
                reminderMinutesBefore = reminderMinutesBefore,
            )
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onConfirmProposal(proposal: Proposal, title: String, startAtMs: Long, location: String?) {
        viewModelScope.launch {
            intakeRepository.confirmProposalToEvent(
                proposalId = proposal.id,
                title = title,
                startAt = startAtMs,
                tz = TimeZone.getDefault().id,
                location = location,
                reminderMinutesBefore = 30,
            )
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onDismissProposal(proposalId: String) {
        viewModelScope.launch {
            intakeRepository.dismissProposal(proposalId)
        }
    }
}
