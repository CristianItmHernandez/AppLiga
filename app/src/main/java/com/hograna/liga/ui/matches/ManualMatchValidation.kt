package com.hograna.liga.ui.matches

import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.TeamEntity

data class ManualMatchValidation(
    val matchdayError: String? = null,
    val homeTeamError: String? = null,
    val awayTeamError: String? = null,
    val duplicateTeamError: String? = null
) {
    val isValid: Boolean
        get() = matchdayError == null &&
            homeTeamError == null &&
            awayTeamError == null &&
            duplicateTeamError == null
}

fun validateManualMatch(
    matchdayInput: String,
    homeTeamId: Long?,
    awayTeamId: Long?,
    teams: List<TeamEntity>,
    regularMatches: List<MatchEntity>,
    existingMatchId: Long?
): ManualMatchValidation {
    val matchday = matchdayInput.toIntOrNull()
    val matchdayError = if (matchday == null || matchday <= 0) "Campo obligatorio" else null
    val homeTeamError = if (homeTeamId == null) "Campo obligatorio" else null
    val awayTeamError = if (awayTeamId == null) "Campo obligatorio" else null

    if (homeTeamId != null && awayTeamId != null && homeTeamId == awayTeamId) {
        return ManualMatchValidation(
            matchdayError = matchdayError,
            homeTeamError = "Un equipo no puede jugar contra sí mismo",
            awayTeamError = "Un equipo no puede jugar contra sí mismo"
        )
    }

    val duplicateTeamId = if (matchday != null) {
        regularMatches.firstOrNull { match ->
            match.id != existingMatchId &&
                match.matchdayOrRound == matchday &&
                !match.isBye &&
                (match.homeTeamId == homeTeamId || match.awayTeamId == homeTeamId ||
                    match.homeTeamId == awayTeamId || match.awayTeamId == awayTeamId)
        }?.let { match ->
            when {
                match.homeTeamId == homeTeamId || match.awayTeamId == homeTeamId -> homeTeamId
                match.homeTeamId == awayTeamId || match.awayTeamId == awayTeamId -> awayTeamId
                else -> null
            }
        }
    } else {
        null
    }

    val duplicateTeamError = duplicateTeamId?.let { teamId ->
        val teamName = teams.firstOrNull { it.id == teamId }?.name ?: "Equipo"
        "El equipo $teamName ya juega en esta jornada"
    }

    return ManualMatchValidation(
        matchdayError = matchdayError,
        homeTeamError = homeTeamError,
        awayTeamError = awayTeamError,
        duplicateTeamError = duplicateTeamError
    )
}
