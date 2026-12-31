package com.eberjohns.memento.app.feature.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
import com.eberjohns.memento.designsystem.component.AppleSegmentedControl
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import com.eberjohns.memento.designsystem.theme.AppleColors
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        AppleLargeTitleHeader(title = "Plan") {
            if (state.selectedSubTab == 1) {
                IconButton(onClick = { showNewEventDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Schedule Event",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        val calLabel = if (state.pendingProposals.isNotEmpty()) {
            "Calendar (${state.pendingProposals.size})"
        } else {
            "Calendar"
        }
        AppleSegmentedControl(
            options = listOf("Today", calLabel),
            selectedIndex = state.selectedSubTab,
            onSelect = onSelectSubTab,
            modifier = Modifier.padding(vertical = 8.dp),
        )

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
    val appleGreen = if (isSystemInDarkTheme()) AppleColors.systemGreenDark else AppleColors.systemGreenLight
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
    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "habits_section") {
            val doneCount = state.habits.count { it.id in completedHabitIds }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MementoSectionLabel("Daily Habits (resets daily)")
                if (state.habits.isNotEmpty()) {
                    Text(
                        text = "$doneCount/${state.habits.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
            }

            MementoCard(contentPadding = false) {
                state.habits.forEach { habit ->
                    val done = habit.id in completedHabitIds
                    val datesDone = habitCompletedDates[habit.id].orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleHabit(habit)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppleCheckCircle(checked = done, activeColor = appleGreen)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.bodyLarge)
                            if (habit.targetMinutes != null) {
                                Text(
                                    text = "${habit.targetMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            state.last7Dates.forEach { d ->
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (d in datesDone) appleGreen
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                )
                            }
                        }
                    }
                    AppleInsetDivider()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = newHabitTitle,
                        onValueChange = { newHabitTitle = it },
                        placeholder = { Text("New habit...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        colors = transparentColors,
                        modifier = Modifier.weight(1f),
                    )
                    if (newHabitTitle.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onCreateHabit(newHabitTitle, null)
                                newHabitTitle = ""
                            },
                        ) { Text("Add") }
                    }
                }
            }
        }

        item(key = "checklist_section") {
            MementoSectionLabel("Daily Checklist (one-off)")
            MementoCard(contentPadding = false) {
                state.activeChecklistItems.forEach { item ->
                    val checked = item.checkedAt != null
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleChecklistItem(item.id)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppleCheckCircle(checked = checked, activeColor = MaterialTheme.colorScheme.primary)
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
                    AppleInsetDivider()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = newChecklistItem,
                        onValueChange = { newChecklistItem = it },
                        placeholder = { Text("New reminder item...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        colors = transparentColors,
                        modifier = Modifier.weight(1f),
                    )
                    if (newChecklistItem.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onAddChecklistItem(newChecklistItem)
                                newChecklistItem = ""
                            },
                        ) { Text("Add") }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleCheckCircle(
    checked: Boolean,
    activeColor: Color,
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (checked) activeColor else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (checked) activeColor else MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Done",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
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
    val appleRed = if (isSystemInDarkTheme()) AppleColors.systemRedDark else AppleColors.systemRedLight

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
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.pendingProposals.isNotEmpty()) {
            item(key = "proposals_section") {
                MementoSectionLabel("Shared Proposals (${state.pendingProposals.size})")
                state.pendingProposals.forEach { proposal ->
                    var editTitle by remember(proposal.id) { mutableStateOf(proposal.title) }
                    var editLocation by remember(proposal.id) { mutableStateOf(proposal.location ?: "") }
                    val startMs = proposal.startAt ?: (System.currentTimeMillis() + 3_600_000L)

                    MementoCard(modifier = Modifier.padding(bottom = 8.dp)) {
                        Text(
                            text = "Shared Event",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            label = { Text("Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = editLocation,
                            onValueChange = { editLocation = it },
                            label = { Text("Location (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fullDateFmt.format(Date(startMs)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onConfirmProposal(proposal, editTitle, startMs, editLocation) }) {
                                Text("Add to Calendar")
                            }
                            TextButton(onClick = { onDismissProposal(proposal.id) }) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }
        }

        // Apple Calendar Month Grid
        item(key = "month_grid") {
            MementoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = monthHeaderFmt.format(monthCal.time),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onPreviousMonth) { Text("‹") }
                        TextButton(onClick = onJumpToToday) { Text("Today") }
                        TextButton(onClick = onNextMonth) { Text("›") }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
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
                Spacer(modifier = Modifier.height(4.dp))

                val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 1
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
                                        isToday -> appleRed
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> Color.Transparent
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
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = when {
                                                isToday -> Color.White
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        if (hasEvents) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isToday) Color.White
                                                        else MaterialTheme.colorScheme.onSurfaceVariant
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

        // Agenda Section
        item(key = "agenda_section") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MementoSectionLabel(
                    if (showAllUpcoming) "All Events (${filteredEvents.size})"
                    else state.selectedCalendarDate
                )
                TextButton(onClick = { showAllUpcoming = !showAllUpcoming }) {
                    Text(if (showAllUpcoming) "Selected Day" else "Show All")
                }
            }

            if (filteredEvents.isEmpty()) {
                MementoCard {
                    Text(
                        text = "No events scheduled. Tap + above or share a poster to Memento.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                MementoCard(contentPadding = false) {
                    filteredEvents.forEachIndexed { idx, event ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(event.title, style = MaterialTheme.typography.titleMedium)
                                if (!event.location.isNullOrBlank()) {
                                    Text(
                                        text = event.location!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = if (showAllUpcoming) fullDateFmt.format(Date(event.startAt))
                                else timeFmt.format(Date(event.startAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (idx < filteredEvents.lastIndex) AppleInsetDivider()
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
        title = { Text("New Event") },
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
                Text("Alert", style = MaterialTheme.typography.labelMedium)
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
                Text("Add")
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
            title = { Text("Time") },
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
