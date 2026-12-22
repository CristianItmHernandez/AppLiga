package com.hograna.liga.core.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.hograna.liga.data.local.AppDatabase
import com.hograna.liga.data.local.entity.KnockoutTieEntity
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity
import com.hograna.liga.domain.model.StreakBadgeType
import com.hograna.liga.domain.usecase.GetTeamStreaksUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TournamentBackupRoundTripTest {

    private lateinit var database: AppDatabase
    private lateinit var backupManager: TournamentBackupManager

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        backupManager = TournamentBackupManager(context, database)
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun roundTripRestoresTournamentAndOnlyDriveVideos() = runTest {
        val homeTeam = TeamEntity(
            id = 1,
            name = "Home FC",
            leagueOrigin = "UCL",
            crestUri = "crest-home",
            captainName = "Captain Home"
        )
        val awayTeam = TeamEntity(
            id = 2,
            name = "Away FC",
            leagueOrigin = "UEL",
            crestUri = "crest-away",
            captainName = "Captain Away"
        )
        val match = MatchEntity(
            id = 10,
            stage = "REGULAR",
            matchdayOrRound = 1,
            homeTeamId = homeTeam.id,
            awayTeamId = awayTeam.id,
            status = "COMPLETED",
            homeGoals = 2,
            awayGoals = 1,
            mvpPlayerName = "MVP Player",
            mvpRating = 9.9
        )
        val driveVideo = VideoHighlightEntity(
            matchId = match.id,
            scoringTeamId = homeTeam.id,
            scorerName = "Forward",
            homeTeamName = homeTeam.name,
            awayTeamName = awayTeam.name,
            scoreSummary = "2 - 1",
            scorersList = "Forward",
            videoSourceType = "GOOGLE_DRIVE",
            videoUrlOrUri = "https://drive.google.com/uc?export=download&id=drive-file"
        )
        val localVideo = driveVideo.copy(
            id = 0,
            videoSourceType = "LOCAL_URI",
            videoUrlOrUri = "content://local/video"
        )

        database.teamDao().insertTeams(listOf(homeTeam, awayTeam))
        database.knockoutTieDao().insertTie(
            KnockoutTieEntity(
                id = 20,
                round = 8,
                slotIndex = 0,
                teamAId = homeTeam.id,
                teamBId = awayTeam.id
            )
        )
        database.matchDao().insertMatch(match)
        database.matchDao().insertPlayerEvents(
            listOf(
                MatchPlayerEventEntity(
                    matchId = match.id,
                    teamId = homeTeam.id,
                    playerName = "Forward",
                    eventType = "GOAL",
                    count = 2
                )
            )
        )
        database.videoHistoryDao().insertVideo(driveVideo)
        database.videoHistoryDao().insertVideo(localVideo)

        val export = backupManager.exportToJsonString()
        val payload = Json.decodeFromString<TournamentBackupPayload>(export)
        assertEquals(1, payload.driveVideoHighlights.size)
        assertEquals("GOOGLE_DRIVE", payload.driveVideoHighlights.single().videoSourceType)
        assertFalse(export.contains("content://local/video"))

        database.teamDao().insertTeam(
            TeamEntity(
                id = 3,
                name = "Temporary FC",
                leagueOrigin = "CUSTOM",
                crestUri = "crest-temp",
                captainName = "Temporary Captain"
            )
        )
        val summary = backupManager.importFromJsonString(export)

        assertEquals(2, summary.teams)
        assertEquals(1, summary.matches)
        assertEquals(1, summary.playerEvents)
        assertEquals(1, summary.knockoutTies)
        assertEquals(1, summary.driveVideos)
        assertEquals(2, database.teamDao().getAllTeamsSuspend().size)
        assertEquals(1, database.videoHistoryDao().getAllVideosSuspend().size)
        assertEquals("MVP Player", database.matchDao().getMatchById(match.id)?.mvpPlayerName)
        assertEquals(1, database.knockoutTieDao().getAllTiesSuspend().size)
        assertEquals(
            3,
            database.standingsDao().getStandings().first().single { it.teamId == homeTeam.id }.points
        )
        assertEquals(
            2,
            database.statsDao().getTopScorers().first().single().total
        )
        assertEquals(
            StreakBadgeType.WIN,
            GetTeamStreaksUseCase()
                .invoke(database.matchDao().getAllMatchesSuspend())
                .getValue(homeTeam.id)
                .single()
        )
        assertTrue(database.videoHistoryDao().getAllVideosSuspend().single().matchId == match.id)
    }
}
