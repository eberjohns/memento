package com.eberjohns.memento.app.feature.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DiaryRoute(
    modifier: Modifier = Modifier,
    viewModel: DiaryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DiaryScreen(
        state = state,
        onPreviousDay = viewModel::onPreviousDay,
        onNextDay = viewModel::onNextDay,
        onJumpToToday = viewModel::onJumpToToday,
        onBodyChange = viewModel::onBodyChange,
        onInsertTimestampBullet = viewModel::onInsertTimestampBullet,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(
    state: DiaryUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit,
    onBodyChange: (String) -> Unit,
    onInsertTimestampBullet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val day = state.dayView
    val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "date_nav") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = onPreviousDay) { Text("<") }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.dayLabel.ifBlank { state.date.ifBlank { "Today" } },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (state.saveStatus.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = state.saveStatus,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(
                                    horizontal = LifeOsSpacing.xs,
                                    vertical = LifeOsSpacing.xxs,
                                ),
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs)) {
                    OutlinedButton(onClick = onJumpToToday) { Text("Today") }
                    OutlinedButton(onClick = onNextDay) { Text(">") }
                }
            }
        }

        item(key = "diary_editor") {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(LifeOsSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                        AssistChip(
                            onClick = onInsertTimestampBullet,
                            label = { Text("+ ${timeFmt.format(Date())} - ") },
                        )
                    }
                    OutlinedTextField(
                        value = state.draftBody,
                        onValueChange = onBodyChange,
                        label = { Text("Notepad log (auto-saves)") },
                        placeholder = { Text("- returned at 2:00, ate appam...") },
                        minLines = 6,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (day != null) {
            if (day.events.isNotEmpty()) {
                item(key = "events_hdr") {
                    Text("Events (${day.events.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(day.events, key = { "ev-${it.id}" }) { ev ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(LifeOsSpacing.sm)) {
                            Text("${timeFmt.format(Date(ev.startAt))} • ${ev.title}", style = MaterialTheme.typography.bodyLarge)
                            if (!ev.location.isNullOrBlank()) {
                                Text(ev.location!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            if (day.completions.isNotEmpty()) {
                item(key = "completions_hdr") {
                    Text("Completed (${day.completions.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(day.completions, key = { "comp-${it.id}" }) { comp ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(LifeOsSpacing.sm)) {
                            Text("${comp.subjectType}: ${comp.note ?: comp.subjectId}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (day.notes.isNotEmpty()) {
                item(key = "notes_hdr") {
                    Text("Notes captured (${day.notes.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(day.notes, key = { "note-${it.id}" }) { note ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(LifeOsSpacing.sm)) {
                            if (!note.title.isNullOrBlank()) {
                                Text(note.title!!, style = MaterialTheme.typography.titleSmall)
                            }
                            Text("${timeFmt.format(Date(note.occurredAt))} — ${note.body}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
