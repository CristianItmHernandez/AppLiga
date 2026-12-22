package com.hograna.liga.domain.usecase

import com.hograna.liga.data.local.entity.KnockoutTieEntity
import com.hograna.liga.data.repository.TournamentRepository
import javax.inject.Inject

sealed class InitializeBracketResult {
    object Success : InitializeBracketResult()
    object NotEnoughTeams : InitializeBracketResult()
    object AlreadyInitialized : InitializeBracketResult()
    data class InvalidSelection(val reason: String) : InitializeBracketResult()
    data class Error(val cause: Throwable) : InitializeBracketResult()
}

class InitializeKnockoutBracketUseCase @Inject constructor(
    private val repository: TournamentRepository
) {
    suspend fun invoke(
        teamIds: List<Long>,
        bracketSize: Int = teamIds.size,
        creationMode: String = "AUTO"
    ): InitializeBracketResult {
        if (bracketSize !in VALID_BRACKET_SIZES) {
            return InitializeBracketResult.InvalidSelection(
                "El tamaño de eliminatoria debe ser de 4, 8 o 16 equipos"
            )
        }
        if (teamIds.size < bracketSize) return InitializeBracketResult.NotEnoughTeams
        if (teamIds.size != bracketSize || teamIds.distinct().size != bracketSize) {
            return InitializeBracketResult.InvalidSelection(
                "Selecciona $bracketSize equipos distintos para iniciar las eliminatorias"
            )
        }

        return try {
            if (repository.getAllTiesSuspend().isNotEmpty()) {
                return InitializeBracketResult.AlreadyInitialized
            }
            val knownTeamIds = repository.getAllTeamsSuspend().map { it.id }.toSet()
            if (!knownTeamIds.containsAll(teamIds)) {
                return InitializeBracketResult.InvalidSelection("La selección contiene equipos no registrados")
            }

            val startingRound = bracketSize / 2
            val activeRounds = listOf(8, 4, 2, 1).filter { it <= startingRound }
            val ties = buildList {
                activeRounds.forEach { round ->
                    repeat(round) { slot ->
                        val firstRound = round == startingRound
                        add(
                            KnockoutTieEntity(
                                round = round,
                                slotIndex = slot,
                                teamAId = if (firstRound) teamIds[slot * 2] else null,
                                teamBId = if (firstRound) teamIds[slot * 2 + 1] else null
                            )
                        )
                    }
                }
            }
            val firstRoundTeams = ties
                .filter { it.round == startingRound }
                .map { requireNotNull(it.teamAId) to requireNotNull(it.teamBId) }
            repository.initializeBracket(ties, firstRoundTeams, creationMode = creationMode)
            InitializeBracketResult.Success
        } catch (error: Exception) {
            InitializeBracketResult.Error(error)
        }
    }

    companion object {
        val VALID_BRACKET_SIZES = setOf(4, 8, 16)

        /**
         * Pairs ranked teams as 1° vs N°, 2° vs (N-1)°, etc.
         */
        fun seedTopVsBottom(rankedTeamIds: List<Long>): List<Long> {
            val n = rankedTeamIds.size
            if (n < 2 || n % 2 != 0) return rankedTeamIds
            return buildList(n) {
                for (i in 0 until n / 2) {
                    add(rankedTeamIds[i])
                    add(rankedTeamIds[n - 1 - i])
                }
            }
        }
    }
}
