package com.eberjohns.memento.app.feature.plan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.text.input.KeyboardType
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

@Composable
fun HabitsRoute(
    modifier: Modifier = Modifier,
    viewModel: PlanViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HabitsScreen(
        state = state,
        onCreateHabit = viewModel::onCreateHabit,
        onUpdateHabit = viewModel::onUpdateHabit,
        onDeleteHabit = viewModel::onDeleteHabit,
        onToggleHabit = viewModel::onToggleHabit,
        onAddChecklistItem = viewModel::onAddDailyChecklistItem,
        onUpdateChecklistItemText = viewModel::onUpdateChecklistItemText,
        onDeleteChecklistItem = viewModel::onDeleteChecklistItem,
        onToggleChecklistItem = viewModel::onToggleChecklistItem,
        modifier = modifier,
    )
}

@Composable
fun HabitsScreen(
    state: PlanUiState,
    onCreateHabit: (String, Int?) -> Unit,
    onUpdateHabit: (String, String, Int?) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onToggleHabit: (Habit) -> Unit,
    onAddChecklistItem: (String, String?) -> Unit,
    onUpdateChecklistItemText: (String, String) -> Unit,
    onDeleteChecklistItem: (String) -> Unit,
    onToggleChecklistItem: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val appleGreen = if (isSystemInDarkTheme()) AppleColors.systemGreenDark else AppleColors.systemGreenLight
    val timerState by FocusTimerManager.state.collectAsStateWithLifecycle()

    var newHabitTitle by remember { mutableStateOf("") }
    var newHabitMinutesText by remember { mutableStateOf("") }
    var newChecklistItem by remember { mutableStateOf("") }
    var activeSubParentId by remember { mutableStateOf<String?>(null) }
    var newSubItemDraft by remember { mutableStateOf("") }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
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
    val topLevelItems = remember(state.activeChecklistItems) {
        state.activeChecklistItems.filter { it.parentId == null }
    }
    val childrenByParent = remember(state.activeChecklistItems) {
        state.activeChecklistItems.filter { it.parentId != null }.groupBy { it.parentId!! }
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
            AppleLargeTitleHeader(title = "Habits")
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
                MementoSectionLabel("Daily Habits (swipe left to delete)")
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
                    val remainingToday = if (habit.timerDate == state.todayDate) habit.timerRemainingSec else null
                    val defaultMins = habit.targetMinutes ?: 30

                    SwipeDeleteContainer(
                        itemKey = habit.id,
                        onDelete = { onDeleteHabit(habit.id) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleHabit(habit)
                                }
                                .padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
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
                            if (habit.targetMinutes != null || remainingToday != null) {
                                TextButton(
                                    onClick = {
                                        FocusTimerManager.start(
                                            context = context,
                                            subjectType = "habit",
                                            subjectId = habit.id,
                                            title = habit.title,
                                            minutes = defaultMins,
                                            initialRemainingSec = remainingToday,
                                        )
                                    },
                                ) {
                                    val label = if (remainingToday != null && remainingToday > 0) {
                                        "▶ %d:%02d".format(remainingToday / 60, remainingToday % 60)
                                    } else {
                                        "▶ ${defaultMins}m"
                                    }
                                    Text(label)
                                }
                            }
                            IconButton(onClick = { editingHabit = habit }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit habit",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newHabitTitle.isNotBlank()) {
                                    onCreateHabit(newHabitTitle, newHabitMinutesText.toIntOrNull())
                                    newHabitTitle = ""
                                    newHabitMinutesText = ""
                                }
                            },
                        ),
                        colors = transparentColors,
                        modifier = Modifier.weight(1f),
                    )
                    TextField(
                        value = newHabitMinutesText,
                        onValueChange = { newHabitMinutesText = it.filter { c -> c.isDigit() }.take(3) },
                        placeholder = { Text("min", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = transparentColors,
                        modifier = Modifier.width(68.dp),
                    )
                    if (newHabitTitle.isNotBlank()) {
                        TextButton(
                            onClick = {
                                onCreateHabit(newHabitTitle, newHabitMinutesText.toIntOrNull())
                                newHabitTitle = ""
                                newHabitMinutesText = ""
                            },
                        ) { Text("Add") }
                    }
                }
            }
        }

        item(key = "checklist_section") {
            MementoSectionLabel("Daily Checklist (swipe left to delete)")
            MementoCard(contentPadding = false) {
                topLevelItems.forEach { parentItem ->
                    ChecklistItemRow(
                        item = parentItem,
                        isSubItem = false,
                        todayDate = state.todayDate,
                        onToggle = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleChecklistItem(parentItem.id)
                        },
                        onAddSubItem = {
                            activeSubParentId = if (activeSubParentId == parentItem.id) null else parentItem.id
                            newSubItemDraft = ""
                        },
                        onEdit = { editingItem = parentItem },
                        onDelete = { onDeleteChecklistItem(parentItem.id) },
                        onStartTimer = { mins, rem ->
                            FocusTimerManager.start(
                                context = context,
                                subjectType = "checklist_item",
                                subjectId = parentItem.id,
                                title = parentItem.text,
                                minutes = mins,
                                initialRemainingSec = rem,
                            )
                        },
                    )
                    AppleInsetDivider()
                    childrenByParent[parentItem.id].orEmpty().forEach { sub ->
                        ChecklistItemRow(
                            item = sub,
                            isSubItem = true,
                            todayDate = state.todayDate,
                            onToggle = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleChecklistItem(sub.id)
                            },
                            onAddSubItem = null,
                            onEdit = { editingItem = sub },
                            onDelete = { onDeleteChecklistItem(sub.id) },
                            onStartTimer = { mins, rem ->
                                FocusTimerManager.start(
                                    context = context,
                                    subjectType = "checklist_item",
                                    subjectId = sub.id,
                                    title = sub.text,
                                    minutes = mins,
                                    initialRemainingSec = rem,
                                )
                            },
                        )
                        AppleInsetDivider()
                    }
                    if (activeSubParentId == parentItem.id) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 36.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextField(
                                value = newSubItemDraft,
                                onValueChange = { newSubItemDraft = it },
                                placeholder = { Text("New sub-item...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (newSubItemDraft.isNotBlank()) {
                                            onAddChecklistItem(newSubItemDraft, parentItem.id)
                                            newSubItemDraft = ""
                                        }
                                    },
                                ),
                                colors = transparentColors,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    if (newSubItemDraft.isNotBlank()) {
                                        onAddChecklistItem(newSubItemDraft, parentItem.id)
                                        newSubItemDraft = ""
                                    } else {
                                        activeSubParentId = null
                                    }
                                },
                            ) {
                                Text(if (newSubItemDraft.isNotBlank()) "Add" else "Done")
                            }
                        }
                        AppleInsetDivider()
                    }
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
                                "New checklist item...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newChecklistItem.isNotBlank()) {
                                    onAddChecklistItem(newChecklistItem, null)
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
                                onAddChecklistItem(newChecklistItem, null)
                                newChecklistItem = ""
                            },
                        ) { Text("Add") }
                    }
                }
            }
        }
    }

    editingHabit?.let { habit ->
        var editTitle by remember(habit.id) { mutableStateOf(habit.title) }
        var editMins by remember(habit.id) { mutableStateOf(habit.targetMinutes?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { editingHabit = null },
            title = { Text("Edit Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Habit title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editMins,
                        onValueChange = { editMins = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Timer minutes (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(
                        onClick = {
                            editingHabit = null
                            onDeleteHabit(habit.id)
                        },
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete Habit", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editTitle.isNotBlank(),
                    onClick = {
                        onUpdateHabit(habit.id, editTitle, editMins.toIntOrNull())
                        editingHabit = null
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingHabit = null }) { Text("Cancel") }
            },
        )
    }

    editingItem?.let { item ->
        var editText by remember(item.id) { mutableStateOf(item.text) }
        var customMinutes by remember(item.id) { mutableStateOf("25") }
        var newSubItemText by remember(item.id) { mutableStateOf("") }
        val remainingToday = if (item.timerDate == state.todayDate) item.timerRemainingSec else null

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
                    if (item.parentId == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedTextField(
                                value = newSubItemText,
                                onValueChange = { newSubItemText = it },
                                label = { Text("Add sub-item") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                enabled = newSubItemText.isNotBlank(),
                                onClick = {
                                    onAddChecklistItem(newSubItemText, item.id)
                                    newSubItemText = ""
                                },
                            ) { Text("+") }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = customMinutes,
                            onValueChange = { customMinutes = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Timer (min)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                val mins = customMinutes.toIntOrNull()?.coerceAtLeast(1) ?: 25
                                editingItem = null
                                FocusTimerManager.start(
                                    context = context,
                                    subjectType = "checklist_item",
                                    subjectId = item.id,
                                    title = editText,
                                    minutes = mins,
                                    initialRemainingSec = remainingToday,
                                )
                            },
                        ) {
                            Text(
                                if (remainingToday != null && remainingToday > 0) {
                                    "Resume %d:%02d".format(remainingToday / 60, remainingToday % 60)
                                } else {
                                    "Start"
                                }
                            )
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
                        onUpdateChecklistItemText(item.id, editText.trim())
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
private fun ChecklistItemRow(
    item: ChecklistItem,
    isSubItem: Boolean,
    todayDate: String,
    onToggle: () -> Unit,
    onAddSubItem: (() -> Unit)?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStartTimer: (Int, Int?) -> Unit,
) {
    val checked = item.checkedAt != null
    val remainingToday = if (item.timerDate == todayDate) item.timerRemainingSec else null

    SwipeDeleteContainer(itemKey = item.id, onDelete = onDelete) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onToggle)
                .padding(
                    start = if (isSubItem) 40.dp else 16.dp,
                    top = 10.dp,
                    bottom = 10.dp,
                    end = 4.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppleCheckCircle(
                checked = checked,
                activeColor = MaterialTheme.colorScheme.primary,
            )
            Box(modifier = Modifier.weight(1f)) {
                if (checked) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = TextDecoration.LineThrough,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    MementoMarkdownText(text = item.text)
                }
            }
            if (remainingToday != null && remainingToday > 0) {
                TextButton(onClick = { onStartTimer((remainingToday + 59) / 60, remainingToday) }) {
                    Text("▶ %d:%02d".format(remainingToday / 60, remainingToday % 60))
                }
            }
            if (!isSubItem && onAddSubItem != null) {
                TextButton(onClick = onAddSubItem) {
                    Text("+ Sub", style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit item",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeDeleteContainer(
    itemKey: String,
    onDelete: () -> Unit,
    content: @Composable () -> Unit,
) {
    key(itemKey) {
        val dismissState = rememberSwipeToDismissBoxState(
            positionalThreshold = { totalDistance -> totalDistance * 0.35f },
        )
        LaunchedEffect(dismissState.currentValue) {
            if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
            }
        }
        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.error)
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White,
                    )
                }
            },
            content = { content() },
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
