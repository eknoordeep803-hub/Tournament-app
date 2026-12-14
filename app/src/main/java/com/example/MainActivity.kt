package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PlayerEntity
import com.example.data.local.TournamentEntity
import com.example.ui.components.MatchDetailSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.theme.BooyahArenaTheme
import com.example.ui.viewmodel.ArenaViewModel
import com.example.ui.viewmodel.AuthState
import kotlinx.coroutines.launch

private enum class ArenaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TOURNAMENTS(
        labelRes = R.string.nav_tournaments,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tournaments"
    ),
    MY_SLOTS(
        labelRes = R.string.nav_my_matches,
        selectedIcon = Icons.Filled.ConfirmationNumber,
        unselectedIcon = Icons.Outlined.ConfirmationNumber,
        testTag = "nav_my_slots"
    ),
    PROFILE(
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            BooyahArenaTheme {
                BooyahArenaApp()
            }
        }
    }
}

@Composable
fun BooyahArenaApp() {
    val context = LocalContext.current
    val viewModel: ArenaViewModel = viewModel(
        factory = ArenaViewModel.factory(context)
    )
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        AuthState.Unauthenticated -> {
            AuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onClearError = viewModel::clearAuthError,
                onLogin = viewModel::login,
                onSignUp = viewModel::signUp
            )
        }
        is AuthState.Authenticated -> {
            AuthenticatedArenaShell(
                player = state.player,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun AuthenticatedArenaShell(
    player: PlayerEntity,
    viewModel: ArenaViewModel
) {
    val tournaments by viewModel.filteredTournaments.collectAsStateWithLifecycle()
    val allTournaments by viewModel.allTournaments.collectAsStateWithLifecycle()
    val registrations by viewModel.registrations.collectAsStateWithLifecycle()
    val walletTransactions by viewModel.walletTransactions.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(ArenaTab.TOURNAMENTS) }
    var selectedTournamentId by rememberSaveable { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (currentTab != ArenaTab.TOURNAMENTS) {
        BackHandler {
            currentTab = ArenaTab.TOURNAMENTS
        }
    }

    val registrationsByTournamentId = remember(registrations) {
        registrations.associate { it.tournament.id to it.registration }
    }

    val selectedTournament: TournamentEntity? = remember(selectedTournamentId, allTournaments) {
        selectedTournamentId?.let { id -> allTournaments.firstOrNull { it.id == id } }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        ArenaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    if (tab == ArenaTab.MY_SLOTS && registrations.isNotEmpty()) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("${registrations.size}")
                                                }
                                            }
                                        ) {
                                            Icon(iconVector, contentDescription = stringResource(tab.labelRes))
                                        }
                                    } else {
                                        Icon(iconVector, contentDescription = stringResource(tab.labelRes))
                                    }
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        ArenaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    val iconVector = if (selected) tab.selectedIcon else tab.unselectedIcon
                                    Icon(iconVector, contentDescription = stringResource(tab.labelRes))
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentTab) {
                        ArenaTab.TOURNAMENTS -> TournamentsScreen(
                            player = player,
                            tournaments = tournaments,
                            registrationsByTournamentId = registrationsByTournamentId,
                            filterState = filterState,
                            onSelectMode = viewModel::selectMode,
                            onSelectFormat = viewModel::selectFormat,
                            onSearchChange = viewModel::updateSearchQuery,
                            onTournamentClick = { selectedTournamentId = it.id },
                            onClaimBonusClick = viewModel::claimBonusCoins
                        )
                        ArenaTab.MY_SLOTS -> MyMatchesScreen(
                            registrations = registrations,
                            onBrowseClick = { currentTab = ArenaTab.TOURNAMENTS },
                            onMatchClick = { selectedTournamentId = it.id },
                            onCopyMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                        ArenaTab.PROFILE -> ProfileScreen(
                            player = player,
                            joinedCount = registrations.size,
                            transactions = walletTransactions,
                            onClaimBonus = viewModel::claimBonusCoins,
                            onLogout = viewModel::logout
                        )
                    }
                }
            }
        }
    }

    selectedTournament?.let { tournament ->
        MatchDetailSheet(
            tournament = tournament,
            registration = registrationsByTournamentId[tournament.id],
            playerIgn = player.freeFireGameName,
            playerCoins = player.coinBalance,
            onDismiss = { selectedTournamentId = null },
            onJoin = { squadNote ->
                viewModel.joinTournament(tournament.id, squadNote)
            },
            onLeave = {
                viewModel.leaveTournament(tournament.id)
            },
            onCopyMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
    }
}
