package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ArenaDatabase
import com.example.data.local.MatchMode
import com.example.data.local.PlayerEntity
import com.example.data.local.RegistrationWithTournament
import com.example.data.local.SessionPreferences
import com.example.data.local.TournamentEntity
import com.example.data.local.WalletTxEntity
import com.example.data.repository.ArenaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthState {
    data object Loading : AuthState
    data object Unauthenticated : AuthState
    data class Authenticated(val player: PlayerEntity) : AuthState
}

data class ArenaFilterState(
    val selectedMode: MatchMode? = null,
    val selectedFormat: String? = null,
    val searchQuery: String = ""
)

class ArenaViewModel(
    private val repository: ArenaRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val authState: StateFlow<AuthState> = repository.observeActivePlayer()
        .map { player ->
            if (player == null) AuthState.Unauthenticated
            else AuthState.Authenticated(player)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AuthState.Loading
        )

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _filterState = MutableStateFlow(ArenaFilterState())
    val filterState: StateFlow<ArenaFilterState> = _filterState.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val allTournaments: StateFlow<List<TournamentEntity>> = repository.observeTournaments()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val filteredTournaments: StateFlow<List<TournamentEntity>> = combine(
        allTournaments,
        _filterState
    ) { list, filter ->
        list.filter { item ->
            val modeMatches = filter.selectedMode == null || item.modeKey == filter.selectedMode.name
            val formatMatches = filter.selectedFormat == null || item.formatLabel == filter.selectedFormat
            val query = filter.searchQuery.trim()
            val queryMatches = query.isBlank() ||
                item.title.contains(query, ignoreCase = true) ||
                item.mapName.contains(query, ignoreCase = true) ||
                item.formatLabel.contains(query, ignoreCase = true)
            modeMatches && formatMatches && queryMatches
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val registrations: StateFlow<List<RegistrationWithTournament>> = repository.observeActivePlayer()
        .flatMapLatest { player ->
            if (player == null) flowOf(emptyList())
            else repository.observePlayerRegistrations(player.id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val walletTransactions: StateFlow<List<WalletTxEntity>> = repository.observeActivePlayer()
        .flatMapLatest { player ->
            if (player == null) flowOf(emptyList())
            else repository.observeWalletTransactions(player.id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun clearAuthError() {
        _authError.value = null
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = repository.login(username, password)
            _authLoading.value = false
            result.onFailure { error ->
                _authError.value = error.message ?: "Unable to login."
            }
        }
    }

    fun signUp(
        freeFireGameName: String,
        username: String,
        phoneNumber: String,
        password: String
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = repository.signUp(freeFireGameName, username, phoneNumber, password)
            _authLoading.value = false
            result.onFailure { error ->
                _authError.value = error.message ?: "Unable to create account."
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _authError.value = null
            repository.logout()
        }
    }

    fun selectMode(mode: MatchMode?) {
        _filterState.value = _filterState.value.copy(
            selectedMode = mode,
            selectedFormat = null
        )
    }

    fun selectFormat(format: String?) {
        val current = _filterState.value.selectedFormat
        _filterState.value = _filterState.value.copy(
            selectedFormat = if (current == format) null else format
        )
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun joinTournament(tournamentId: String, squadNote: String) {
        val player = (authState.value as? AuthState.Authenticated)?.player ?: return
        viewModelScope.launch {
            val result = repository.joinTournament(player.id, tournamentId, squadNote)
            result.onSuccess { reg ->
                _events.emit("Slot #${reg.assignedSlotNumber} confirmed! Room ID unlocked.")
            }.onFailure { error ->
                _events.emit(error.message ?: "Could not join match.")
            }
        }
    }

    fun leaveTournament(tournamentId: String) {
        val player = (authState.value as? AuthState.Authenticated)?.player ?: return
        viewModelScope.launch {
            val result = repository.leaveTournament(player.id, tournamentId)
            result.onSuccess {
                _events.emit("Left match. Entry fee refunded to your wallet.")
            }.onFailure { error ->
                _events.emit(error.message ?: "Could not leave match.")
            }
        }
    }

    fun claimBonusCoins() {
        val player = (authState.value as? AuthState.Authenticated)?.player ?: return
        viewModelScope.launch {
            val result = repository.claimBonusCoins(player.id, 200)
            result.onSuccess { added ->
                _events.emit("+$added Arena Coins added to your wallet!")
            }.onFailure {
                _events.emit("Unable to claim bonus right now.")
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    val db = ArenaDatabase.getInstance(appContext)
                    val prefs = SessionPreferences(appContext)
                    val repo = ArenaRepository(db.tournamentDao(), prefs)
                    return ArenaViewModel(repo) as T
                }
            }
    }
}
