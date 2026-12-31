package com.eberjohns.memento.app.feature.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.BuildConfig
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BackupViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) viewModel.onExportToUri(uri)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.onPickRestoreUri(uri)
    }

    BackupScreen(
        state = state,
        onBack = onBack,
        onExportClick = {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            exportLauncher.launch("memento-backup-$date.memento")
        },
        onRestoreClick = {
            restoreLauncher.launch(arrayOf("*/*"))
        },
        onConfirmRestore = viewModel::onConfirmRestore,
        onDismissRestore = viewModel::onDismissRestorePreview,
        onSeed5kClick = { viewModel.onSeedSyntheticNotes(5_000) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupScreen(
    state: BackupUiState,
    onBack: () -> Unit,
    onExportClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestore: () -> Unit,
    onSeed5kClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Backup & Restore") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(LifeOsSpacing.md),
            verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
        ) {
            if (state.isBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(LifeOsSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs),
                ) {
                    Text("Current data", style = MaterialTheme.typography.titleMedium)
                    Text("Active notes: ${state.activeNoteCount}")
                    Text("Tags: ${state.tagCount}")
                }
            }

            Button(
                onClick = onExportClick,
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Back up now (.memento)")
            }

            OutlinedButton(
                onClick = onRestoreClick,
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Restore from .memento")
            }

            if (BuildConfig.DEBUG) {
                OutlinedButton(
                    onClick = onSeed5kClick,
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Seed 5,000 synthetic notes (Debug)")
                }
            }

            if (state.statusMessage != null) {
                Text(
                    text = state.statusMessage,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }

    val preview = state.pendingRestoreManifest
    if (preview != null) {
        val notesCount = preview.counts["notes"] ?: 0
        val tagsCount = preview.counts["tags"] ?: 0
        AlertDialog(
            onDismissRequest = onDismissRestore,
            title = { Text("Restore backup?") },
            text = {
                Text(
                    "This will replace your current data with $notesCount note(s) and $tagsCount tag(s) " +
                        "from format v${preview.formatVersion}. An automatic pre-restore backup will be saved first."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmRestore) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRestore) {
                    Text("Cancel")
                }
            },
        )
    }
}
