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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.ui.applyMarkdownAutoFormat
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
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
    onSearchClick: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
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
        onSearchClick = onSearchClick,
        onOpenSettings = onOpenSettings,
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
    onSearchClick: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "large_title") {
            AppleLargeTitleHeader(title = "Memento") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search notes",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                        )
                    }
                }
            }
        }

        item(key = "capture_box") {
            MementoCard(contentPadding = false) {
                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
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
                        AppleInsetDivider()
                    }
                    var bodyField by remember {
                        mutableStateOf(TextFieldValue(state.draftBody, TextRange(state.draftBody.length)))
                    }
                    LaunchedEffect(state.draftBody) {
                        if (bodyField.text != state.draftBody) {
                            bodyField = TextFieldValue(state.draftBody, TextRange(state.draftBody.length))
                        }
                    }
                    TextField(
                        value = bodyField,
                        onValueChange = { incoming ->
                            val formatted = applyMarkdownAutoFormat(bodyField, incoming)
                            bodyField = formatted
                            onDraftBodyChange(formatted.text)
                        },
                        placeholder = {
                            Text(
                                "New note...",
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
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            matching.take(6).forEach { tag ->
                                TextButton(onClick = { onConfirmTag(tag.id) }) {
                                    Text("#${tag.name}")
                                }
                            }
                            if (query.isNotBlank() && !exactExists) {
                                TextButton(onClick = { onCreateTag(query) }) {
                                    Text("Create #$query")
                                }
                            }
                        }
                    } else if (state.confirmedTagIds.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            state.allTags.filter { it.id in state.confirmedTagIds }.forEach { tag ->
                                TextButton(onClick = { onConfirmTag(tag.id) }) {
                                    Text("#${tag.name}")
                                }
                            }
                        }
                    }
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                    AppleInsetDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row {
                            TextButton(onClick = { showTitleField = !showTitleField }) {
                                Text(if (showTitleField) "Hide Title" else "+ Title")
                            }
                            val timeRegex = remember { Regex("""(^|\n)\d{2}:\d{2}\s-\s""") }
                            val hasTime = timeRegex.containsMatchIn(state.draftBody)
                            TextButton(
                                onClick = {
                                    if (hasTime) {
                                        val stripped = state.draftBody.replace(timeRegex, "$1").trimStart('\n')
                                        onDraftBodyChange(stripped)
                                    } else {
                                        val nowStr = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                                        val prefix = if (state.draftBody.isBlank() || state.draftBody.endsWith("\n")) "" else "\n"
                                        onDraftBodyChange("${state.draftBody}$prefix$nowStr - ")
                                    }
                                },
                            ) {
                                Text(if (hasTime) "Remove Time" else "+ Time")
                            }
                        }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSaveNote()
                            },
                            enabled = state.draftBody.isNotBlank() && !state.isSaving,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                        ) {
                            Text(if (state.isSaving) "Saving" else "Save")
                        }
                    }
                }
            }
        }

        item(key = "recent_header") {
            MementoSectionLabel("Recent")
        }

        if (state.recentNotes.isEmpty()) {
            item(key = "empty_state") {
                MementoCard {
                    Text(
                        text = "Type anything. It saves instantly.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            item(key = "recent_group") {
                val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
                MementoCard(contentPadding = false) {
                    state.recentNotes.forEachIndexed { index, note ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNoteClick(note.id) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title?.takeIf { it.isNotBlank() } ?: note.body.lines().firstOrNull().orEmpty(),
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${timeFmt.format(Date(note.occurredAt))}  ${note.body.replace("\n", " ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                        if (index < state.recentNotes.lastIndex) {
                            AppleInsetDivider()
                        }
                    }
                }
            }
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
