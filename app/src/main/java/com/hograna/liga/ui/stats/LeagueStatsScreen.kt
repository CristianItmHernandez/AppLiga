package com.hograna.liga.ui.stats

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun LeagueStatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    HogRanaStatsScreen(viewModel = viewModel)
}
