package com.eberjohns.memento.app.feature.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun MoreScreen(
    onOpenTrash: () -> Unit,
    onOpenBackup: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    searchAndTagRepository: SearchAndTagRepository = koinInject(),
) {
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "large_title") {
            AppleLargeTitleHeader(title = "More")
        }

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
        Text(
            text = "›",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}
