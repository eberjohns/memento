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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.ui.MementoMarkdownText
import com.eberjohns.memento.app.ui.applyMarkdownAutoFormat
import com.eberjohns.memento.app.ui.toggleMarkdownCheckboxAtLine
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.component.AppleSegmentedControl
import com.eberjohns.memento.designsystem.component.MementoCard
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
        onUndo = viewModel::onUndo,
        onRedo = viewModel::onRedo,
        onTogglePin = viewModel::onTogglePin,
        onAddTag = viewModel::onAddTag,
        onRemoveTag = viewModel::onRemoveTag,
        onLinkToEvent = viewModel::onLinkToEvent,
        onUnlink = viewModel::onUnlink,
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
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onAddTag: (String) -> Unit = {},
    onRemoveTag: (String) -> Unit = {},
    onLinkToEvent: (String) -> Unit = {},
    onUnlink: (String) -> Unit = {},
) {
    val pinned = state.note?.pinned == true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.savedMessage ?: "Note",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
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
                        TextButton(onClick = onUndo, enabled = state.canUndo) { Text("Undo") }
                        TextButton(onClick = onRedo, enabled = state.canRedo) { Text("Redo") }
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
                var modeTab by remember { mutableIntStateOf(0) } // 0 = Edit, 1 = Preview, 2 = Reorder List
                var bodyField by remember(state.note.id) {
                    mutableStateOf(TextFieldValue(state.body, TextRange(state.body.length)))
                }
                LaunchedEffect(state.body) {
                    if (bodyField.text != state.body) {
                        bodyField = TextFieldValue(state.body, TextRange(state.body.length))
                    }
                }
                val transparentColors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = LifeOsSpacing.md, vertical = LifeOsSpacing.xs)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    AppleSegmentedControl(
                        options = listOf("Edit", "Preview", "Reorder"),
                        selectedIndex = modeTab,
                        onSelect = { modeTab = it },
                    )
                    TextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        placeholder = {
                            Text(
                                "Title",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineSmall,
                        singleLine = true,
                        colors = transparentColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    when (modeTab) {
                        0 -> {
                            TextField(
                                value = bodyField,
                                onValueChange = { incoming ->
                                    val formatted = applyMarkdownAutoFormat(bodyField, incoming)
                                    bodyField = formatted
                                    onBodyChange(formatted.text)
                                },
                                placeholder = {
                                    Text(
                                        "Start writing...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge,
                                minLines = 12,
                                colors = transparentColors,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                                TextButton(onClick = {
                                    val cur = bodyField.text
                                    val prefix = if (cur.isEmpty() || cur.endsWith("\n")) "" else "\n"
                                    val next = "$cur$prefix- [ ] "
                                    bodyField = TextFieldValue(next, TextRange(next.length))
                                    onBodyChange(next)
                                }) { Text("+ Checklist") }
                                TextButton(onClick = {
                                    val cur = bodyField.text
                                    val prefix = if (cur.isEmpty() || cur.endsWith("\n")) "" else "\n"
                                    val next = "$cur$prefix## "
                                    bodyField = TextFieldValue(next, TextRange(next.length))
                                    onBodyChange(next)
                                }) { Text("+ Heading") }
                            }
                        }
                        1 -> {
                            MementoCard {
                                MementoMarkdownText(
                                    text = bodyField.text.ifBlank { "_Empty note_" },
                                    onToggleCheckboxLine = { lineIdx ->
                                        val toggled = toggleMarkdownCheckboxAtLine(bodyField.text, lineIdx)
                                        bodyField = TextFieldValue(toggled, TextRange(toggled.length))
                                        onBodyChange(toggled)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        else -> {
                            val lines = bodyField.text.lines()
                            MementoCard(contentPadding = false) {
                                lines.forEachIndexed { idx, line ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = LifeOsSpacing.md, end = LifeOsSpacing.xs, top = LifeOsSpacing.xs, bottom = LifeOsSpacing.xs),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = line.ifBlank { " " },
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            enabled = idx > 0,
                                            onClick = {
                                                val mutable = lines.toMutableList()
                                                val tmp = mutable[idx - 1]
                                                mutable[idx - 1] = mutable[idx]
                                                mutable[idx] = tmp
                                                val next = mutable.joinToString("\n")
                                                bodyField = TextFieldValue(next, TextRange(next.length))
                                                onBodyChange(next)
                                            },
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move up")
                                        }
                                        IconButton(
                                            enabled = idx < lines.lastIndex,
                                            onClick = {
                                                val mutable = lines.toMutableList()
                                                val tmp = mutable[idx + 1]
                                                mutable[idx + 1] = mutable[idx]
                                                mutable[idx] = tmp
                                                val next = mutable.joinToString("\n")
                                                bodyField = TextFieldValue(next, TextRange(next.length))
                                                onBodyChange(next)
                                            },
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move down")
                                        }
                                    }
                                }
                            }
                        }
                    }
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

                    // Graph links
                    var showLinkDialog by remember { mutableStateOf(false) }
                    Text("Connections (${state.relations.size})", style = MaterialTheme.typography.titleSmall)
                    if (state.relations.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            state.relations.forEach { rel ->
                                val targetLabel = if (rel.targetType == "event") {
                                    state.availableEvents.find { it.id == rel.targetId }?.title ?: rel.targetId.take(8)
                                } else {
                                    "${rel.targetType}:${rel.targetId.take(8)}"
                                }
                                InputChip(
                                    selected = true,
                                    onClick = { onUnlink(rel.id) },
                                    label = { Text("${rel.relationType}: $targetLabel") },
                                    trailingIcon = {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Unlink")
                                    },
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showLinkDialog = true },
                        enabled = state.availableEvents.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Link to Event")
                    }

                    if (showLinkDialog) {
                        AlertDialog(
                            onDismissRequest = { showLinkDialog = false },
                            title = { Text("Link to Event") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                                    state.availableEvents.take(8).forEach { ev ->
                                        OutlinedButton(
                                            onClick = {
                                                onLinkToEvent(ev.id)
                                                showLinkDialog = false
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Text(ev.title)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showLinkDialog = false }) { Text("Close") }
                            },
                        )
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
            onTogglePin = {},
            onDelete = {},
        )
    }
}
