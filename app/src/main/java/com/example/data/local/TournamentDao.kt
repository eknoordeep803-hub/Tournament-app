package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {

    @Query("SELECT * FROM players WHERE id = :playerId LIMIT 1")
    fun observePlayer(playerId: Long): Flow<PlayerEntity?>

    @Query("SELECT * FROM players WHERE id = :playerId LIMIT 1")
    suspend fun getPlayerById(playerId: Long): PlayerEntity?

    @Query("SELECT * FROM players WHERE usernameLower = :usernameLower LIMIT 1")
    suspend fun getPlayerByUsername(usernameLower: String): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlayer(player: PlayerEntity): Long

    @Query("UPDATE players SET coinBalance = coinBalance + :delta WHERE id = :playerId")
    suspend fun adjustPlayerCoins(playerId: Long, delta: Int)

    @Query("SELECT * FROM tournaments ORDER BY isFeatured DESC, entryFee ASC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :tournamentId LIMIT 1")
    suspend fun getTournamentById(tournamentId: String): TournamentEntity?

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun countTournaments(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTournaments(tournaments: List<TournamentEntity>)

    @Query("UPDATE tournaments SET filledSlots = filledSlots + :delta WHERE id = :tournamentId")
    suspend fun adjustFilledSlots(tournamentId: String, delta: Int)

    @Transaction
    @Query("SELECT * FROM registrations WHERE playerId = :playerId ORDER BY joinedAt DESC")
    fun observePlayerRegistrations(playerId: Long): Flow<List<RegistrationWithTournament>>

    @Query("SELECT * FROM registrations WHERE playerId = :playerId AND tournamentId = :tournamentId LIMIT 1")
    suspend fun getRegistration(playerId: Long, tournamentId: String): RegistrationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRegistration(registration: RegistrationEntity): Long

    @Query("DELETE FROM registrations WHERE id = :registrationId")
    suspend fun deleteRegistrationById(registrationId: Long)

    @Query("SELECT * FROM wallet_transactions WHERE playerId = :playerId ORDER BY createdAt DESC LIMIT 30")
    fun observeWalletTransactions(playerId: Long): Flow<List<WalletTxEntity>>

    @Insert
    suspend fun insertWalletTransaction(tx: WalletTxEntity)

    @Transaction
    suspend fun atomicJoinTournament(
        playerId: Long,
        tournamentId: String,
        squadNote: String
    ): RegistrationEntity {
        val player = getPlayerById(playerId)
            ?: throw IllegalStateException("Player account not found.")
        val tournament = getTournamentById(tournamentId)
            ?: throw IllegalStateException("Tournament not found.")
        val existing = getRegistration(playerId, tournamentId)
        if (existing != null) {
            throw IllegalStateException("You already reserved Slot #${existing.assignedSlotNumber}.")
        }
        if (tournament.filledSlots >= tournament.maxSlots) {
            throw IllegalStateException("All ${tournament.maxSlots} ${tournament.slotUnitLabel} are full.")
        }
        if (player.coinBalance < tournament.entryFee) {
            throw IllegalStateException("Insufficient coins. Need ${tournament.entryFee} coins to enter.")
        }

        val assignedSlot = tournament.filledSlots + 1
        adjustPlayerCoins(playerId, -tournament.entryFee)
        adjustFilledSlots(tournamentId, 1)

        val registration = RegistrationEntity(
            playerId = playerId,
            tournamentId = tournamentId,
            assignedSlotNumber = assignedSlot,
            squadNote = squadNote.trim(),
            entryFeePaid = tournament.entryFee
        )
        val regId = insertRegistration(registration)
        insertWalletTransaction(
            WalletTxEntity(
                playerId = playerId,
                title = "Joined ${tournament.title} (${tournament.formatLabel})",
                amountDelta = -tournament.entryFee
            )
        )
        return registration.copy(id = regId)
    }

    @Transaction
    suspend fun atomicLeaveTournament(
        playerId: Long,
        tournamentId: String
    ) {
        val existing = getRegistration(playerId, tournamentId)
            ?: throw IllegalStateException("Registration not found.")
        val tournament = getTournamentById(tournamentId)
        deleteRegistrationById(existing.id)
        adjustFilledSlots(tournamentId, -1)
        adjustPlayerCoins(playerId, existing.entryFeePaid)
        insertWalletTransaction(
            WalletTxEntity(
                playerId = playerId,
                title = "Refund: ${tournament?.title ?: "Tournament"}",
                amountDelta = existing.entryFeePaid
            )
        )
    }
}
