package com.eberjohns.memento.app.feature.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PlanRoute(
    modifier: Modifier = Modifier,
    viewModel: PlanViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PlanScreen(
        state = state,
        onSelectSubTab = viewModel::onSelectSubTab,
        onSelectCalendarDate = viewModel::onSelectCalendarDate,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onJumpToToday = viewModel::onJumpToTodayCalendar,
        onCreateHabit = viewModel::onCreateHabit,
        onToggleHabit = viewModel::onToggleHabit,
        onAddChecklistItem = viewModel::onAddDailyChecklistItem,
        onToggleChecklistItem = viewModel::onToggleChecklistItem,
        onCreateEvent = viewModel::onCreateEvent,
        onConfirmProposal = viewModel::onConfirmProposal,
        onDismissProposal = viewModel::onDismissProposal,
        modifier = modifier,
    )
}

@Composable
fun PlanScreen(
    state: PlanUiState,
    onSelectSubTab: (Int) -> Unit,
    onSelectCalendarDate: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onCreateHabit: (String, Int?) -> Unit,
    onToggleHabit: (Habit) -> Unit,
    onAddChecklistItem: (String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onCreateEvent: (String, Long, String?, Int?) -> Unit,
    onConfirmProposal: (Proposal, String, Long, String?) -> Unit,
    onDismissProposal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNewEventDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (state.selectedSubTab == 1) {
                FloatingActionButton(onClick = { showNewEventDialog = true }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Schedule Event")
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(
                selectedTabIndex = state.selectedSubTab,
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                Tab(
                    selected = state.selectedSubTab == 0,
                    onClick = { onSelectSubTab(0) },
                    text = { Text("Today") },
                )
                Tab(
                    selected = state.selectedSubTab == 1,
                    onClick = { onSelectSubTab(1) },
                    text = {
                        val badge = if (state.pendingProposals.isNotEmpty()) {
                            " (${state.pendingProposals.size})"
                        } else ""
                        Text("Calendar$badge")
                    },
                )
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            if (state.selectedSubTab == 0) {
                TodayPlanTab(
                    state = state,
                    onCreateHabit = onCreateHabit,
                    onToggleHabit = onToggleHabit,
                    onAddChecklistItem = onAddChecklistItem,
                    onToggleChecklistItem = onToggleChecklistItem,
                )
            } else {
                CalendarTab(
                    state = state,
                    onSelectDate = onSelectCalendarDate,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onJumpToToday = onJumpToToday,
                    onConfirmProposal = onConfirmProposal,
                    onDismissProposal = onDismissProposal,
                )
            }
        }
    }

    if (showNewEventDialog) {
        NewEventDialog(
            initialDateStr = state.selectedCalendarDate.ifBlank { state.todayDate },
            onDismiss = { showNewEventDialog = false },
            onSave = { title, startMs, location, reminderMins ->
                showNewEventDialog = false
                onCreateEvent(title, startMs, location, reminderMins)
            },
        )
    }
}

@Composable
private fun TodayPlanTab(
    state: PlanUiState,
    onCreateHabit: (String, Int?) -> Unit,
    onToggleHabit: (Habit) -> Unit,
    onAddChecklistItem: (String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var newHabitTitle by remember { mutableStateOf("") }
    var newChecklistItem by remember { mutableStateOf("") }
    val completedHabitIds = remember(state.todayCompletions) {
        state.todayCompletions.filter { it.subjectType == "habit" }.map { it.subjectId }.toSet()
    }
    val habitCompletedDates = remember(state.recentCompletions) {
        state.recentCompletions
            .filter { it.subjectType == "habit" && it.occurrenceDate != null }
            .groupBy { it.subjectId }
            .mapValues { (_, list) -> list.mapNotNull { it.occurrenceDate }.toSet() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "habits_header") {
            val doneCount = state.habits.count { it.id in completedHabitIds }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MementoSectionLabel("Daily Habits")
                if (state.habits.isNotEmpty()) {
                    Text(
                        text = "$doneCount/${state.habits.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item(key = "add_habit") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newHabitTitle,
                    onValueChange = { newHabitTitle = it },
                    label = { Text("New daily habit") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onCreateHabit(newHabitTitle, null)
                        newHabitTitle = ""
                    },
                    enabled = newHabitTitle.isNotBlank(),
                ) {
                    Text("Add")
                }
            }
        }

        if (state.habits.isEmpty()) {
            item(key = "habits_empty") {
                Text(
                    text = "No habits yet. Add a daily routine above.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.habits, key = { it.id }) { habit ->
                val done = habit.id in completedHabitIds
                val datesDone = habitCompletedDates[habit.id].orEmpty()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleHabit(habit)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (done) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.bodyLarge)
                            if (habit.targetMinutes != null) {
                                Text("${habit.targetMinutes} min", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        // Forgiving 7-day momentum dots
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.last7Dates.forEach { d ->
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (d in datesDone) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "checklist_header") {
            Spacer(modifier = Modifier.height(LifeOsSpacing.xs))
            Text("Daily Checklist (one-off tasks)", style = MaterialTheme.typography.titleMedium)
        }

        item(key = "add_checklist_item") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newChecklistItem,
                    onValueChange = { newChecklistItem = it },
                    label = { Text("Add checklist item") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onAddChecklistItem(newChecklistItem)
                        newChecklistItem = ""
                    },
                    enabled = newChecklistItem.isNotBlank(),
                ) {
                    Text("Add")
                }
            }
        }

        if (state.activeChecklistItems.isEmpty()) {
            item(key = "checklist_empty") {
                Text(
                    text = "No checklist items yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.activeChecklistItems, key = { it.id }) { item ->
                val checked = item.checkedAt != null
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleChecklistItem(item.id)
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleChecklistItem(item.id) },
                        )
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (checked) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTab(
    state: PlanUiState,
    onSelectDate: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onConfirmProposal: (Proposal, String, Long, String?) -> Unit,
    onDismissProposal: (String) -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val fullDateFmt = remember { SimpleDateFormat("EEE, MMM d • HH:mm", Locale.US) }
    val monthHeaderFmt = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }

    var showAllUpcoming by remember { mutableStateOf(false) }

    val eventDates = remember(state.events) {
        state.events.map { dateFmt.format(Date(it.startAt)) }.toSet()
    }
    val filteredEvents = remember(state.events, state.selectedCalendarDate, showAllUpcoming) {
        if (showAllUpcoming) {
            state.events
        } else {
            state.events.filter { dateFmt.format(Date(it.startAt)) == state.selectedCalendarDate }
        }
    }

    val monthCal = remember(state.displayedYear, state.displayedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, state.displayedYear)
            set(Calendar.MONTH, state.displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LifeOsSpacing.sm, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        if (state.pendingProposals.isNotEmpty()) {
            item(key = "proposals_header") {
                Text("Shared Event Proposals (${state.pendingProposals.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(state.pendingProposals, key = { it.id }) { proposal ->
                var editTitle by remember(proposal.id) { mutableStateOf(proposal.title) }
                var editLocation by remember(proposal.id) { mutableStateOf(proposal.location ?: "") }
                val startMs = proposal.startAt ?: (System.currentTimeMillis() + 3_600_000L)

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                    ) {
                        Text("Shared Proposal (Needs Review)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = { Text("Event title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = editLocation,
                            onValueChange = { editLocation = it },
                            label = { Text("Location (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Scheduled: ${fullDateFmt.format(Date(startMs))}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            Button(onClick = { onConfirmProposal(proposal, editTitle, startMs, editLocation) }) {
                                Text("Confirm Event")
                            }
                            OutlinedButton(onClick = { onDismissProposal(proposal.id) }) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }

        // Month Grid Card
        item(key = "month_grid") {
            MementoCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = onPreviousMonth) { Text("<") }
                        Text(
                            text = monthHeaderFmt.format(monthCal.time),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs)) {
                            OutlinedButton(onClick = onJumpToToday) { Text("Today") }
                            OutlinedButton(onClick = onNextMonth) { Text(">") }
                        }
                    }

                    // Weekday labels (Sun..Sat)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { dayName ->
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = dayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 1 // 0..6
                    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val totalCells = ((firstDayOfWeek + daysInMonth + 6) / 7) * 7

                    for (weekStart in 0 until totalCells step 7) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (offset in 0 until 7) {
                                val cellIndex = weekStart + offset
                                val dayNum = cellIndex - firstDayOfWeek + 1
                                if (dayNum in 1..daysInMonth) {
                                    val cellCal = (monthCal.clone() as Calendar).apply {
                                        set(Calendar.DAY_OF_MONTH, dayNum)
                                    }
                                    val cellDateStr = dateFmt.format(cellCal.time)
                                    val isToday = cellDateStr == state.todayDate
                                    val isSelected = cellDateStr == state.selectedCalendarDate
                                    val hasEvents = cellDateStr in eventDates

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                showAllUpcoming = false
                                                onSelectDate(cellDateStr)
                                            },
                                        shape = CircleShape,
                                        color = when {
                                            isToday -> MaterialTheme.colorScheme.primary
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        border = if (isSelected && !isToday) {
                                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else null,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isToday -> MaterialTheme.colorScheme.onPrimary
                                                    isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                },
                                            )
                                            if (hasEvents) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isToday) MaterialTheme.colorScheme.onPrimary
                                                            else MaterialTheme.colorScheme.primary
                                                        ),
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Agenda filter header
        item(key = "agenda_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (showAllUpcoming) "All Events (${filteredEvents.size})"
                    else "Agenda: ${state.selectedCalendarDate}",
                    style = MaterialTheme.typography.titleMedium,
                )
                FilterChip(
                    selected = showAllUpcoming,
                    onClick = { showAllUpcoming = !showAllUpcoming },
                    label = { Text("All") },
                )
            }
        }

        if (filteredEvents.isEmpty()) {
            item(key = "events_empty") {
                Text(
                    text = "No events on this date. Tap + to schedule one, or share a poster to Memento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = timeFmt.format(Date(event.startAt)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = LifeOsSpacing.xs, vertical = LifeOsSpacing.xxs),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium)
                            if (showAllUpcoming) {
                                Text(fullDateFmt.format(Date(event.startAt)), style = MaterialTheme.typography.bodySmall)
                            }
                            if (!event.location.isNullOrBlank()) {
                                Text(
                                    text = event.location!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewEventDialog(
    initialDateStr: String,
    onDismiss: () -> Unit,
    onSave: (String, Long, String?, Int?) -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val initialCal = remember(initialDateStr) {
        Calendar.getInstance().apply {
            runCatching { dateFmt.parse(initialDateStr)?.let { time = it } }
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedDateMs by remember { mutableStateOf(initialCal.timeInMillis) }
    var selectedHour by remember { mutableStateOf(10) }
    var selectedMinute by remember { mutableStateOf(0) }
    var reminderMinutes by remember { mutableStateOf<Int?>(30) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(dateFmt.format(Date(selectedDateMs)))
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("%02d:%02d".format(selectedHour, selectedMinute))
                    }
                }
                Text("Reminder before event", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs)) {
                    listOf(
                        null to "None",
                        15 to "15m",
                        30 to "30m",
                        60 to "1h",
                        1440 to "1 day",
                    ).forEach { (mins, label) ->
                        FilterChip(
                            selected = reminderMinutes == mins,
                            onClick = { reminderMinutes = mins },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = selectedDateMs
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onSave(title, cal.timeInMillis, location.ifBlank { null }, reminderMinutes)
                },
                enabled = title.isNotBlank(),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )

    if (showDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { selectedDateMs = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTimePicker) {
        val tpState = rememberTimePickerState(initialHour = selectedHour, initialMinute = selectedMinute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick time") },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = tpState.hour
                    selectedMinute = tpState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}
