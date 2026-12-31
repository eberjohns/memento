package com.eberjohns.memento.app.feature.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.eberjohns.memento.core.repository.SearchAndTagRepository
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(LifeOsSpacing.md),
        verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.sm),
    ) {
        Text("More", style = MaterialTheme.typography.titleLarge)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenBackup),
        ) {
            Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                Text("Backup & Restore", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Export or restore a .memento archive",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenTrash),
        ) {
            Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                Text("Trash", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Restore deleted notes or empty trash",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    scope.launch {
                        searchAndTagRepository.rebuildSearchIndex()
                        onShowMessage("Search index rebuilt")
                    }
                },
        ) {
            Column(modifier = Modifier.padding(LifeOsSpacing.md)) {
                Text("Rebuild search index", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Re-index all active notes into FTS5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
