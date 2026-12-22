package com.hograna.liga.domain.model

enum class StreakBadgeType {
    WIN,
    DRAW,
    LOSS;

    fun toDotColor(): StreakDotColor = when (this) {
        WIN -> StreakDotColor.GREEN
        LOSS -> StreakDotColor.RED
        DRAW -> StreakDotColor.GRAY
    }
}

enum class StreakDotColor {
    WHITE,
    GREEN,
    RED,
    GRAY
}

data class TeamFiveDotsStreak(
    val teamId: Long,
    val fiveDotsLeftToRight: List<StreakDotColor> = List(5) { StreakDotColor.WHITE }
)
