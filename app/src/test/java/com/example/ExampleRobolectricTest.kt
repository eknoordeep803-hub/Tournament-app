package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ArenaDatabase
import com.example.data.local.MatchMode
import com.example.data.local.SeedCatalog
import com.example.data.local.SessionPreferences
import com.example.data.repository.ArenaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: ArenaDatabase
    private lateinit var repository: ArenaRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ArenaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ArenaRepository(db.tournamentDao(), SessionPreferences(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Booyah Arena`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Booyah Arena", appName)
    }

    @Test
    fun `seed catalog covers all four match modes and requested slot formats`() {
        val modes = SeedCatalog.tournaments.map { MatchMode.fromKey(it.modeKey) }.toSet()
        assertEquals(
            setOf(
                MatchMode.BATTLE_ROYALE,
                MatchMode.CLASH_SQUAD,
                MatchMode.LONE_WOLF,
                MatchMode.BR_SURVIVAL
            ),
            modes
        )

        val brFormats = SeedCatalog.tournaments
            .filter { it.modeKey == MatchMode.BATTLE_ROYALE.name }
            .map { it.formatLabel }
            .toSet()
        assertEquals(setOf("20 Players", "48 Players"), brFormats)

        val csFormats = SeedCatalog.tournaments
            .filter { it.modeKey == MatchMode.CLASH_SQUAD.name }
            .map { it.formatLabel }
            .toSet()
        assertEquals(setOf("1vs1", "2vs2", "3vs3", "4vs4"), csFormats)

        val lwFormats = SeedCatalog.tournaments
            .filter { it.modeKey == MatchMode.LONE_WOLF.name }
            .map { it.formatLabel }
            .toSet()
        assertEquals(setOf("1vs1", "2vs2"), lwFormats)
    }

    @Test
    fun `sign up login and join leave tournament updates coins and slots`() = runTest {
        val signUpResult = repository.signUp(
            freeFireGameName = "SK_SABIR_BOSS",
            username = "sabir_ff",
            phoneNumber = "9876543210",
            password = "secret123"
        )
        assertTrue(signUpResult.isSuccess)
        val player = signUpResult.getOrNull()
        assertNotNull(player)
        assertEquals(500, player!!.coinBalance)

        repository.logout()
        val loginFail = repository.login("sabir_ff", "wrongpass")
        assertTrue(loginFail.isFailure)

        val loginSuccess = repository.login("sabir_ff", "secret123")
        assertTrue(loginSuccess.isSuccess)

        val joinResult = repository.joinTournament(player.id, "cs_2v2_duo", "RAISTAR_FF")
        assertTrue(joinResult.isSuccess)

        val updatedPlayer = db.tournamentDao().getPlayerById(player.id)!!
        assertEquals(440, updatedPlayer.coinBalance)

        val registrations = repository.observePlayerRegistrations(player.id).first()
        assertEquals(1, registrations.size)

        val leaveResult = repository.leaveTournament(player.id, "cs_2v2_duo")
        assertTrue(leaveResult.isSuccess)

        val refundedPlayer = db.tournamentDao().getPlayerById(player.id)!!
        assertEquals(500, refundedPlayer.coinBalance)
    }
}
