package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class MatchMode(
    val displayName: String,
    val shortName: String,
    val description: String
) {
    BATTLE_ROYALE(
        displayName = "Battle Royale",
        shortName = "Battle Royale",
        description = "20 & 48 player full-map classic drop lobbies with kill & placement prizes"
    ),
    CLASH_SQUAD(
        displayName = "Clash Squad",
        shortName = "Clash Squad",
        description = "Fast 1vs1, 2vs2, 3vs3 & 4vs4 round-based tactical arena battles"
    ),
    LONE_WOLF(
        displayName = "Lone Wolf",
        shortName = "Lone Wolf",
        description = "High-intensity 1vs1 & 2vs2 Iron Cage gunfight duels"
    ),
    BR_SURVIVAL(
        displayName = "Battle Royale Survival",
        shortName = "BR Survival",
        description = "Zone-survival endurance matches rewarding last-circle placement"
    );

    companion object {
        fun fromKey(key: String): MatchMode =
            entries.firstOrNull { it.name == key } ?: BATTLE_ROYALE
    }
}

@Entity(
    tableName = "players",
    indices = [Index(value = ["usernameLower"], unique = true)]
)
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val freeFireGameName: String,
    val username: String,
    val usernameLower: String,
    val phoneNumber: String,
    val passwordSalt: String,
    val passwordHash: String,
    val coinBalance: Int = 500,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val modeKey: String,
    val formatLabel: String,
    val slotUnitLabel: String,
    val maxSlots: Int,
    val filledSlots: Int,
    val entryFee: Int,
    val winningPrize: Int,
    val runnerUpPrize: Int,
    val perKillPrize: Int,
    val mapName: String,
    val scheduleLabel: String,
    val roomId: String,
    val roomPassword: String,
    val rulesSummary: String,
    val isFeatured: Boolean = false
)

@Entity(
    tableName = "registrations",
    indices = [Index(value = ["playerId", "tournamentId"], unique = true)]
)
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val playerId: Long,
    val tournamentId: String,
    val assignedSlotNumber: Int,
    val squadNote: String,
    val entryFeePaid: Int,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val playerId: Long,
    val title: String,
    val amountDelta: Int,
    val createdAt: Long = System.currentTimeMillis()
)

data class RegistrationWithTournament(
    @Embedded val registration: RegistrationEntity,
    @Relation(
        parentColumn = "tournamentId",
        entityColumn = "id"
    )
    val tournament: TournamentEntity
)
