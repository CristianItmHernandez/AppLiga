package com.hograna.liga.ui.teams

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * V4 two-step add-team modal sheet entry point (`STEP_1_SELECT_CLUB` -> `STEP_2_ENTER_DETAILS` with `imePadding()`).
 */
@Composable
fun AddTeamTwoStepSheet(
    onDismiss: () -> Unit,
    viewModel: AddTeamViewModel = hiltViewModel()
) {
    AddTeamModalSheet(onDismiss = onDismiss, viewModel = viewModel)
}
