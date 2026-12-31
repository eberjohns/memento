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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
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
    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "date_nav") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onPreviousDay) { Text("‹ Prev") }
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
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(
                                    horizontal = LifeOsSpacing.xs,
                                    vertical = 2.dp,
                                ),
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onJumpToToday,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) { Text("Today", style = MaterialTheme.typography.labelLarge) }
                    TextButton(onClick = onNextDay) { Text("Next ›") }
                }
            }
        }

        item(key = "diary_editor") {
            MementoCard {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                    AssistChip(
                        onClick = onInsertTimestampBullet,
                        label = { Text("+ ${timeFmt.format(Date())} - ") },
                    )
                }
                TextField(
                    value = state.draftBody,
                    onValueChange = onBodyChange,
                    placeholder = {
                        Text(
                            "- returned at 2:00, ate appam...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    minLines = 6,
                    colors = transparentColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (day != null) {
            if (day.events.isNotEmpty()) {
                item(key = "events_hdr") {
                    MementoSectionLabel("Events (${day.events.size})")
                }
                items(day.events, key = { "ev-${it.id}" }) { ev ->
                    MementoCard {
                        Text("${timeFmt.format(Date(ev.startAt))} • ${ev.title}", style = MaterialTheme.typography.titleSmall)
                        if (!ev.location.isNullOrBlank()) {
                            Text(ev.location!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (day.completions.isNotEmpty()) {
                item(key = "completions_hdr") {
                    MementoSectionLabel("Completed (${day.completions.size})")
                }
                items(day.completions, key = { "comp-${it.id}" }) { comp ->
                    MementoCard {
                        Text("${comp.subjectType}: ${comp.note ?: comp.subjectId}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (day.notes.isNotEmpty()) {
                item(key = "notes_hdr") {
                    MementoSectionLabel("Notes (${day.notes.size})")
                }
                items(day.notes, key = { "note-${it.id}" }) { note ->
                    MementoCard {
                        if (!note.title.isNullOrBlank()) {
                            Text(note.title!!, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "${timeFmt.format(Date(note.occurredAt))} — ${note.body}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}
