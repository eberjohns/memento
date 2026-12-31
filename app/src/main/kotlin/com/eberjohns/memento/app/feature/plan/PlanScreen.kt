package com.eberjohns.memento.app.feature.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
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

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = state.selectedSubTab) {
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
                onNewEventClick = { showNewEventDialog = true },
                onConfirmProposal = onConfirmProposal,
                onDismissProposal = onDismissProposal,
            )
        }
    }

    if (showNewEventDialog) {
        NewEventDialog(
            onDismiss = { showNewEventDialog = false },
            onSave = { title, startMs, location ->
                showNewEventDialog = false
                onCreateEvent(title, startMs, location, 30)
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
    var newHabitTitle by remember { mutableStateOf("") }
    var newChecklistItem by remember { mutableStateOf("") }
    val completedHabitIds = remember(state.todayCompletions) {
        state.todayCompletions.filter { it.subjectType == "habit" }.map { it.subjectId }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "habits_header") {
            Text("Habits (${state.todayDate})", style = MaterialTheme.typography.titleMedium)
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
                    text = "No habits yet. Add one above.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.habits, key = { it.id }) { habit ->
                val done = habit.id in completedHabitIds
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = done, onCheckedChange = { onToggleHabit(habit) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.bodyLarge)
                            if (habit.targetMinutes != null) {
                                Text("${habit.targetMinutes} min", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        item(key = "checklist_header") {
            Spacer(modifier = Modifier.height(LifeOsSpacing.xs))
            Text("Daily Checklist", style = MaterialTheme.typography.titleMedium)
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
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = item.checkedAt != null,
                            onCheckedChange = { onToggleChecklistItem(item.id) },
                        )
                        Text(item.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTab(
    state: PlanUiState,
    onNewEventClick: () -> Unit,
    onConfirmProposal: (Proposal, String, Long, String?) -> Unit,
    onDismissProposal: (String) -> Unit,
) {
    val dateFmt = remember { SimpleDateFormat("EEE, MMM d • HH:mm", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "new_event_btn") {
            Button(onClick = onNewEventClick, modifier = Modifier.fillMaxWidth()) {
                Text("Schedule Event")
            }
        }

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
                        Text("Scheduled: ${dateFmt.format(Date(startMs))}", style = MaterialTheme.typography.bodySmall)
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

        item(key = "events_header") {
            Text("Calendar Events", style = MaterialTheme.typography.titleMedium)
        }

        if (state.events.isEmpty()) {
            item(key = "events_empty") {
                Text(
                    text = "No events scheduled yet. Tap Schedule Event or share a poster to Memento.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.events, key = { it.id }) { event ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs),
                    ) {
                        Text(event.title, style = MaterialTheme.typography.titleMedium)
                        Text(dateFmt.format(Date(event.startAt)), style = MaterialTheme.typography.bodySmall)
                        if (!event.location.isNullOrBlank()) {
                            Text(event.location!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewEventDialog(
    onDismiss: () -> Unit,
    onSave: (String, Long, String?) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var hoursFromNow by remember { mutableStateOf("2") }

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
                OutlinedTextField(
                    value = hoursFromNow,
                    onValueChange = { hoursFromNow = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Hours from now (reminder 30m before)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val hrs = hoursFromNow.toLongOrNull() ?: 2L
                    val startMs = System.currentTimeMillis() + hrs * 3_600_000L
                    onSave(title, startMs, location.ifBlank { null })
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
}
