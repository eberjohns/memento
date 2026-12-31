package com.eberjohns.memento.app.feature.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun SearchRoute(
    onBack: () -> Unit,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onBack = onBack,
        onQueryChange = viewModel::onQueryChange,
        onSelectTag = viewModel::onSelectTag,
        onNoteClick = { noteId ->
            viewModel.onResultOpened(state.query)
            onNoteClick(noteId)
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    state: SearchUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectTag: (String?) -> Unit,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Search") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(LifeOsSpacing.md),
            verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
        ) {
            item(key = "search_input") {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    label = { Text("Search notes") },
                    placeholder = { Text("Type keywords or \"exact phrase\"") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.allTags.isNotEmpty()) {
                item(key = "tag_filters") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                        state.allTags.forEach { tag ->
                            FilterChip(
                                selected = state.selectedTagId == tag.id,
                                onClick = { onSelectTag(tag.id) },
                                label = { Text("#${tag.name}") },
                            )
                        }
                    }
                }
            }

            if (state.query.isBlank() && state.selectedTagId == null) {
                if (state.recentSearches.isNotEmpty()) {
                    item(key = "recent_header") {
                        Text("Recent searches", style = MaterialTheme.typography.labelLarge)
                    }
                    item(key = "recent_chips") {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            state.recentSearches.forEach { recent ->
                                AssistChip(
                                    onClick = { onQueryChange(recent) },
                                    label = { Text(recent) },
                                )
                            }
                        }
                    }
                } else {
                    item(key = "search_empty") {
                        Text(
                            text = "Type to search notes, or tap a tag chip.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else if (state.query.isBlank() && state.selectedTagId != null) {
                if (state.tagFilteredNotes.isEmpty()) {
                    item(key = "tag_empty") {
                        Text("No notes with this tag.", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    items(state.tagFilteredNotes, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNoteClick(note.id) },
                        ) {
                            Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                                if (!note.title.isNullOrBlank()) {
                                    Text(note.title!!, style = MaterialTheme.typography.titleSmall)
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
                }
            } else if (state.results.isEmpty() && !state.isSearching) {
                item(key = "no_results") {
                    Text(
                        text = "No matching notes found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.results, key = { it.note.id }) { result ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNoteClick(result.note.id) },
                    ) {
                        Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                            if (!result.note.title.isNullOrBlank()) {
                                Text(result.note.title!!, style = MaterialTheme.typography.titleSmall)
                                Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
                            }
                            Text(
                                text = result.snippet.ifBlank { result.note.body },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (result.tags.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(LifeOsSpacing.xxs))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs)) {
                                    result.tags.forEach { tag ->
                                        AssistChip(onClick = {}, label = { Text("#${tag.name}") })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
