package com.eberjohns.memento.app.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eberjohns.memento.app.BuildConfig
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenGallery: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    searchAndTagRepository: SearchAndTagRepository = koinInject(),
) {
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "data_section") {
                MementoSectionLabel("Data & Recovery")
                MementoCard(contentPadding = false) {
                    SettingsRow(
                        title = "Backup & Restore",
                        subtitle = "Export or restore a .memento archive",
                        onClick = onOpenBackup,
                    )
                    AppleInsetDivider()
                    SettingsRow(
                        title = "Trash",
                        subtitle = "Restore deleted notes or empty trash",
                        onClick = onOpenTrash,
                    )
                }
            }

            item(key = "tools_section") {
                MementoSectionLabel("Search Index")
                MementoCard(contentPadding = false) {
                    SettingsRow(
                        title = "Rebuild search index",
                        subtitle = "Re-index all active notes into FTS5",
                        onClick = {
                            scope.launch {
                                searchAndTagRepository.rebuildSearchIndex()
                                onShowMessage("Search index rebuilt")
                            }
                        },
                    )
                }
            }

            if (BuildConfig.DEBUG) {
                item(key = "dev_section") {
                    MementoSectionLabel("Developer")
                    MementoCard(contentPadding = false) {
                        SettingsRow(
                            title = "Design Gallery",
                            subtitle = "Inspect Memento UI components and tokens",
                            onClick = onOpenGallery,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
