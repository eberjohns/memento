package com.eberjohns.memento.app.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.timer.FocusTimerManager
import com.eberjohns.memento.app.ui.MementoMarkdownText
import com.eberjohns.memento.core.model.ChecklistItem
import com.eberjohns.memento.core.model.Habit
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import com.eberjohns.memento.designsystem.theme.AppleColors
import org.koin.androidx.compose.koinViewModel

private const val SUB_PREFIX = "↳ "

@Composable
fun HabitsRoute(
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    viewModel: PlanViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HabitsScreen(
        state = state,
        onCreateHabit = viewModel::onCreateHabit,
        onToggleHabit = viewModel::onToggleHabit,
        onAddChecklistItem = viewModel::onAddDailyChecklistItem,
        onUpdateChecklistItemText = viewModel::onUpdateChecklistItemText,
        onDeleteChecklistItem = viewModel::onDeleteChecklistItem,
        onToggleChecklistItem = viewModel::onToggleChecklistItem,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
fun HabitsScreen(
    state: PlanUiState,
    onCreateHabit: (String, Int?) -> Unit,
    onToggleHabit: (Habit) -> Unit,
    onAddChecklistItem: (String) -> Unit,
    onUpdateChecklistItemText: (String, String) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val appleGreen = if (isSystemInDarkTheme()) AppleColors.systemGreenDark else AppleColors.systemGreenLight
    val timerState by FocusTimerManager.state.collectAsStateWithLifecycle()

    var newHabitTitle by remember { mutableStateOf("") }
    var newHabitMinutes by remember { mutableStateOf<Int?>(30) }
    var newChecklistItem by remember { mutableStateOf("") }
    var addAsSubItem by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ChecklistItem?>(null) }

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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "large_title") {
            AppleLargeTitleHeader(title = "Habits") {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }

        if (timerState.isRunning || timerState.isAlarmRinging) {
            item(key = "active_timer") {
                MementoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (timerState.isAlarmRinging) "Timer Complete" else "Active Timer",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (timerState.isAlarmRinging) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            )
                            Text(timerState.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "%02d:%02d remaining".format(
                                    timerState.remainingSeconds / 60,
                                    timerState.remainingSeconds % 60,
                                ),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Button(
                            onClick = { FocusTimerManager.stopAndLog(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                            ),
                        ) {
                            Text(if (timerState.isAlarmRinging) "Stop Alarm" else "Stop & Log")
                        }
                    }
                }
            }
        }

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
                    val mins = habit.targetMinutes ?: 30
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleHabit(habit)
                            }
                            .padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppleCheckCircle(checked = done, activeColor = appleGreen)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(habit.title, style = MaterialTheme.typography.bodyLarge)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                if (habit.targetMinutes != null) {
                                    Text(
                                        text = "${habit.targetMinutes}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    state.last7Dates.forEach { d ->
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (d in datesDone) appleGreen
                                                    else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                        TextButton(
                            onClick = {
                                FocusTimerManager.start(
                                    context = context,
                                    subjectType = "habit",
                                    subjectId = habit.id,
                                    title = habit.title,
                                    minutes = mins,
                                )
                            },
                        ) {
                            Text("▶ ${mins}m")
                        }
                    }
                    AppleInsetDivider()
                }
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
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
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newHabitTitle.isNotBlank()) {
                                        onCreateHabit(newHabitTitle, newHabitMinutes)
                                        newHabitTitle = ""
                                    }
                                },
                            ),
                            colors = transparentColors,
                            modifier = Modifier.weight(1f),
                        )
                        if (newHabitTitle.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    onCreateHabit(newHabitTitle, newHabitMinutes)
                                    newHabitTitle = ""
                                },
                            ) { Text("Add") }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(null to "No timer", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (m, label) ->
                            FilterChip(
                                selected = newHabitMinutes == m,
                                onClick = { newHabitMinutes = m },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }
        }

        item(key = "checklist_section") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MementoSectionLabel("Daily Checklist (one-off)")
                TextButton(onClick = { addAsSubItem = !addAsSubItem }) {
                    Text(if (addAsSubItem) "Adding: Sub-item" else "Adding: Item")
                }
            }
            MementoCard(contentPadding = false) {
                state.activeChecklistItems.forEach { item ->
                    val checked = item.checkedAt != null
                    val isSub = item.text.startsWith(SUB_PREFIX)
                    val displayText = if (isSub) item.text.removePrefix(SUB_PREFIX) else item.text
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleChecklistItem(item.id)
                            }
                            .padding(
                                start = if (isSub) 36.dp else 16.dp,
                                top = 10.dp,
                                bottom = 10.dp,
                                end = 4.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppleCheckCircle(
                            checked = checked,
                            activeColor = MaterialTheme.colorScheme.primary,
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (checked) {
                                Text(
                                    text = displayText,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = TextDecoration.LineThrough,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                MementoMarkdownText(text = displayText)
                            }
                        }
                        IconButton(onClick = { editingItem = item }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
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
                        value = newChecklistItem,
                        onValueChange = { newChecklistItem = it },
                        placeholder = {
                            Text(
                                if (addAsSubItem) "New sub-checklist item..." else "New checklist item...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newChecklistItem.isNotBlank()) {
                                    val textToSave = if (addAsSubItem) "$SUB_PREFIX$newChecklistItem" else newChecklistItem
                                    onAddChecklistItem(textToSave)
                                    newChecklistItem = ""
                                }
                            },
                        ),
                        colors = transparentColors,
                        modifier = Modifier.weight(1f),
                    )
                    if (newChecklistItem.isNotBlank()) {
                        TextButton(
                            onClick = {
                                val textToSave = if (addAsSubItem) "$SUB_PREFIX$newChecklistItem" else newChecklistItem
                                onAddChecklistItem(textToSave)
                                newChecklistItem = ""
                            },
                        ) { Text("Add") }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        val isSub = item.text.startsWith(SUB_PREFIX)
        var editText by remember(item.id) {
            mutableStateOf(if (isSub) item.text.removePrefix(SUB_PREFIX) else item.text)
        }
        var editIsSub by remember(item.id) { mutableStateOf(isSub) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit Checklist Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("Item (Markdown & links supported)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FilterChip(
                        selected = editIsSub,
                        onClick = { editIsSub = !editIsSub },
                        label = { Text("Sub-item (indented)") },
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Start Timer", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(15, 30, 45).forEach { mins ->
                            OutlinedButton(
                                onClick = {
                                    editingItem = null
                                    FocusTimerManager.start(
                                        context = context,
                                        subjectType = "checklist_item",
                                        subjectId = item.id,
                                        title = editText,
                                        minutes = mins,
                                    )
                                },
                            ) { Text("${mins}m") }
                        }
                    }
                    TextButton(
                        onClick = {
                            editingItem = null
                            onDeleteChecklistItem(item.id)
                        },
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editText.isNotBlank(),
                    onClick = {
                        val final = if (editIsSub) "$SUB_PREFIX${editText.trim()}" else editText.trim()
                        onUpdateChecklistItemText(item.id, final)
                        editingItem = null
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            },
        )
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
