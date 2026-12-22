package com.hograna.liga.domain.usecase

import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.domain.model.StreakBadgeType
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FiveDotsStreakUseCaseTest {

    @Test
    fun emptyAndPartialResultsLeaveWhiteSlotsOnTheRight() {
        assertEquals(List(5) { null }, buildFiveDotsLeftToRight(emptyList()))

        val results = listOf(
            StreakBadgeType.WIN,
            StreakBadgeType.LOSS,
            StreakBadgeType.DRAW
        )
        assertEquals(
            listOf(
                StreakBadgeType.WIN,
                StreakBadgeType.LOSS,
                StreakBadgeType.DRAW,
                null,
                null
            ),
            buildFiveDotsLeftToRight(results)
        )
    }

    @Test
    fun streaksUseCompletedRegularMatchesInChronologicalOrderAndKeepTheLastFive() {
        val matches = listOf(
            completedMatch(id = 3, day = 3, home = 1, away = 2, homeGoals = 1, awayGoals = 1),
            completedMatch(id = 2, day = 2, home = 2, away = 1, homeGoals = 1, awayGoals = 0),
            completedMatch(id = 1, day = 1, home = 1, away = 2, homeGoals = 2, awayGoals = 0),
            completedMatch(id = 4, day = 4, home = 1, away = 2, homeGoals = 3, awayGoals = 0),
            completedMatch(id = 5, day = 5, home = 2, away = 1, homeGoals = 0, awayGoals = 1),
            completedMatch(id = 6, day = 6, home = 1, away = 2, homeGoals = 0, awayGoals = 1),
            completedMatch(
                id = 7,
                day = 7,
                home = 1,
                away = 2,
                homeGoals = 10,
                awayGoals = 0,
                status = "PENDING"
            ),
            completedMatch(
                id = 8,
                day = 8,
                home = 1,
                away = 2,
                homeGoals = 10,
                awayGoals = 0,
                stage = "KNOCKOUT"
            )
        )

        val streaks = GetTeamStreaksUseCase().invoke(matches)

        assertEquals(
            listOf(
                StreakBadgeType.LOSS,
                StreakBadgeType.DRAW,
                StreakBadgeType.WIN,
                StreakBadgeType.WIN,
                StreakBadgeType.LOSS
            ),
            buildFiveDotsLeftToRight(streaks.getValue(1))
        )
    }

    private fun completedMatch(
        id: Long,
        day: Int,
        home: Long,
        away: Long,
        homeGoals: Int,
        awayGoals: Int,
        status: String = "COMPLETED",
        stage: String = "REGULAR"
    ) = MatchEntity(
        id = id,
        stage = stage,
        matchdayOrRound = day,
        homeTeamId = home,
        awayTeamId = away,
        status = status,
        homeGoals = homeGoals,
        awayGoals = awayGoals
    )
}
