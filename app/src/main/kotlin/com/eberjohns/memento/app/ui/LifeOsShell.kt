package com.eberjohns.memento.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.eberjohns.memento.app.feature.notes.NoteDetailRoute
import com.eberjohns.memento.app.feature.notes.NotesListRoute
import com.eberjohns.memento.app.feature.plan.CalendarRoute
import com.eberjohns.memento.app.feature.plan.HabitsRoute
import com.eberjohns.memento.app.feature.plan.PlanViewModel
import com.eberjohns.memento.app.feature.search.SearchRoute
import com.eberjohns.memento.app.feature.settings.SettingsScreen
import com.eberjohns.memento.app.feature.trash.TrashRoute
import com.eberjohns.memento.designsystem.gallery.DesignGalleryScreen
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class TopLevelTab(
    val label: String,
    val icon: ImageVector,
) {
    Home(label = "Home", icon = Icons.Default.Home),
    Notes(label = "Notes", icon = Icons.Default.Edit),
    Calendar(label = "Calendar", icon = Icons.Default.DateRange),
    Habits(label = "Habits", icon = Icons.Default.CheckCircle),
    Diary(label = "Diary", icon = Icons.Default.Star),
}

@Composable
fun LifeOsShell(
    deviceId: String?,
    sharedProposalTick: Int = 0,
    requestedTab: String? = null,
    requestedTabTick: Int = 0,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isMainRoute = currentRoute == null || currentRoute == "main"

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { TopLevelTab.entries.size })
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val planViewModel: PlanViewModel = koinViewModel()

    LaunchedEffect(sharedProposalTick) {
        if (sharedProposalTick > 0) {
            navController.popBackStack("main", inclusive = false)
            pagerState.animateScrollToPage(TopLevelTab.Calendar.ordinal)
            snackbarHostState.showSnackbar("Shared event ready in Calendar")
        }
    }

    LaunchedEffect(requestedTabTick) {
        if (requestedTabTick > 0 && requestedTab != null) {
            val targetPage = when (requestedTab) {
                "home" -> TopLevelTab.Home.ordinal
                "notes" -> TopLevelTab.Notes.ordinal
                "calendar" -> TopLevelTab.Calendar.ordinal
                "habits" -> TopLevelTab.Habits.ordinal
                "diary" -> TopLevelTab.Diary.ordinal
                else -> TopLevelTab.Home.ordinal
            }
            navController.popBackStack("main", inclusive = false)
            pagerState.animateScrollToPage(targetPage)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isMainRoute) {
                Column {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        modifier = Modifier.height(64.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        TopLevelTab.entries.forEachIndexed { index, tab ->
                            val selected = pagerState.currentPage == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Color.Transparent,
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
            startDestination = "main",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("main") {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    when (TopLevelTab.entries[page]) {
                        TopLevelTab.Home -> HomeRoute(
                            onNoteClick = { noteId -> navController.navigate("note/$noteId") },
                            onSearchClick = { navController.navigate("search") },
                            onOpenSettings = { navController.navigate("settings") },
                        )
                        TopLevelTab.Notes -> NotesListRoute(
                            onNoteClick = { noteId -> navController.navigate("note/$noteId") },
                            onSearchClick = { navController.navigate("search") },
                            onOpenSettings = { navController.navigate("settings") },
                        )
                        TopLevelTab.Calendar -> CalendarRoute(
                            onOpenSettings = { navController.navigate("settings") },
                            viewModel = planViewModel,
                        )
                        TopLevelTab.Habits -> HabitsRoute(
                            onOpenSettings = { navController.navigate("settings") },
                            viewModel = planViewModel,
                        )
                        TopLevelTab.Diary -> DiaryRoute(
                            onOpenSettings = { navController.navigate("settings") },
                        )
                    }
                }
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenTrash = { navController.navigate("trash") },
                    onOpenBackup = { navController.navigate("backup") },
                    onOpenGallery = { navController.navigate("gallery") },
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
                composable("gallery") {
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
                style = MaterialTheme.typography.titleLarge,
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
