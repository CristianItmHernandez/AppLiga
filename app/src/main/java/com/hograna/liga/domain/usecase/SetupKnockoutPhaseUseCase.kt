package com.hograna.liga.domain.usecase

import javax.inject.Inject

/**
 * V4 spec entry point for configuring knockout phase (minimum 4 teams: 4, 8, or 16)
 * seeded by standings (1° vs N°), random draw, or manual pairing.
 */
class SetupKnockoutPhaseUseCase @Inject constructor(
    private val delegate: InitializeKnockoutBracketUseCase
) {
    suspend operator fun invoke(
        teamIds: List<Long>,
        bracketSize: Int = teamIds.size,
        creationMode: String = "AUTO"
    ): InitializeBracketResult =
        delegate.invoke(teamIds = teamIds, bracketSize = bracketSize, creationMode = creationMode)
}
