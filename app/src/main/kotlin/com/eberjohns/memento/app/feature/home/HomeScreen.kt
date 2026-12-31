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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    val transparentColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

    LaunchedEffect(autoFocusCapture) {
        if (autoFocusCapture) {
            focusRequester.requestFocus()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        item(key = "capture_box") {
            MementoCard {
                if (showTitleField) {
                    TextField(
                        value = state.draftTitle,
                        onValueChange = onDraftTitleChange,
                        placeholder = { Text("Title", style = MaterialTheme.typography.titleMedium) },
                        textStyle = MaterialTheme.typography.titleMedium,
                        singleLine = true,
                        colors = transparentColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
                TextField(
                    value = state.draftBody,
                    onValueChange = onDraftBodyChange,
                    placeholder = {
                        Text(
                            "What's on your mind?",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    minLines = 3,
                    maxLines = 8,
                    colors = transparentColors,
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
                Spacer(modifier = Modifier.height(LifeOsSpacing.xs))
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
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(if (state.isSaving) "Saving" else "Save")
                    }
                }
            }
        }

        item(key = "recent_header") {
            MementoSectionLabel("Recent")
        }

        if (state.recentNotes.isEmpty()) {
            item(key = "empty_state") {
                MementoCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Text(
                        text = "Type anything. It saves instantly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
    val timeFmt = remember { SimpleDateFormat("MMM d • HH:mm", Locale.US) }
    MementoCard(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = timeFmt.format(Date(note.occurredAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (note.pinned) {
                Text(
                    text = "PINNED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        if (!note.title.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
            Text(
                text = note.title!!,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
        Text(
            text = note.body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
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
