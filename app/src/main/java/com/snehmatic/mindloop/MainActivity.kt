package com.snehmatic.mindloop

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.core.MindloopEvent
import com.snehmatic.mindloop.ui.components.ConfettiOverlay
import com.snehmatic.mindloop.ui.components.MilestoneDialog
import com.snehmatic.mindloop.ui.components.QuickDumpSheet
import com.snehmatic.mindloop.ui.screens.DumpsScreen
import com.snehmatic.mindloop.ui.screens.FocusScreen
import com.snehmatic.mindloop.ui.screens.HabitDetailScreen
import com.snehmatic.mindloop.ui.screens.HabitsScreen
import com.snehmatic.mindloop.ui.screens.HomeScreen
import com.snehmatic.mindloop.ui.screens.IntentScreen
import com.snehmatic.mindloop.ui.screens.JournalScreen
import com.snehmatic.mindloop.ui.screens.MoreScreen
import com.snehmatic.mindloop.ui.screens.NotesScreen
import com.snehmatic.mindloop.ui.screens.SettingsScreen
import com.snehmatic.mindloop.ui.screens.SummaryScreen
import com.snehmatic.mindloop.ui.screens.TasksScreen
import com.snehmatic.mindloop.ui.screens.VoidScreen
import com.snehmatic.mindloop.ui.theme.MindloopTheme
import com.snehmatic.mindloop.ui.theme.Orange500
import com.snehmatic.mindloop.ui.theme.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("mindloop_ui", Context.MODE_PRIVATE)
        val initialMode = runCatching {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.DARK.name) ?: ThemeMode.DARK.name)
        }.getOrDefault(ThemeMode.DARK)

        val startDest = intent?.getStringExtra("navigate_to") ?: "home"
        setContent {
            var themeMode by remember { mutableStateOf(initialMode) }
            MindloopTheme(themeMode = themeMode) {
                MindloopRoot(
                    startDestination = startDest,
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        prefs.edit().putString("theme_mode", mode.name).apply()
                    },
                )
            }
        }
    }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    NavTab("home", "Home", Icons.Rounded.Home),
    NavTab("focus", "Focus", Icons.Rounded.Bolt),
    NavTab("tasks", "Tasks", Icons.Rounded.Checklist),
    NavTab("habits", "Habits", Icons.Rounded.Repeat),
    NavTab("more", "More", Icons.Rounded.GridView),
)

@Composable
private fun MindloopRoot(
    startDestination: String,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var refreshSignal by remember { mutableIntStateOf(0) }
    var confettiKey by remember { mutableIntStateOf(0) }
    var showMilestone by remember { mutableStateOf(false) }
    var showQuickDump by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        MindloopBridge.events.collect { event ->
            when (event) {
                MindloopEvent.Confetti -> confettiKey++
                MindloopEvent.Milestone -> showMilestone = true
                is MindloopEvent.Toast -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (showBottomBar) {
                    FloatingActionButton(
                        onClick = { showQuickDump = true },
                        containerColor = Orange500,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Quick Dump")
                    }
                }
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable("home") {
                    HomeScreen(
                        refreshSignal = refreshSignal,
                        onNavigateToFocus = { navController.navigate("focus") },
                        onNavigateToIntent = { navController.navigate("intent") },
                        onNavigateToTasks = { navController.navigate("tasks") },
                        onNavigateToHabits = { navController.navigate("habits") },
                    )
                }
                composable("focus") { FocusScreen(refreshSignal = refreshSignal) }
                composable("tasks") { TasksScreen(refreshSignal = refreshSignal) }
                composable("habits") {
                    HabitsScreen(
                        refreshSignal = refreshSignal,
                        onOpenHabit = { id -> navController.navigate("habit/$id") },
                    )
                }
                composable(
                    route = "habit/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { entry ->
                    val id = entry.arguments?.getLong("id") ?: 0L
                    HabitDetailScreen(habitId = id, onBack = { navController.popBackStack() })
                }
                composable("more") {
                    MoreScreen(
                        onOpenIntent = { navController.navigate("intent") },
                        onOpenJournal = { navController.navigate("journal") },
                        onOpenNotes = { navController.navigate("notes") },
                        onOpenVoid = { navController.navigate("void") },
                        onOpenSummary = { navController.navigate("summary") },
                        onOpenDumps = { navController.navigate("dumps") },
                        onOpenSettings = { navController.navigate("settings") },
                    )
                }
                composable("intent") {
                    IntentScreen(refreshSignal = refreshSignal, onBack = { navController.popBackStack() })
                }
                composable("journal") { JournalScreen(onBack = { navController.popBackStack() }) }
                composable("notes") { NotesScreen(onBack = { navController.popBackStack() }) }
                composable("void") { VoidScreen(onExit = { navController.popBackStack() }) }
                composable("summary") { SummaryScreen(onBack = { navController.popBackStack() }) }
                composable("dumps") {
                    DumpsScreen(refreshSignal = refreshSignal, onBack = { navController.popBackStack() })
                }
                composable("settings") {
                    SettingsScreen(
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        onBack = { navController.popBackStack() },
                        onDataChanged = { refreshSignal++ },
                    )
                }
            }
        }

        ConfettiOverlay(triggerKey = confettiKey, onFinished = { confettiKey = 0 })

        if (showMilestone) {
            MilestoneDialog(onDismiss = { showMilestone = false })
        }

        if (showQuickDump) {
            QuickDumpSheet(
                onDismiss = { showQuickDump = false },
                onSubmit = { text ->
                    showQuickDump = false
                    scope.launch {
                        MindloopBridge.createDump(text)
                            .onSuccess {
                                MindloopBridge.emitToast("Captured quick dump!")
                                refreshSignal++
                            }
                            .onFailure { MindloopBridge.emitToast(it.message ?: "Failed", true) }
                    }
                },
            )
        }
    }
}
