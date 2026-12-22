package com.hograna.liga.domain.usecase

import javax.inject.Inject

/**
 * V4 spec entry point delegating to [GenerateMatchdayUseCase] for automatic fair-bye matchday draws.
 */
class GenerateAutoMatchdayUseCase @Inject constructor(
    private val delegate: GenerateMatchdayUseCase
) {
    suspend operator fun invoke(matchday: Int): GenerateMatchdayUseCase.Result =
        delegate.invoke(matchday)
}
