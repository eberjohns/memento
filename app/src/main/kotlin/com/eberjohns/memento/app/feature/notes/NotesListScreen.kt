package com.eberjohns.memento.app.feature.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.core.model.CaptureMethod
import com.eberjohns.memento.core.model.Note
import com.eberjohns.memento.core.model.NoteDetails
import com.eberjohns.memento.core.model.NoteType
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun NotesListRoute(
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotesListViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotesListScreen(
        state = state,
        onNoteClick = onNoteClick,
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
) {
    when {
        state.isLoading -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
            }
        }
        state.notes.isEmpty() -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(LifeOsSpacing.md),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "No notes yet. Capture one from Home.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = LifeOsSpacing.md),
                verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
            ) {
                items(state.notes, key = { it.id }) { note ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNoteClick(note.id) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = LifeOsSpacing.md, top = LifeOsSpacing.sm, bottom = LifeOsSpacing.sm, end = LifeOsSpacing.xs),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (!note.title.isNullOrBlank()) {
                                    Text(
                                        text = note.title!!,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
                                }
                                Text(
                                    text = note.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { onTogglePin(note) }) {
                                Icon(
                                    imageVector = if (note.pinned) Icons.Filled.Star else Icons.Outlined.Star,
                                    contentDescription = if (note.pinned) "Unpin note" else "Pin note",
                                    tint = if (note.pinned) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                }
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
