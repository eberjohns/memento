package com.eberjohns.memento.app.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onDraftTitleChange = viewModel::onDraftTitleChange,
        onDraftBodyChange = viewModel::onDraftBodyChange,
        onConfirmTag = viewModel::onConfirmExistingTag,
        onCreateTag = viewModel::onCreateAndConfirmTag,
        onSaveNote = viewModel::onSaveNote,
        onNoteClick = onNoteClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onDraftTitleChange: (String) -> Unit,
    onDraftBodyChange: (String) -> Unit,
    onSaveNote: () -> Unit,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onConfirmTag: (String) -> Unit = {},
    onCreateTag: (String) -> Unit = {},
    autoFocusCapture: Boolean = true,
) {
    val focusRequester = remember { FocusRequester() }
    val haptics = LocalHapticFeedback.current
    var showTitleField by remember(state.draftTitle) { mutableStateOf(state.draftTitle.isNotBlank()) }

    LaunchedEffect(autoFocusCapture) {
        if (autoFocusCapture) {
            focusRequester.requestFocus()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "capture_box") {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(LifeOsSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    if (showTitleField) {
                        OutlinedTextField(
                            value = state.draftTitle,
                            onValueChange = onDraftTitleChange,
                            label = { Text("Title (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = state.draftBody,
                        onValueChange = onDraftBodyChange,
                        label = { Text("Capture a thought") },
                        placeholder = { Text("Type anything. It saves instantly.") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                    if (state.hashQuery != null) {
                        val query = state.hashQuery
                        val matching = state.allTags.filter {
                            query.isBlank() || it.name.contains(query, ignoreCase = true)
                        }
                        val exactExists = state.allTags.any { it.name.equals(query, ignoreCase = true) }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            matching.take(6).forEach { tag ->
                                FilterChip(
                                    selected = tag.id in state.confirmedTagIds,
                                    onClick = { onConfirmTag(tag.id) },
                                    label = { Text("#${tag.name}") },
                                )
                            }
                            if (query.isNotBlank() && !exactExists) {
                                AssistChip(
                                    onClick = { onCreateTag(query) },
                                    label = { Text("Create #$query?") },
                                )
                            }
                        }
                    } else if (state.confirmedTagIds.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            state.allTags.filter { it.id in state.confirmedTagIds }.forEach { tag ->
                                FilterChip(
                                    selected = true,
                                    onClick = { onConfirmTag(tag.id) },
                                    label = { Text("#${tag.name}") },
                                )
                            }
                        }
                    }
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            FilterChip(
                                selected = showTitleField,
                                onClick = { showTitleField = !showTitleField },
                                label = { Text("+ Title") },
                            )
                            AssistChip(
                                onClick = {
                                    val nowStr = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                                    val prefix = if (state.draftBody.isBlank() || state.draftBody.endsWith("\n")) "" else "\n"
                                    onDraftBodyChange("${state.draftBody}$prefix$nowStr - ")
                                },
                                label = { Text("+ Time") },
                            )
                        }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveNote()
                            },
                            enabled = state.draftBody.isNotBlank() && !state.isSaving,
                        ) {
                            Text(if (state.isSaving) "Saving..." else "Save")
                        }
                    }
                }
            }
        }

        item(key = "recent_header") {
            Text(
                text = "Recent notes",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = LifeOsSpacing.xs),
            )
        }

        if (state.recentNotes.isEmpty()) {
            item(key = "empty_state") {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                        Text(
                            text = "Type anything. It saves instantly.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(state.recentNotes, key = { it.id }) { note ->
                NoteSummaryCard(
                    note = note,
                    onClick = { onNoteClick(note.id) },
                )
            }
        }
    }
}

@Composable
private fun NoteSummaryCard(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!note.title.isNullOrBlank()) {
                    Text(
                        text = note.title!!,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (note.pinned) {
                    Text(
                        text = "Pinned",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (!note.title.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
            }
            Text(
                text = note.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyLightPreview() {
    LifeOsTheme(darkTheme = false) {
        HomeScreen(
            state = HomeUiState(),
            onDraftTitleChange = {},
            onDraftBodyChange = {},
            onSaveNote = {},
            onNoteClick = {},
            autoFocusCapture = false,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenContentDarkPreview() {
    LifeOsTheme(darkTheme = true) {
        HomeScreen(
            state = HomeUiState(
                draftBody = "Drafting offline...",
                recentNotes = listOf(
                    Note(
                        id = "1",
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        deletedAt = null,
                        deviceId = "poco",
                        rev = 1L,
                        syncedRev = null,
                        serverSeq = null,
                        title = "Bus thought",
                        rawText = "Check FTS5 rank",
                        body = "Check FTS5 rank ordering on phone",
                        noteType = NoteType.GENERIC,
                        captureMethod = CaptureMethod.TYPED,
                        occurredAt = 1000L,
                        pinned = true,
                        details = NoteDetails(),
                    )
                ),
            ),
            onDraftTitleChange = {},
            onDraftBodyChange = {},
            onSaveNote = {},
            onNoteClick = {},
            autoFocusCapture = false,
        )
    }
}
