package com.hograna.liga.ui.matches

import androidx.compose.runtime.Composable
import com.hograna.liga.data.local.entity.MatchEntity

/**
 * V4 spec entry point for editing match scores, scorers, assisters, single goalkeeper per team,
 * cards, fouls, and decimal MVP rating.
 */
@Composable
fun MatchEditFormSheet(
    match: MatchEntity,
    viewModel: MatchesViewModel,
    onDismiss: () -> Unit
) {
    MatchDetailSheet(
        match = match,
        viewModel = viewModel,
        onDismiss = onDismiss
    )
}
