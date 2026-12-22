package com.hograna.liga.ui.matches

import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.TeamEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualMatchValidationTest {

    private val teams = listOf(
        TeamEntity(id = 1, name = "Local", leagueOrigin = "TEST", crestUri = "", captainName = ""),
        TeamEntity(id = 2, name = "Visitante", leagueOrigin = "TEST", crestUri = "", captainName = "")
    )

    @Test
    fun rejectsSameTeam() {
        val validation = validateManualMatch(
            matchdayInput = "1",
            homeTeamId = 1,
            awayTeamId = 1,
            teams = teams,
            regularMatches = emptyList(),
            existingMatchId = null
        )

        assertFalse(validation.isValid)
        assertEquals("Un equipo no puede jugar contra sí mismo", validation.homeTeamError)
        assertEquals("Un equipo no puede jugar contra sí mismo", validation.awayTeamError)
    }

    @Test
    fun rejectsTeamAlreadyScheduledInSameMatchday() {
        val existing = MatchEntity(
            id = 10,
            matchdayOrRound = 2,
            homeTeamId = 1,
            awayTeamId = 2,
            stage = "REGULAR",
            status = "PENDING"
        )

        val validation = validateManualMatch(
            matchdayInput = "2",
            homeTeamId = 1,
            awayTeamId = 3,
            teams = teams + TeamEntity(
                id = 3,
                name = "Tercero",
                leagueOrigin = "TEST",
                crestUri = "",
                captainName = ""
            ),
            regularMatches = listOf(existing),
            existingMatchId = null
        )

        assertFalse(validation.isValid)
        assertEquals(
            "El equipo Local ya juega en esta jornada",
            validation.duplicateTeamError
        )
    }

    @Test
    fun allowsEditingExistingMatchWithoutSelfConflict() {
        val existing = MatchEntity(
            id = 10,
            matchdayOrRound = 2,
            homeTeamId = 1,
            awayTeamId = 2,
            stage = "REGULAR",
            status = "PENDING"
        )

        val validation = validateManualMatch(
            matchdayInput = "2",
            homeTeamId = 1,
            awayTeamId = 2,
            teams = teams,
            regularMatches = listOf(existing),
            existingMatchId = existing.id
        )

        assertTrue(validation.isValid)
    }
}
