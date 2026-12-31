package com.eberjohns.memento.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eberjohns.memento.app.BuildConfig
import com.eberjohns.memento.app.feature.backup.BackupRoute
import com.eberjohns.memento.app.feature.home.HomeRoute
import com.eberjohns.memento.app.feature.more.MoreScreen
import com.eberjohns.memento.app.feature.notes.NoteDetailRoute
import com.eberjohns.memento.app.feature.notes.NotesListRoute
import com.eberjohns.memento.app.feature.search.SearchRoute
import com.eberjohns.memento.app.feature.trash.TrashRoute
import com.eberjohns.memento.designsystem.gallery.DesignGalleryScreen
import kotlinx.coroutines.launch

private enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Home(route = "home", label = "Home", icon = Icons.Default.Home),
    Notes(route = "notes", label = "Notes", icon = Icons.Default.Edit),
    More(route = "more", label = "More", icon = Icons.Default.Menu),
    Gallery(route = "gallery", label = "Gallery", icon = Icons.Default.Star),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeOsShell(
    deviceId: String?,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isSubRoute = currentDestination?.route?.startsWith("note/") == true ||
        currentDestination?.route == "trash" ||
        currentDestination?.route == "search" ||
        currentDestination?.route == "backup"
    val showSearchTopBar = currentDestination?.route == TopLevelDestination.Home.route ||
        currentDestination?.route == TopLevelDestination.Notes.route
    val visibleDestinations = if (BuildConfig.DEBUG) {
        TopLevelDestination.entries
    } else {
        listOf(TopLevelDestination.Home, TopLevelDestination.Notes, TopLevelDestination.More)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showSearchTopBar) {
                TopAppBar(
                    title = { Text("Memento") },
                    actions = {
                        IconButton(onClick = { navController.navigate("search") }) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search notes")
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (!isSubRoute) {
                NavigationBar {
                    visibleDestinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.Home.route) {
                HomeRoute(
                    onNoteClick = { noteId ->
                        navController.navigate("note/$noteId")
                    },
                )
            }
            composable(TopLevelDestination.Notes.route) {
                NotesListRoute(
                    onNoteClick = { noteId ->
                        navController.navigate("note/$noteId")
                    },
                )
            }
            composable(TopLevelDestination.More.route) {
                MoreScreen(
                    onOpenTrash = {
                        navController.navigate("trash")
                    },
                    onOpenBackup = {
                        navController.navigate("backup")
                    },
                    onShowMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                )
            }
            composable("backup") {
                BackupRoute(onBack = { navController.popBackStack() })
            }
            composable("search") {
                SearchRoute(
                    onBack = { navController.popBackStack() },
                    onNoteClick = { noteId -> navController.navigate("note/$noteId") },
                )
            }
            composable("trash") {
                TrashRoute(onBack = { navController.popBackStack() })
            }
            composable(
                route = "note/{noteId}",
                arguments = listOf(navArgument("noteId") { type = NavType.StringType }),
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getString("noteId") ?: return@composable
                NoteDetailRoute(
                    noteId = noteId,
                    onBack = { navController.popBackStack() },
                    onNoteDeleted = { _, undoAction ->
                        navController.popBackStack()
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "Note moved to trash",
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Long,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                undoAction()
                            }
                        }
                    },
                )
            }
            if (BuildConfig.DEBUG) {
                composable(TopLevelDestination.Gallery.route) {
                    DesignGalleryScreen()
                }
            }
        }
    }
}

@Composable
fun DatabaseRecoveryScreen(
    errorMessage: String,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Database Recovery",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error,
            )
            Text(
                text = "Memento could not open the local database safely. No data was deleted.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
