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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    onOpenSettings: () -> Unit = {},
    viewModel: PlanViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HabitsScreen(
        state = state,
        onCreateHabit = viewModel::onCreateHabit,
        onToggleHabit = viewModel::onToggleHabit,
        onAddChecklistItem = viewModel::onAddDailyChecklistItem,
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
    onToggleChecklistItem: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newHabitTitle.isNotBlank()) {
                                    onCreateHabit(newHabitTitle, null)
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
                        placeholder = { Text("New checklist item...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (newChecklistItem.isNotBlank()) {
                                    onAddChecklistItem(newChecklistItem)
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
