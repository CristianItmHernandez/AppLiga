package com.hograna.liga.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hograna.liga.domain.model.StreakBadgeType
import com.hograna.liga.domain.usecase.buildFiveDotsLeftToRight

@Composable
fun FiveDotsStreakRow(
    results: List<StreakBadgeType>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        buildFiveDotsLeftToRight(results).forEach { result ->
            val color = when (result) {
                StreakBadgeType.WIN -> Color(0xFF16A34A)
                StreakBadgeType.LOSS -> Color(0xFFEF4444)
                StreakBadgeType.DRAW -> Color(0xFF64748B)
                null -> Color.White
            }
            val description = when (result) {
                StreakBadgeType.WIN -> "Victoria"
                StreakBadgeType.LOSS -> "Derrota"
                StreakBadgeType.DRAW -> "Empate"
                null -> "Sin partido jugado"
            }
            Box(
                modifier = Modifier
                    .size(15.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, if (result == null) Color(0xFFCBD5E1) else color, CircleShape)
                    .semantics { contentDescription = description }
            )
        }
    }
}
