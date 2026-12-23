package com.hograna.liga.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.hograna.liga.R
import com.hograna.liga.ui.matches.MatchesTabsScreen
import com.hograna.liga.ui.settings.SettingsModalSheet
import com.hograna.liga.ui.standings.FullStreakHistorySheet
import com.hograna.liga.ui.standings.StandingsScreen
import com.hograna.liga.ui.stats.LeagueStatsScreen
import com.hograna.liga.ui.teams.AddTeamTwoStepSheet
import com.hograna.liga.ui.theme.Background
import com.hograna.liga.ui.theme.ErrorRed
import com.hograna.liga.ui.theme.GreenNeon
import com.hograna.liga.ui.theme.TextDisabled
import com.hograna.liga.ui.videos.VideoHistoryScreen

private enum class AppDestination(val route: String) {
    MATCHES("matches"),
    STANDINGS("standings"),
    STATS("stats"),
    VIDEOS("videos")
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MainScaffoldWithFab() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val colors = MaterialTheme.colorScheme

    var showAddTeamSheet by rememberSaveable { mutableStateOf(false) }
    var showStreakHistorySheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showBackupMenu by remember { mutableStateOf(false) }

    val backupViewModel: TournamentBackupViewModel = hiltViewModel()
    val backupState by backupViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let(backupViewModel::export)
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let(backupViewModel::import)
    }

    LaunchedEffect(backupState.message) {
        backupState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            backupViewModel.dismissMessage()
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = { showStreakHistorySheet = true }) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Historial de rachas",
                            tint = colors.primary
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ajustes",
                            tint = colors.onSurface
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { showBackupMenu = true },
                            enabled = !backupState.isWorking
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Más opciones",
                                tint = colors.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showBackupMenu,
                            onDismissRequest = { showBackupMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Exportar datos (respaldo)") },
                                onClick = {
                                    showBackupMenu = false
                                    exportLauncher.launch("liga_alfa_bravo_backup.json")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Importar datos (restaurar)") },
                                onClick = {
                                    showBackupMenu = false
                                    importLauncher.launch(
                                        arrayOf("application/json", "text/*")
                                    )
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colors.surface
                )
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (backupState.isError) ErrorRed else colors.surface,
                    contentColor = colors.onSurface
                )
            }
        },
        bottomBar = {
            Box {
                NavigationBar(
                    containerColor = colors.surface,
                    tonalElevation = Dp(0f)
                ) {
                    NavigationBarItem(
                        selected = currentRoute == AppDestination.STANDINGS.route,
                        onClick = {
                            navController.navigate(AppDestination.STANDINGS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_standings)) },
                        colors = navBarItemColors()
                    )

                    NavigationBarItem(
                        selected = currentRoute == AppDestination.MATCHES.route,
                        onClick = {
                            navController.navigate(AppDestination.MATCHES.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.SportsScore, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_matches)) },
                        colors = navBarItemColors()
                    )

                    NavigationBarItem(
                        selected = false,
                        onClick = {},
                        icon = {},
                        enabled = false,
                        colors = navBarItemColors()
                    )

                    NavigationBarItem(
                        selected = currentRoute == AppDestination.STATS.route,
                        onClick = {
                            navController.navigate(AppDestination.STATS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_stats)) },
                        colors = navBarItemColors()
                    )

                    NavigationBarItem(
                        selected = currentRoute == AppDestination.VIDEOS.route,
                        onClick = {
                            navController.navigate(AppDestination.VIDEOS.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_videos)) },
                        colors = navBarItemColors()
                    )
                }

                FloatingActionButton(
                    onClick = { showAddTeamSheet = true },
                    modifier = Modifier.align(Alignment.TopCenter),
                    containerColor = GreenNeon,
                    contentColor = Background
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_team))
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.STANDINGS.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.STANDINGS.route) { StandingsScreen() }
            composable(AppDestination.MATCHES.route) { MatchesTabsScreen() }
            composable(AppDestination.STATS.route) { LeagueStatsScreen() }
            composable(AppDestination.VIDEOS.route) { VideoHistoryScreen() }
        }
    }

    if (showAddTeamSheet) {
        AddTeamTwoStepSheet(onDismiss = { showAddTeamSheet = false })
    }
    if (showStreakHistorySheet) {
        FullStreakHistorySheet(onDismiss = { showStreakHistorySheet = false })
    }
    if (showSettingsSheet) {
        SettingsModalSheet(onDismiss = { showSettingsSheet = false })
    }
}

@Composable
private fun navBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = GreenNeon,
    selectedTextColor = GreenNeon,
    indicatorColor = GreenNeon.copy(alpha = 0.12f),
    unselectedIconColor = TextDisabled,
    unselectedTextColor = TextDisabled
)
