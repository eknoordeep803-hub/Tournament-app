package com.example.data.repository

import com.example.data.local.ArenaDatabase
import com.example.data.local.PlayerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.RegistrationWithTournament
import com.example.data.local.SessionPreferences
import com.example.data.local.TournamentDao
import com.example.data.local.TournamentEntity
import com.example.data.local.WalletTxEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class ArenaRepository(
    private val dao: TournamentDao,
    private val sessionPreferences: SessionPreferences
) {
    suspend fun ensureSeeded() {
        ArenaDatabase.ensureSeeded(dao)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeActivePlayer(): Flow<PlayerEntity?> =
        sessionPreferences.activePlayerIdFlow.flatMapLatest { id ->
            if (id == null) flowOf(null) else dao.observePlayer(id)
        }

    fun observeTournaments(): Flow<List<TournamentEntity>> = dao.observeTournaments()

    fun observePlayerRegistrations(playerId: Long): Flow<List<RegistrationWithTournament>> =
        dao.observePlayerRegistrations(playerId)

    fun observeWalletTransactions(playerId: Long): Flow<List<WalletTxEntity>> =
        dao.observeWalletTransactions(playerId)

    suspend fun signUp(
        freeFireGameName: String,
        username: String,
        phoneNumber: String,
        password: String
    ): Result<PlayerEntity> {
        val ign = freeFireGameName.trim()
        val handle = username.trim()
        val digits = phoneNumber.filter { it.isDigit() }

        if (ign.length < 2) {
            return Result.failure(IllegalArgumentException("Enter your Free Fire Game Name (min 2 chars)."))
        }
        if (handle.length < 3 || handle.contains(" ")) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 characters with no spaces."))
        }
        if (digits.length < 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        val normalized = handle.lowercase()
        if (dao.getPlayerByUsername(normalized) != null) {
            return Result.failure(IllegalArgumentException("Username '$handle' is already registered. Try logging in."))
        }

        return try {
            ensureSeeded()
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(password, salt)
            val entity = PlayerEntity(
                freeFireGameName = ign,
                username = handle,
                usernameLower = normalized,
                phoneNumber = digits,
                passwordSalt = salt,
                passwordHash = hash,
                coinBalance = 500
            )
            val newId = dao.insertPlayer(entity)
            val created = entity.copy(id = newId)
            dao.insertWalletTransaction(
                WalletTxEntity(
                    playerId = newId,
                    title = "Welcome Arena Bonus",
                    amountDelta = 500
                )
            )
            sessionPreferences.setActivePlayerId(newId)
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, password: String): Result<PlayerEntity> {
        val handle = username.trim()
        if (handle.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both username and password."))
        }
        val player = dao.getPlayerByUsername(handle.lowercase())
            ?: return Result.failure(IllegalArgumentException("No player found with username '$handle'."))
        if (!PasswordHasher.verify(password, player.passwordSalt, player.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        ensureSeeded()
        sessionPreferences.setActivePlayerId(player.id)
        return Result.success(player)
    }

    suspend fun logout() {
        sessionPreferences.clearActivePlayer()
    }

    suspend fun joinTournament(
        playerId: Long,
        tournamentId: String,
        squadNote: String
    ): Result<RegistrationEntity> {
        return try {
            val registration = dao.atomicJoinTournament(playerId, tournamentId, squadNote)
            Result.success(registration)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun leaveTournament(
        playerId: Long,
        tournamentId: String
    ): Result<Unit> {
        return try {
            dao.atomicLeaveTournament(playerId, tournamentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimBonusCoins(playerId: Long, amount: Int = 200): Result<Int> {
        return try {
            dao.adjustPlayerCoins(playerId, amount)
            dao.insertWalletTransaction(
                WalletTxEntity(
                    playerId = playerId,
                    title = "Daily Practice Coin Refill",
                    amountDelta = amount
                )
            )
            Result.success(amount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
