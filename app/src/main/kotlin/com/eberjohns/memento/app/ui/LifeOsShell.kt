package com.eberjohns.memento.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.eberjohns.memento.app.feature.diary.DiaryRoute
import com.eberjohns.memento.app.feature.home.HomeRoute
import com.eberjohns.memento.app.feature.more.MoreScreen
import com.eberjohns.memento.app.feature.notes.NoteDetailRoute
import com.eberjohns.memento.app.feature.notes.NotesListRoute
import com.eberjohns.memento.app.feature.plan.PlanRoute
import com.eberjohns.memento.app.feature.plan.PlanViewModel
import com.eberjohns.memento.app.feature.search.SearchRoute
import com.eberjohns.memento.app.feature.trash.TrashRoute
import com.eberjohns.memento.designsystem.gallery.DesignGalleryScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Home(route = "home", label = "Home", icon = Icons.Default.Home),
    Notes(route = "notes", label = "Notes", icon = Icons.Default.Edit),
    Plan(route = "plan", label = "Plan", icon = Icons.Default.DateRange),
    Diary(route = "diary", label = "Diary", icon = Icons.Default.Star),
    More(route = "more", label = "More", icon = Icons.Default.Menu),
    Gallery(route = "gallery", label = "Gallery", icon = Icons.Default.Star),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeOsShell(
    deviceId: String?,
    sharedProposalTick: Int = 0,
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
        listOf(
            TopLevelDestination.Home,
            TopLevelDestination.Notes,
            TopLevelDestination.Plan,
            TopLevelDestination.Diary,
            TopLevelDestination.More,
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val planViewModel: PlanViewModel = koinViewModel()

    LaunchedEffect(sharedProposalTick) {
        if (sharedProposalTick > 0) {
            planViewModel.onSelectSubTab(1)
            navController.navigate(TopLevelDestination.Plan.route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            snackbarHostState.showSnackbar("Shared event ready to review in Plan -> Calendar")
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showSearchTopBar) {
                Column {
                    TopAppBar(
                        title = { Text("Memento", style = MaterialTheme.typography.titleLarge) },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                        actions = {
                            IconButton(onClick = { navController.navigate("search") }) {
                                Icon(imageVector = Icons.Default.Search, contentDescription = "Search notes")
                            }
                        },
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        bottomBar = {
            if (!isSubRoute) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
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
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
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
            composable(TopLevelDestination.Plan.route) {
                PlanRoute(viewModel = planViewModel)
            }
            composable(TopLevelDestination.Diary.route) {
                DiaryRoute()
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
