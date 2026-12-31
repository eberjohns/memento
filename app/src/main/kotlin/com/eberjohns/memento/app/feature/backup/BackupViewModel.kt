package com.eberjohns.memento.app.feature.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.app.BuildConfig
import com.eberjohns.memento.core.repository.BackupManifest
import com.eberjohns.memento.core.repository.BackupRepository
import com.eberjohns.memento.core.repository.NoteRepository
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BackupUiState(
    val activeNoteCount: Int = 0,
    val tagCount: Int = 0,
    val isBusy: Boolean = false,
    val pendingRestoreUri: Uri? = null,
    val pendingRestoreManifest: BackupManifest? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
)

class BackupViewModel(
    private val context: Context,
    private val backupRepository: BackupRepository,
    private val noteRepository: NoteRepository,
    private val searchAndTagRepository: SearchAndTagRepository,
) : ViewModel() {

    private val busyState = MutableStateFlow(false)
    private val pendingUriState = MutableStateFlow<Uri?>(null)
    private val pendingManifestState = MutableStateFlow<BackupManifest?>(null)
    private val statusState = MutableStateFlow<String?>(null)
    private val errorState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<BackupUiState> = combine(
        noteRepository.observeActiveNotes(),
        searchAndTagRepository.observeAllTags(),
        busyState,
        pendingUriState,
        pendingManifestState,
        statusState,
        errorState,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val notes = values[0] as List<*>
        @Suppress("UNCHECKED_CAST")
        val tags = values[1] as List<*>
        BackupUiState(
            activeNoteCount = notes.size,
            tagCount = tags.size,
            isBusy = values[2] as Boolean,
            pendingRestoreUri = values[3] as Uri?,
            pendingRestoreManifest = values[4] as BackupManifest?,
            statusMessage = values[5] as String?,
            errorMessage = values[6] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = BackupUiState(),
    )

    fun onExportToUri(uri: Uri) {
        viewModelScope.launch {
            busyState.value = true
            statusState.value = null
            errorState.value = null
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        backupRepository.exportToStream(out, appVersion = BuildConfig.VERSION_NAME)
                    } ?: error("Could not open destination file.")
                }
            }.onSuccess { manifest ->
                val count = manifest.counts["notes"] ?: 0
                statusState.value = "Backup saved ($count notes)."
            }.onFailure { err ->
                errorState.value = err.message ?: "Backup failed. Your current data was not changed."
            }
            busyState.value = false
        }
    }

    fun onPickRestoreUri(uri: Uri) {
        viewModelScope.launch {
            busyState.value = true
            statusState.value = null
            errorState.value = null
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        backupRepository.previewArchive(input)
                    } ?: error("Could not open selected archive.")
                }
            }.onSuccess { preview ->
                pendingUriState.value = uri
                pendingManifestState.value = preview.manifest
            }.onFailure { err ->
                errorState.value = err.message ?: "Invalid archive. Your current data was not changed."
            }
            busyState.value = false
        }
    }

    fun onDismissRestorePreview() {
        pendingUriState.value = null
        pendingManifestState.value = null
    }

    fun onConfirmRestore() {
        val uri = pendingUriState.value ?: return
        pendingUriState.value = null
        pendingManifestState.value = null

        viewModelScope.launch {
            busyState.value = true
            statusState.value = null
            errorState.value = null
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        backupRepository.restoreFromStream(input)
                    } ?: error("Could not open selected archive.")
                }
            }.onSuccess { manifest ->
                val count = manifest.counts["notes"] ?: 0
                statusState.value = "Restored $count notes from backup."
            }.onFailure { err ->
                errorState.value = err.message ?: "Restore failed. Your current data was not changed."
            }
            busyState.value = false
        }
    }

    fun onSeedSyntheticNotes(count: Int = 5_000) {
        if (busyState.value) return
        viewModelScope.launch {
            busyState.value = true
            statusState.value = null
            errorState.value = null
            runCatching {
                withContext(Dispatchers.IO) {
                    val topics = listOf("kotlin", "sqlite", "poco", "hackathon", "guitar", "train")
                    for (i in 1..count) {
                        val topic = topics[i % topics.size]
                        noteRepository.createNote(
                            title = "Seeded #$i ($topic)",
                            text = "Synthetic note $i about $topic for scroll and FTS5 verification.",
                        )
                    }
                }
            }.onSuccess {
                statusState.value = "Seeded $count synthetic notes."
            }.onFailure { err ->
                errorState.value = err.message ?: "Seeding failed."
            }
            busyState.value = false
        }
    }
}
