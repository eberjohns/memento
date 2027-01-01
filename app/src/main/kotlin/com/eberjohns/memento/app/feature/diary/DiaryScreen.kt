package com.eberjohns.memento.app.feature.diary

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.ui.MementoMarkdownText
import com.eberjohns.memento.app.ui.applyMarkdownAutoFormat
import com.eberjohns.memento.app.ui.toggleMarkdownCheckboxAtLine
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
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
    onOpenSettings: () -> Unit = {},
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
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
fun DiaryScreen(
    state: DiaryUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onJumpToToday: () -> Unit,
    onBodyChange: (String) -> Unit,
    onInsertTimestampBullet: () -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val day = state.dayView
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

    var showNotes by remember(state.date) { mutableStateOf(false) }
    var previewMarkdown by remember(state.date, state.isToday) { mutableStateOf(!state.isToday) }
    val editorFocusRequester = remember { FocusRequester() }
    var textFieldValue by remember(state.date) {
        mutableStateOf(
            TextFieldValue(
                text = state.draftBody,
                selection = TextRange(state.draftBody.length),
            )
        )
    }

    LaunchedEffect(state.date, state.isToday) {
        if (state.isToday && !previewMarkdown) {
            runCatching { editorFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(state.date, state.draftBody) {
        if (textFieldValue.text.isEmpty() && state.draftBody.isNotEmpty()) {
            textFieldValue = TextFieldValue(
                text = state.draftBody,
                selection = TextRange(state.draftBody.length),
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "large_title") {
            AppleLargeTitleHeader(title = "Diary") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (state.saveStatus.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = state.saveStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        item(key = "date_nav") {
            MementoCard(contentPadding = false) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onPreviousDay) { Text("‹ Prev") }
                    Text(
                        text = state.dayLabel.ifBlank { state.date.ifBlank { "Today" } },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onJumpToToday) { Text("Today") }
                        TextButton(onClick = onNextDay) { Text("Next ›") }
                    }
                }
            }
        }

        item(key = "diary_editor") {
            MementoCard(contentPadding = false) {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                    if (previewMarkdown) {
                        MementoMarkdownText(
                            text = textFieldValue.text.ifBlank { "_Nothing written yet._" },
                            onToggleCheckboxLine = { lineIdx ->
                                val toggled = toggleMarkdownCheckboxAtLine(textFieldValue.text, lineIdx)
                                textFieldValue = TextFieldValue(toggled, TextRange(toggled.length))
                                onBodyChange(toggled)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                        )
                    } else {
                        TextField(
                            value = textFieldValue,
                            onValueChange = { incoming ->
                                val updated = applyMarkdownAutoFormat(textFieldValue, incoming)
                                textFieldValue = updated
                                onBodyChange(updated.text)
                            },
                            placeholder = {
                                Text(
                                    "- returned at 2:00, ate appam...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            minLines = 6,
                            colors = transparentColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(editorFocusRequester),
                        )
                    }
                    AppleInsetDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = {
                            previewMarkdown = false
                            val stamp = "- ${timeFmt.format(Date())} "
                            val current = textFieldValue.text
                            val prefix = if (current.isEmpty() || current.endsWith("\n")) "" else "\n"
                            val next = "$current$prefix$stamp"
                            textFieldValue = TextFieldValue(next, TextRange(next.length))
                            onBodyChange(next)
                        }) {
                            Text("+ ${timeFmt.format(Date())} - ")
                        }
                        TextButton(onClick = { previewMarkdown = !previewMarkdown }) {
                            Text(if (previewMarkdown) "Edit" else "Preview")
                        }
                    }
                }
            }
        }

        if (day != null) {
            if (day.events.isNotEmpty()) {
                item(key = "events_section") {
                    MementoSectionLabel("Events (${day.events.size})")
                    MementoCard(contentPadding = false) {
                        day.events.forEachIndexed { idx, ev ->
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
                                Text(
                                    text = "${timeFmt.format(Date(ev.startAt))}  ${ev.title}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                if (!ev.location.isNullOrBlank()) {
                                    Text(
                                        text = ev.location!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (idx < day.events.lastIndex) AppleInsetDivider()
                        }
                    }
                }
            }

            if (day.completions.isNotEmpty()) {
                item(key = "completions_section") {
                    MementoSectionLabel("Completed (${day.completions.size})")
                    MementoCard(contentPadding = false) {
                        day.completions.forEachIndexed { idx, comp ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 11.dp),
                            ) {
                                Text(
                                    text = "${comp.subjectType}: ${comp.note ?: comp.subjectId}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            if (idx < day.completions.lastIndex) AppleInsetDivider()
                        }
                    }
                }
            }

            if (day.notes.isNotEmpty()) {
                item(key = "notes_toggle") {
                    MementoCard(contentPadding = false) {
                        TextButton(
                            onClick = { showNotes = !showNotes },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                if (showNotes) {
                                    "Hide today's notes (${day.notes.size})"
                                } else {
                                    "Show today's notes (${day.notes.size})"
                                }
                            )
                        }
                    }
                }
                if (showNotes) {
                    item(key = "notes_section") {
                        MementoSectionLabel("Notes (${day.notes.size})")
                        MementoCard(contentPadding = false) {
                            day.notes.forEachIndexed { idx, note ->
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)) {
                                    if (!note.title.isNullOrBlank()) {
                                        Text(note.title!!, style = MaterialTheme.typography.titleMedium)
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    Text(
                                        text = "${timeFmt.format(Date(note.occurredAt))}  ${note.body}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (idx < day.notes.lastIndex) AppleInsetDivider()
                            }
                        }
                    }
                }
            }
        }
    }
}
