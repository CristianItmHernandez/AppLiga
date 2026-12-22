package com.hograna.liga.ui.matches

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.hograna.liga.data.local.AppDatabase
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity
import com.hograna.liga.data.repository.TournamentRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class V5MatchdayDeletionTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TournamentRepository

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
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
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun deletesVideosEventsMatchesAndByesForMatchday() = runTest {
        val homeTeamId = repository.insertTeam(
            TeamEntity(
                name = "Local",
                leagueOrigin = "TEST",
                crestUri = "",
                captainName = ""
            )
        )
        val awayTeamId = repository.insertTeam(
            TeamEntity(
                name = "Visitante",
                leagueOrigin = "TEST",
                crestUri = "",
                captainName = ""
            )
        )
        val matchId = repository.insertMatch(
            MatchEntity(
                stage = "REGULAR",
                matchdayOrRound = 2,
                homeTeamId = homeTeamId,
                awayTeamId = awayTeamId
            )
        )
        repository.insertMatch(
            MatchEntity(
                stage = "REGULAR",
                matchdayOrRound = 2,
                homeTeamId = homeTeamId,
                isBye = true
            )
        )
        repository.replacePlayerEvents(
            matchId,
            listOf(
                MatchPlayerEventEntity(
                    matchId = matchId,
                    teamId = homeTeamId,
                    playerName = "Jugador",
                    eventType = "GOAL",
                    count = 1
                )
            )
        )
        repository.insertVideo(
            VideoHighlightEntity(
                matchId = matchId,
                scoringTeamId = homeTeamId,
                homeTeamName = "Local",
                awayTeamName = "Visitante",
                scoreSummary = "1 - 0",
                scorersList = "Jugador",
                videoSourceType = "GOOGLE_DRIVE",
                videoUrlOrUri = "https://drive.google.com/file/d/test"
            )
        )

        repository.deleteMatchday(2)

        assertTrue(repository.getMatchesByMatchday(2).isEmpty())
        assertTrue(repository.getPlayerEventsForMatchSuspend(matchId).isEmpty())
        assertTrue(repository.getAllVideos().first().isEmpty())
    }
}
