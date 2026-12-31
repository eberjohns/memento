package com.eberjohns.memento.app.feature.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel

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
        onBodyChange = viewModel::onBodyChange,
        onSaveEntry = viewModel::onSaveEntry,
        modifier = modifier,
    )
}

@Composable
fun DiaryScreen(
    state: DiaryUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onBodyChange: (String) -> Unit,
    onSaveEntry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val day = state.dayView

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
                OutlinedButton(onClick = onPreviousDay) { Text("< Prev") }
                Text(state.date.ifBlank { "Today" }, style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = onNextDay) { Text("Next >") }
            }
        }

        item(key = "diary_editor") {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(LifeOsSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    OutlinedTextField(
                        value = state.draftBody,
                        onValueChange = onBodyChange,
                        label = { Text("Diary entry") },
                        placeholder = { Text("How did today go?") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (state.savedMessage != null) {
                        Text(state.savedMessage, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = onSaveEntry, modifier = Modifier.fillMaxWidth()) {
                        Text("Save diary")
                    }
                }
            }
        }

        if (day != null) {
            item(key = "events_hdr") {
                Text("Events (${day.events.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(day.events, key = { "ev-${it.id}" }) { ev ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(LifeOsSpacing.sm)) {
                        Text(ev.title, style = MaterialTheme.typography.bodyLarge)
                        if (!ev.location.isNullOrBlank()) {
                            Text(ev.location!!, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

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

            item(key = "notes_hdr") {
                Text("Notes (${day.notes.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(day.notes, key = { "note-${it.id}" }) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(LifeOsSpacing.sm)) {
                        if (!note.title.isNullOrBlank()) {
                            Text(note.title!!, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(note.body, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
