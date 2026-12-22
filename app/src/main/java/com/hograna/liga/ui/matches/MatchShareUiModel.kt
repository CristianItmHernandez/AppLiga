package com.hograna.liga.ui.matches

data class StatEntry(val playerName: String, val count: Int)

data class MatchShareUiModel(
    val tournamentName: String,
    val tournamentLogo: String? = null,
    val homeTeamName: String,
    val homeBadge: String? = null,
    val awayTeamName: String,
    val awayBadge: String? = null,
    val homeScore: Int,
    val awayScore: Int,
    val homeScorers: List<StatEntry>,
    val awayScorers: List<StatEntry>,
    val homeAssists: List<StatEntry>,
    val awayAssists: List<StatEntry>,
    val homeSaves: List<StatEntry>,
    val awaySaves: List<StatEntry>,
    val mvpName: String,
    val mvpRating: Double
)
