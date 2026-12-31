package com.eberjohns.memento.designsystem.gallery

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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import com.eberjohns.memento.designsystem.theme.ThemeSeed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DesignGalleryScreen(
    modifier: Modifier = Modifier,
) {
    var darkTheme by remember { mutableStateOf(false) }
    var selectedSeed by remember { mutableStateOf(ThemeSeed.Sage) }
    var selectedName by remember { mutableStateOf("LifeOS") }
    var captureText by remember { mutableStateOf("") }
    var habitChecked by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val candidateNames = listOf("LifeOS", "Memento", "Fieldbook")

    LifeOsTheme(darkTheme = darkTheme, seed = selectedSeed) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text("$selectedName (S04 Gallery)") },
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(LifeOsSpacing.md)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
            ) {
                // Controls: Light/Dark, Seed, Candidate Name
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Dark theme", style = MaterialTheme.typography.titleMedium)
                            Switch(checked = darkTheme, onCheckedChange = { darkTheme = it })
                        }
                        Text("Seed palette", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            ThemeSeed.entries.forEach { seed ->
                                FilterChip(
                                    selected = selectedSeed == seed,
                                    onClick = { selectedSeed = seed },
                                    label = { Text(seed.label) },
                                )
                            }
                        }
                        Text("Candidate name", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            candidateNames.forEach { name ->
                                FilterChip(
                                    selected = selectedName == name,
                                    onClick = { selectedName = name },
                                    label = { Text(name) },
                                )
                            }
                        }
                    }
                }

                // Capture box
                OutlinedTextField(
                    value = captureText,
                    onValueChange = { captureText = it },
                    label = { Text("Quick capture (autosaves)") },
                    placeholder = { Text("Jot a thought, task, or link...") },
                    modifier = Modifier.fillMaxWidth(),
                )

                // Now card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Now", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = "Offline OK",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(
                                        horizontal = LifeOsSpacing.xs,
                                        vertical = LifeOsSpacing.xxs,
                                    ),
                                )
                            }
                        }
                        Text("1. Review hackathon checklist (10 min • phone)")
                        Text("2. Read Chapter 3 notes (15 min • offline)")
                    }
                }

                // Note card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs),
                    ) {
                        Text("Note Card", style = MaterialTheme.typography.titleMedium)
                        Text("Tested FTS5 on POCO M2 Pro: 10.5 ms p95 across 10k notes.")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            AssistChip(onClick = {}, label = { Text("#sqlite") })
                            AssistChip(onClick = {}, label = { Text("#lifeos") })
                        }
                    }
                }

                // Task row + chips
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs),
                    ) {
                        Text("Task: Register for Design Fest", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                            AssistChip(onClick = {}, label = { Text("10 min") })
                            AssistChip(onClick = {}, label = { Text("Phone") })
                            AssistChip(onClick = {}, label = { Text("Due Fri") })
                        }
                    }
                }

                // Habit row
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(LifeOsSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = habitChecked, onCheckedChange = { habitChecked = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Habit: Practice guitar", style = MaterialTheme.typography.bodyLarge)
                            Text("20 min target", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Event card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs),
                    ) {
                        Text("Event: Tech Fest Poster", style = MaterialTheme.typography.titleMedium)
                        Text("Sat 10:00 • Main Auditorium • Free")
                    }
                }

                // Empty state
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(LifeOsSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                    ) {
                        Text("No proposals waiting", style = MaterialTheme.typography.titleSmall)
                        Text("Share a poster from WhatsApp to extract event details.")
                    }
                }

                // Snackbar Undo + Bottom Sheet buttons
                Row(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs)) {
                    Button(onClick = {
                        scope.launch {
                            val res = snackbarHostState.showSnackbar(
                                message = "Note moved to trash",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Long,
                            )
                            if (res == SnackbarResult.ActionPerformed) {
                                // Undo confirmed
                            }
                        }
                    }) {
                        Text("Test Undo")
                    }
                    OutlinedButton(onClick = { showSheet = true }) {
                        Text("Bottom Sheet")
                    }
                }
            }
        }

        if (showSheet) {
            ModalBottomSheet(onDismissRequest = { showSheet = false }) {
                Column(
                    modifier = Modifier.padding(LifeOsSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
                ) {
                    Text("Context Preset", style = MaterialTheme.typography.titleLarge)
                    Text("Pick your current situation (Bus, Train offline, At home with laptop).")
                    Button(onClick = { showSheet = false }) { Text("Close") }
                }
            }
        }
    }
}
