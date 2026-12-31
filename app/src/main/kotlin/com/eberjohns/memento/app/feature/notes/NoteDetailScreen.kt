package com.eberjohns.memento.app.feature.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun NoteDetailRoute(
    noteId: String,
    onBack: () -> Unit,
    onNoteDeleted: (noteId: String, undoAction: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteDetailViewModel = koinViewModel(parameters = { parametersOf(noteId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NoteDetailScreen(
        state = state,
        onBack = onBack,
        onTitleChange = viewModel::onTitleChange,
        onBodyChange = viewModel::onBodyChange,
        onSave = { viewModel.onSave(onSuccess = onBack) },
        onTogglePin = viewModel::onTogglePin,
        onAddTag = viewModel::onAddTag,
        onRemoveTag = viewModel::onRemoveTag,
        onDelete = {
            viewModel.onDelete {
                onNoteDeleted(noteId, viewModel::onUndoDelete)
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteDetailScreen(
    state: NoteDetailUiState,
    onBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onSave: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onAddTag: (String) -> Unit = {},
    onRemoveTag: (String) -> Unit = {},
) {
    val pinned = state.note?.pinned == true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Note") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    if (state.note != null) {
                        IconButton(onClick = onTogglePin) {
                            Icon(
                                imageVector = if (pinned) Icons.Filled.Star else Icons.Outlined.Star,
                                contentDescription = if (pinned) "Unpin note" else "Pin note",
                                tint = if (pinned) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete note",
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                }
            }
            state.note == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(LifeOsSpacing.md),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Note not found.", style = MaterialTheme.typography.bodyLarge)
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(LifeOsSpacing.md)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        label = { Text("Title (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.body,
                        onValueChange = onBodyChange,
                        label = { Text("Note") },
                        minLines = 8,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var newTagText by remember { mutableStateOf("") }
                    if (state.tags.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            state.tags.forEach { tag ->
                                InputChip(
                                    selected = true,
                                    onClick = { onRemoveTag(tag.id) },
                                    label = { Text("#${tag.name}") },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove #${tag.name}",
                                        )
                                    },
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newTagText,
                            onValueChange = { newTagText = it },
                            label = { Text("Add tag") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = {
                                onAddTag(newTagText)
                                newTagText = ""
                            },
                            enabled = newTagText.isNotBlank(),
                        ) {
                            Text("Add")
                        }
                    }
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = onSave,
                        enabled = state.body.isNotBlank() && !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (state.isSaving) "Saving..." else "Save changes")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NoteDetailLightPreview() {
    LifeOsTheme(darkTheme = false) {
        NoteDetailScreen(
            state = NoteDetailUiState(
                note = Note(
                    id = "1",
                    createdAt = 1000L,
                    updatedAt = 1000L,
                    deletedAt = null,
                    deviceId = "poco",
                    rev = 1L,
                    syncedRev = null,
                    serverSeq = null,
                    title = "Sample Note",
                    rawText = "Original",
                    body = "Edited body",
                    noteType = NoteType.GENERIC,
                    captureMethod = CaptureMethod.TYPED,
                    occurredAt = 1000L,
                    pinned = true,
                    details = NoteDetails(),
                ),
                title = "Sample Note",
                body = "Edited body",
                isLoading = false,
            ),
            onBack = {},
            onTitleChange = {},
            onBodyChange = {},
            onSave = {},
            onTogglePin = {},
            onDelete = {},
        )
    }
}
