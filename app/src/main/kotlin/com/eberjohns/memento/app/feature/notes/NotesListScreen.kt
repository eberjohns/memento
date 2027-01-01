package com.eberjohns.memento.app.feature.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesListRoute(
    onNoteClick: (String) -> Unit,
    onSearchClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: NotesListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotesListScreen(
        state = state,
        onNoteClick = onNoteClick,
        onSearchClick = onSearchClick,
        onCreateNote = { viewModel.onCreateBlankNote(onNoteClick) },
        onTogglePin = viewModel::onTogglePin,
        modifier = modifier,
    )
}

@Composable
fun NotesListScreen(
    state: NotesListUiState,
    onNoteClick: (String) -> Unit,
    onTogglePin: (Note) -> Unit,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit = {},
    onCreateNote: () -> Unit = {},
) {
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val dateGroupFmt = remember { SimpleDateFormat("dd/MM/yyyy EEE", Locale.US) }
    var isGridView by remember { mutableStateOf(false) }

    val pinnedNotes = remember(state.notes) { state.notes.filter { it.pinned } }
    val unpinnedByDate = remember(state.notes) {
        state.notes
            .filterNot { it.pinned }
            .groupBy { dateGroupFmt.format(Date(it.occurredAt)).uppercase(Locale.US) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "large_title") {
                AppleLargeTitleHeader(title = "Notes") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { isGridView = !isGridView }) {
                            Text(if (isGridView) "List" else "Grid")
                        }
                        IconButton(onClick = onSearchClick) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search notes",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

        when {
            state.isLoading -> {
                item(key = "loading") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            state.notes.isEmpty() -> {
                item(key = "empty") {
                    MementoCard {
                        Text(
                            text = "No notes yet. Capture one from Home.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            else -> {
                if (pinnedNotes.isNotEmpty()) {
                    item(key = "pinned_group") {
                        MementoSectionLabel("Pinned")
                        if (isGridView) {
                            NotesGridSection(
                                notes = pinnedNotes,
                                timeFmt = timeFmt,
                                onNoteClick = onNoteClick,
                                onTogglePin = onTogglePin,
                            )
                        } else {
                            NotesGroupCard(
                                notes = pinnedNotes,
                                timeFmt = timeFmt,
                                onNoteClick = onNoteClick,
                                onTogglePin = onTogglePin,
                            )
                        }
                    }
                }
                unpinnedByDate.forEach { (dateHeader, dayNotes) ->
                    item(key = "date_$dateHeader") {
                        MementoSectionLabel(dateHeader)
                        if (isGridView) {
                            NotesGridSection(
                                notes = dayNotes,
                                timeFmt = timeFmt,
                                onNoteClick = onNoteClick,
                                onTogglePin = onTogglePin,
                            )
                        } else {
                            NotesGroupCard(
                                notes = dayNotes,
                                timeFmt = timeFmt,
                                onNoteClick = onNoteClick,
                                onTogglePin = onTogglePin,
                            )
                        }
                    }
                }
            }
        }
        }

        FloatingActionButton(
            onClick = onCreateNote,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Note")
        }
    }
}

@Composable
private fun NotesGridSection(
    notes: List<Note>,
    timeFmt: SimpleDateFormat,
    onNoteClick: (String) -> Unit,
    onTogglePin: (Note) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        notes.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { note ->
                    MementoCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNoteClick(note.id) },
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
                            Text(
                                text = if (note.pinned) "Pinned" else "Pin",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (note.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable { onTogglePin(note) },
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.title?.takeIf { it.isNotBlank() } ?: note.body.lines().firstOrNull().orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NotesGroupCard(
    notes: List<Note>,
    timeFmt: SimpleDateFormat,
    onNoteClick: (String) -> Unit,
    onTogglePin: (Note) -> Unit,
) {
    MementoCard(contentPadding = false) {
        notes.forEachIndexed { index, note ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNoteClick(note.id) }
                    .padding(start = 16.dp, top = 11.dp, bottom = 11.dp, end = 8.dp),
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
                TextButton(onClick = { onTogglePin(note) }) {
                    Text(
                        text = if (note.pinned) "Pinned" else "Pin",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (note.pinned) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (note.pinned) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            if (index < notes.lastIndex) {
                AppleInsetDivider()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotesListEmptyPreview() {
    LifeOsTheme(darkTheme = false) {
        NotesListScreen(
            state = NotesListUiState(isLoading = false),
            onNoteClick = {},
            onTogglePin = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotesListContentDarkPreview() {
    LifeOsTheme(darkTheme = true) {
        NotesListScreen(
            state = NotesListUiState(
                isLoading = false,
                notes = listOf(
                    Note(
                        id = "1",
                        createdAt = 1000L,
                        updatedAt = 1000L,
                        deletedAt = null,
                        deviceId = "poco",
                        rev = 1L,
                        syncedRev = null,
                        serverSeq = null,
                        title = "Pinned note",
                        rawText = "Raw",
                        body = "Important thought pinned at the top.",
                        noteType = NoteType.GENERIC,
                        captureMethod = CaptureMethod.TYPED,
                        occurredAt = 1000L,
                        pinned = true,
                        details = NoteDetails(),
                    )
                ),
            ),
            onNoteClick = {},
            onTogglePin = {},
        )
    }
}
