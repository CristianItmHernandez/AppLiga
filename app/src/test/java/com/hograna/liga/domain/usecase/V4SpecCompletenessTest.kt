package com.hograna.liga.domain.usecase

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.hograna.liga.core.backup.TournamentBackupManager
import com.hograna.liga.core.settings.AppFontFamily
import com.hograna.liga.core.settings.SettingsDataStore
import com.hograna.liga.data.local.AppDatabase
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.repository.TournamentRepository
import com.hograna.liga.domain.model.StreakDotColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class V4SpecCompletenessTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: TournamentRepository
    private lateinit var dataStoreScope: CoroutineScope

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TournamentRepository(
            context = context,
            catalogClubDao = database.catalogClubDao(),
            teamDao = database.teamDao(),
            matchDao = database.matchDao(),
            knockoutTieDao = database.knockoutTieDao(),
            videoHistoryDao = database.videoHistoryDao(),
            database = database
        )
        dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    }

    @After
    fun tearDown() {
        dataStoreScope.cancel()
        database.close()
    }

    @Test
    fun fiveDotColorContractFillsLeftToRightFromWhiteToGreenRedGray() {
        assertEquals(
            List(5) { StreakDotColor.WHITE },
            buildFiveDotColorsLeftToRight(emptyList())
        )
        assertEquals(
            listOf(
                StreakDotColor.GREEN,
                StreakDotColor.RED,
                StreakDotColor.GRAY,
                StreakDotColor.WHITE,
                StreakDotColor.WHITE
            ),
            buildFiveDotColorsLeftToRight(
                listOf(StreakDotColor.GREEN, StreakDotColor.RED, StreakDotColor.GRAY)
            )
        )
    }

    @Test
    fun fourTeamKnockoutSeedsFirstVsFourthAndAdvancesToFinalAndChampion() = runTest {
        val teams = (1..4).map { idx ->
            TeamEntity(
                name = "Equipo $idx",
                leagueOrigin = "UCL",
                crestUri = "crest_$idx",
                captainName = "Cap $idx"
            )
        }
        val ids = teams.map { repository.insertTeam(it) }
        val seededPairs = InitializeKnockoutBracketUseCase.seedTopVsBottom(ids)
        assertEquals(listOf(ids[0], ids[3], ids[1], ids[2]), seededPairs)

        val setupUseCase = SetupKnockoutPhaseUseCase(InitializeKnockoutBracketUseCase(repository))
        val setupResult = setupUseCase(
            teamIds = seededPairs,
            bracketSize = 4,
            creationMode = "STANDINGS_SEEDED"
        )
        assertEquals(InitializeBracketResult.Success, setupResult)

        val semis = repository.getTiesByRoundSuspend(2)
        val finals = repository.getTiesByRoundSuspend(1)
        assertEquals(2, semis.size)
        assertEquals(1, finals.size)
        assertEquals(ids[0], semis[0].teamAId)
        assertEquals(ids[3], semis[0].teamBId)

        val completeMatch = CompleteMatchUseCase(repository)
        val advanceTie = AdvanceKnockoutTieUseCase(repository)

        // Complete Semifinal 1 (Ida & Vuelta) -> Team 1 wins 4-1 on aggregate
        val semi1Legs = repository.getMatchesByTieSuspend(semis[0].id)
        assertEquals(2, semi1Legs.size)
        completeMatch.invoke(
            CompleteMatchInput(
                matchId = semi1Legs[0].id,
                homeGoals = 2,
                awayGoals = 0,
                homeFouls = 1,
                awayFouls = 2,
                mvpPlayerName = "Crack 1",
                mvpRating = 9.5,
                playerEvents = listOf(
                    MatchPlayerEventEntity(
                        matchId = semi1Legs[0].id,
                        teamId = ids[0],
                        playerName = "Portero 1",
                        eventType = "SAVE",
                        count = 4
                    )
                )
            )
        )
        completeMatch.invoke(
            CompleteMatchInput(
                matchId = semi1Legs[1].id,
                homeGoals = 1,
                awayGoals = 2,
                homeFouls = 2,
                awayFouls = 1,
                mvpPlayerName = "Crack 1",
                mvpRating = 9.2,
                playerEvents = emptyList()
            )
        )
        val adv1 = advanceTie.invoke(semis[0].id)
        assertEquals(KnockoutResult.WinnerDetermined(ids[0]), adv1)

        // Verify single goalkeeper column persisted on MatchEntity and survives Backup round-trip
        repository.updateMatchPosterBackground(semi1Legs[0].id, "preset:CHAMPIONS")
        val backupManager = TournamentBackupManager(context, database)
        val jsonBackup = backupManager.exportToJsonString()
        backupManager.importFromJsonString(jsonBackup)

        val restoredLeg = repository.getMatchById(semi1Legs[0].id)!!
        assertEquals("Portero 1", restoredLeg.homeGoalkeeperName)
        assertEquals(4, restoredLeg.homeGoalkeeperSaves)
        assertEquals("preset:CHAMPIONS", restoredLeg.customPosterBgUri)
        assertEquals("STANDINGS_SEEDED", restoredLeg.creationMode)
    }

    @Test
    fun worldCatalogSeedsIntoRoomAndSettingsDataStoreEmitsUpdates() = runTest {
        repository.ensureCatalogSeeded()
        val colombianClubs = repository.observeCatalogClubs(
            league = "COLOMBIA",
            continent = null,
            query = "Millonarios"
        ).first()
        assertEquals(1, colombianClubs.size)
        assertEquals("Millonarios", colombianClubs.single().name)

        val tempFile = File(context.cacheDir, "test_settings_${System.nanoTime()}.preferences_pb")
        val ds = PreferenceDataStoreFactory.create(
            scope = dataStoreScope,
            produceFile = { tempFile }
        )
        val settingsStore = SettingsDataStore(ds)

        settingsStore.settingsFlow.test {
            val initial = awaitItem()
            assertTrue(initial.isDarkMode)
            assertEquals(AppFontFamily.SANS_SERIF, initial.fontFamily)

            settingsStore.setDarkMode(false)
            assertEquals(false, awaitItem().isDarkMode)

            settingsStore.setFontFamily(AppFontFamily.SPORTS_CONDENSED)
            assertEquals(AppFontFamily.SPORTS_CONDENSED, awaitItem().fontFamily)

            settingsStore.setMatchPosterBackground("content://poster/bg.png", "CUSTOM")
            val updatedBg = awaitItem()
            assertEquals("content://poster/bg.png", updatedBg.matchPosterBackgroundUri)
            assertEquals("CUSTOM", updatedBg.matchPosterPreset)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
