package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PlayerEntity::class,
        TournamentEntity::class,
        RegistrationEntity::class,
        WalletTxEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ArenaDatabase : RoomDatabase() {
    abstract fun tournamentDao(): TournamentDao

    companion object {
        @Volatile
        private var INSTANCE: ArenaDatabase? = null

        fun getInstance(context: Context): ArenaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ArenaDatabase::class.java,
                    "booyah_arena.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun ensureSeeded(dao: TournamentDao) {
            if (dao.countTournaments() == 0) {
                dao.insertTournaments(SeedCatalog.tournaments)
            }
        }

        fun seedAsync(context: Context) {
            val db = getInstance(context)
            CoroutineScope(Dispatchers.IO).launch {
                ensureSeeded(db.tournamentDao())
            }
        }
    }
}

object SeedCatalog {
    val tournaments: List<TournamentEntity> = listOf(
        // BATTLE ROYALE — 20 & 48 Player Slots
        TournamentEntity(
            id = "br_20_bermuda",
            title = "Bermuda Blitz 20",
            modeKey = MatchMode.BATTLE_ROYALE.name,
            formatLabel = "20 Players",
            slotUnitLabel = "Players",
            maxSlots = 20,
            filledSlots = 14,
            entryFee = 30,
            winningPrize = 420,
            runnerUpPrize = 120,
            perKillPrize = 10,
            mapName = "Bermuda",
            scheduleLabel = "Today · 8:00 PM",
            roomId = "FFBR-84210",
            roomPassword = "BOOYAH20",
            rulesSummary = "20-player rapid Battle Royale drop. Solo/Duo scoring, no team-up, emulators prohibited.",
            isFeatured = true
        ),
        TournamentEntity(
            id = "br_48_grand",
            title = "Bermuda Grand Cup 48",
            modeKey = MatchMode.BATTLE_ROYALE.name,
            formatLabel = "48 Players",
            slotUnitLabel = "Players",
            maxSlots = 48,
            filledSlots = 39,
            entryFee = 50,
            winningPrize = 1600,
            runnerUpPrize = 450,
            perKillPrize = 20,
            mapName = "Bermuda Remastered",
            scheduleLabel = "Today · 9:15 PM",
            roomId = "FFBR-99412",
            roomPassword = "GRAND48",
            rulesSummary = "Full 48-player lobby championship. Booyah + per-kill bonus payouts. Room opens 10 mins early.",
            isFeatured = true
        ),
        TournamentEntity(
            id = "br_20_purgatory",
            title = "Purgatory Rush 20",
            modeKey = MatchMode.BATTLE_ROYALE.name,
            formatLabel = "20 Players",
            slotUnitLabel = "Players",
            maxSlots = 20,
            filledSlots = 9,
            entryFee = 20,
            winningPrize = 280,
            runnerUpPrize = 80,
            perKillPrize = 5,
            mapName = "Purgatory",
            scheduleLabel = "Today · 10:00 PM",
            roomId = "FFBR-51209",
            roomPassword = "RUSH20",
            rulesSummary = "Fast-paced 20-player Purgatory lobby. Default gun properties enabled, zero third-party tools.",
            isFeatured = false
        ),
        TournamentEntity(
            id = "br_48_kalahari",
            title = "Kalahari Pro Scrim 48",
            modeKey = MatchMode.BATTLE_ROYALE.name,
            formatLabel = "48 Players",
            slotUnitLabel = "Players",
            maxSlots = 48,
            filledSlots = 31,
            entryFee = 100,
            winningPrize = 3200,
            runnerUpPrize = 900,
            perKillPrize = 35,
            mapName = "Kalahari",
            scheduleLabel = "Tomorrow · 7:30 PM",
            roomId = "FFBR-77831",
            roomPassword = "PRO48",
            rulesSummary = "High-stakes 48-player pro lobby. High-tier prize pool for 1st, 2nd, and frag leaders.",
            isFeatured = false
        ),

        // CLASH SQUAD — 1vs1, 2vs2, 3vs3, 4vs4
        TournamentEntity(
            id = "cs_1v1_duel",
            title = "CS 1vs1 Headshot Duel",
            modeKey = MatchMode.CLASH_SQUAD.name,
            formatLabel = "1vs1",
            slotUnitLabel = "Teams",
            maxSlots = 2,
            filledSlots = 1,
            entryFee = 40,
            winningPrize = 75,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Bermuda · Factory",
            scheduleLabel = "Starting in 20m",
            roomId = "FFCS-10192",
            roomPassword = "ONEV1",
            rulesSummary = "1vs1 Clash Squad custom room. Limited ammo OFF, 7 rounds, Desert Eagle & M1887 allowed.",
            isFeatured = true
        ),
        TournamentEntity(
            id = "cs_2v2_duo",
            title = "CS 2vs2 Duo Clash",
            modeKey = MatchMode.CLASH_SQUAD.name,
            formatLabel = "2vs2",
            slotUnitLabel = "Teams",
            maxSlots = 2,
            filledSlots = 1,
            entryFee = 60,
            winningPrize = 110,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Bermuda · Clock Tower",
            scheduleLabel = "Today · 8:45 PM",
            roomId = "FFCS-22048",
            roomPassword = "DUO2V2",
            rulesSummary = "2vs2 Duo Clash Squad. Enter your duo partner IGN when joining. Best of 13 rounds.",
            isFeatured = false
        ),
        TournamentEntity(
            id = "cs_3v3_trio",
            title = "CS 3vs3 Trio Skirmish",
            modeKey = MatchMode.CLASH_SQUAD.name,
            formatLabel = "3vs3",
            slotUnitLabel = "Teams",
            maxSlots = 2,
            filledSlots = 0,
            entryFee = 90,
            winningPrize = 165,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Purgatory · Brasilia",
            scheduleLabel = "Today · 9:30 PM",
            roomId = "FFCS-33104",
            roomPassword = "TRIO3V3",
            rulesSummary = "3vs3 tactical squad clash. Character skills ON, no grenade spam on round 1.",
            isFeatured = false
        ),
        TournamentEntity(
            id = "cs_4v4_squad",
            title = "CS 4vs4 Full Squad War",
            modeKey = MatchMode.CLASH_SQUAD.name,
            formatLabel = "4vs4",
            slotUnitLabel = "Teams",
            maxSlots = 2,
            filledSlots = 1,
            entryFee = 120,
            winningPrize = 225,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Bermuda · Observatory",
            scheduleLabel = "Today · 10:15 PM",
            roomId = "FFCS-44890",
            roomPassword = "SQUAD4V4",
            rulesSummary = "4vs4 Full Clash Squad tournament match. Winner takes full team prize pool.",
            isFeatured = true
        ),

        // LONE WOLF — 1vs1 & 2vs2
        TournamentEntity(
            id = "lw_1v1_cage",
            title = "Lone Wolf 1vs1 Iron Cage",
            modeKey = MatchMode.LONE_WOLF.name,
            formatLabel = "1vs1",
            slotUnitLabel = "Players",
            maxSlots = 2,
            filledSlots = 1,
            entryFee = 25,
            winningPrize = 45,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Iron Cage",
            scheduleLabel = "Starting in 15m",
            roomId = "FFLW-11904",
            roomPassword = "WOLF1",
            rulesSummary = "1vs1 Lone Wolf fast cage duel. Alternating weapon picks, first to 5 round wins.",
            isFeatured = false
        ),
        TournamentEntity(
            id = "lw_2v2_fangs",
            title = "Lone Wolf 2vs2 Twin Fangs",
            modeKey = MatchMode.LONE_WOLF.name,
            formatLabel = "2vs2",
            slotUnitLabel = "Teams",
            maxSlots = 2,
            filledSlots = 0,
            entryFee = 50,
            winningPrize = 92,
            runnerUpPrize = 0,
            perKillPrize = 0,
            mapName = "Iron Cage",
            scheduleLabel = "Today · 9:00 PM",
            roomId = "FFLW-22765",
            roomPassword = "WOLF2",
            rulesSummary = "2vs2 Lone Wolf duo duel. Tight cover arena, zero heal-spamming outside final zone.",
            isFeatured = false
        ),

        // BATTLE ROYALE SURVIVAL MATCH — 20 & 48 Player Slots
        TournamentEntity(
            id = "brs_20_survival",
            title = "Zone Survivor 20 Match",
            modeKey = MatchMode.BR_SURVIVAL.name,
            formatLabel = "20 Players",
            slotUnitLabel = "Players",
            maxSlots = 20,
            filledSlots = 12,
            entryFee = 35,
            winningPrize = 500,
            runnerUpPrize = 150,
            perKillPrize = 5,
            mapName = "Bermuda · Survival",
            scheduleLabel = "Today · 8:30 PM",
            roomId = "FFSV-20554",
            roomPassword = "SURV20",
            rulesSummary = "Battle Royale Survival Match: placement points weighted 2x. Outlast all 20 survivors.",
            isFeatured = false
        ),
        TournamentEntity(
            id = "brs_48_survival",
            title = "Final Circle Survival 48",
            modeKey = MatchMode.BR_SURVIVAL.name,
            formatLabel = "48 Players",
            slotUnitLabel = "Players",
            maxSlots = 48,
            filledSlots = 35,
            entryFee = 80,
            winningPrize = 2700,
            runnerUpPrize = 750,
            perKillPrize = 10,
            mapName = "Nexterra · Survival",
            scheduleLabel = "Tomorrow · 8:00 PM",
            roomId = "FFSV-48901",
            roomPassword = "SURV48",
            rulesSummary = "48-player Survival Match championship. High-damage late zones, top 3 placement rewards.",
            isFeatured = true
        )
    )
}
