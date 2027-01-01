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
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PlanUiState(
    val todayDate: String = "",
    val last7Dates: List<String> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val todayCompletions: List<Completion> = emptyList(),
    val recentCompletions: List<Completion> = emptyList(),
    val checklists: List<Checklist> = emptyList(),
    val activeChecklistItems: List<ChecklistItem> = emptyList(),
    val events: List<Event> = emptyList(),
    val pendingProposals: List<Proposal> = emptyList(),
    val selectedSubTab: Int = 0, // 0 = Today (Habits & Checklists), 1 = Calendar (Month Grid + Agenda)
    val selectedCalendarDate: String = "",
    val displayedYear: Int = 2026,
    val displayedMonth: Int = 0, // 0-indexed Calendar.MONTH
    val eventSearchQuery: String = "",
    val selectedCategory: String = "all",
    val selectedStatus: String = "all",
)

@OptIn(ExperimentalCoroutinesApi::class)
class PlanViewModel(
    private val context: Context,
    private val planRepository: PlanRepository,
    private val eventRepository: EventRepository,
    private val intakeRepository: IntakeRepository,
) : ViewModel() {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val todayDate = dateFmt.format(Date())
    private val last7Dates: List<String> = (6 downTo 0).map { daysAgo ->
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }.let { dateFmt.format(it.time) }
    }

    private val initialCal = Calendar.getInstance()
    private val subTabState = MutableStateFlow(0)
    private val selectedDateState = MutableStateFlow(todayDate)
    private val displayedYearState = MutableStateFlow(initialCal.get(Calendar.YEAR))
    private val displayedMonthState = MutableStateFlow(initialCal.get(Calendar.MONTH))
    private val eventSearchState = MutableStateFlow("")
    private val selectedCategoryState = MutableStateFlow("all")
    private val selectedStatusState = MutableStateFlow("all")

    private val firstChecklistItemsFlow = planRepository.observeChecklists().flatMapLatest { lists ->
        val first = lists.firstOrNull()
        if (first == null) flowOf(emptyList()) else planRepository.observeChecklistItems(first.id)
    }

    val uiState: StateFlow<PlanUiState> = combine(
        planRepository.observeActiveHabits(),
        planRepository.observeTodayCompletions(todayDate),
        planRepository.observeCompletionsBetween(last7Dates.first(), last7Dates.last()),
        planRepository.observeChecklists(),
        firstChecklistItemsFlow,
        eventRepository.observeAllEvents(),
        intakeRepository.observePendingProposals(),
        subTabState,
        selectedDateState,
        displayedYearState,
        displayedMonthState,
        eventSearchState,
        selectedCategoryState,
        selectedStatusState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        PlanUiState(
            todayDate = todayDate,
            last7Dates = last7Dates,
            habits = values[0] as List<Habit>,
            todayCompletions = values[1] as List<Completion>,
            recentCompletions = values[2] as List<Completion>,
            checklists = values[3] as List<Checklist>,
            activeChecklistItems = values[4] as List<ChecklistItem>,
            events = values[5] as List<Event>,
            pendingProposals = values[6] as List<Proposal>,
            selectedSubTab = values[7] as Int,
            selectedCalendarDate = values[8] as String,
            displayedYear = values[9] as Int,
            displayedMonth = values[10] as Int,
            eventSearchQuery = values[11] as String,
            selectedCategory = values[12] as String,
            selectedStatus = values[13] as String,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PlanUiState(
            todayDate = todayDate,
            last7Dates = last7Dates,
            selectedCalendarDate = todayDate,
            displayedYear = initialCal.get(Calendar.YEAR),
            displayedMonth = initialCal.get(Calendar.MONTH),
        ),
    )

    fun onSelectSubTab(tab: Int) {
        subTabState.value = tab
    }

    fun onSelectCalendarDate(dateStr: String) {
        selectedDateState.value = dateStr
    }

    fun onPreviousMonth() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYearState.value)
            set(Calendar.MONTH, displayedMonthState.value)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -1)
        }
        displayedYearState.value = cal.get(Calendar.YEAR)
        displayedMonthState.value = cal.get(Calendar.MONTH)
    }

    fun onNextMonth() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYearState.value)
            set(Calendar.MONTH, displayedMonthState.value)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, 1)
        }
        displayedYearState.value = cal.get(Calendar.YEAR)
        displayedMonthState.value = cal.get(Calendar.MONTH)
    }

    fun onJumpToTodayCalendar() {
        val cal = Calendar.getInstance()
        displayedYearState.value = cal.get(Calendar.YEAR)
        displayedMonthState.value = cal.get(Calendar.MONTH)
        selectedDateState.value = todayDate
    }

    fun onCreateHabit(title: String, targetMinutes: Int?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            planRepository.createHabit(title = title, targetMinutes = targetMinutes)
        }
    }

    fun onUpdateHabit(habitId: String, title: String, targetMinutes: Int?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            planRepository.updateHabit(habitId, title, targetMinutes)
        }
    }

    fun onDeleteHabit(habitId: String) {
        viewModelScope.launch {
            planRepository.softDeleteHabit(habitId)
        }
    }

    fun onToggleHabit(habit: Habit) {
        viewModelScope.launch {
            planRepository.toggleHabitForDate(habit.id, todayDate, habit.targetMinutes)
        }
    }

    fun onAddDailyChecklistItem(text: String, parentId: String? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val currentLists = uiState.value.checklists
            val checklist = currentLists.firstOrNull() ?: planRepository.createChecklist("Daily Checklist", "daily")
            planRepository.addChecklistItem(checklist.id, text, parentId)
        }
    }

    fun onUpdateChecklistItemText(itemId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            planRepository.updateChecklistItemText(itemId, text)
        }
    }

    fun onDeleteChecklistItem(itemId: String) {
        viewModelScope.launch {
            planRepository.softDeleteChecklistItem(itemId)
        }
    }

    fun onToggleChecklistItem(itemId: String) {
        viewModelScope.launch {
            planRepository.toggleChecklistItem(itemId, todayDate)
        }
    }

    fun onEventSearchChange(query: String) {
        eventSearchState.value = query
    }

    fun onSelectCategory(category: String) {
        selectedCategoryState.value = category
    }

    fun onSelectStatus(status: String) {
        selectedStatusState.value = status
    }

    fun onCreateEvent(
        title: String,
        startAtMs: Long,
        endAtMs: Long? = null,
        location: String?,
        category: String = "personal",
        attachmentUri: String? = null,
        reminderMinutesBefore: Int? = 30,
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            eventRepository.createEvent(
                title = title,
                startAt = startAtMs,
                endAt = endAtMs,
                tz = TimeZone.getDefault().id,
                category = category,
                location = location,
                attachmentUri = attachmentUri,
                reminderMinutesBefore = reminderMinutesBefore,
            )
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onAddEventComment(eventId: String, comment: String) {
        viewModelScope.launch {
            eventRepository.addEventComment(eventId, comment)
        }
    }

    fun onAddEventPhoto(eventId: String, photoPath: String) {
        viewModelScope.launch {
            eventRepository.addEventPhoto(eventId, photoPath)
        }
    }

    fun onUpdateEventStatus(eventId: String, status: String) {
        viewModelScope.launch {
            eventRepository.updateEventStatus(eventId, status)
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onRescheduleEvent(eventId: String, newStartAtMs: Long) {
        viewModelScope.launch {
            eventRepository.rescheduleEvent(eventId, newStartAtMs, reminderMinutesBefore = 30)
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onDeleteEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.softDeleteEvent(eventId)
            ReminderScheduler.scheduleAllPending(context, eventRepository)
        }
    }

    fun onConfirmProposal(
        proposal: Proposal,
        title: String,
        startAtMs: Long,
        location: String?,
        description: String?,
        category: String = proposal.category,
    ) {
        viewModelScope.launch {
            intakeRepository.confirmProposalToEvent(
                proposalId = proposal.id,
                title = title,
                startAt = startAtMs,
                tz = TimeZone.getDefault().id,
                location = location,
                notes = description,
                category = category,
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
