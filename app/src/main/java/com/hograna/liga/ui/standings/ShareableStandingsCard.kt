package com.hograna.liga.ui.standings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hograna.liga.domain.model.StandingsSharePayload
import com.hograna.liga.domain.model.StandingWithStreakUiModel
import com.hograna.liga.domain.model.StreakBadgeType
import com.hograna.liga.domain.usecase.buildFiveDotsLeftToRight
import com.hograna.liga.ui.theme.Background
import com.hograna.liga.ui.theme.CardBackground
import com.hograna.liga.ui.theme.GoldAccent
import com.hograna.liga.ui.theme.GreenNeon
import com.hograna.liga.ui.theme.SurfaceVariant
import com.hograna.liga.ui.theme.TextPrimary
import com.hograna.liga.ui.theme.TextSecondary

@Composable
fun ShareableStandingsCard(
    payload: StandingsSharePayload,
    modifier: Modifier = Modifier
) {
    val topTen = payload.topTenTable.take(10)
    val podium = payload.topThreePodium.take(3)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Background, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "🏆 ${payload.tournamentTitle} - Tabla Oficial (Top 10)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "CLASIFICACIÓN GENERAL",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = GreenNeon,
            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
        )

        if (podium.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    val ordered = if (podium.size >= 3) {
                        listOfNotNull(
                            podium.getOrNull(1),
                            podium.getOrNull(0),
                            podium.getOrNull(2)
                        )
                    } else {
                        podium
                    }
                    ordered.forEach { item ->
                        SharePodiumSlot(item = item)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceVariant, RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("#", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.width(20.dp))
            Text("Equipo", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.weight(1f))
            listOf("PJ", "G", "E", "P", "Pts").forEach { col ->
                Text(
                    text = col,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(22.dp)
                )
            }
            Text(
                text = "Últimos 5",
                fontSize = 9.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(84.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        topTen.forEachIndexed { index, row ->
            ShareStandingRowItem(index = index, row = row)
        }
    }
}

@Composable
private fun SharePodiumSlot(item: StandingWithStreakUiModel) {
    val isFirst = item.position == 1
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (isFirst) {
            Text("👑", fontSize = 18.sp)
        }
        AsyncImage(
            model = item.crestUri,
            contentDescription = item.teamName,
            modifier = Modifier
                .size(if (isFirst) 56.dp else 44.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Fit
        )
        Text(
            text = item.teamName,
            fontSize = if (isFirst) 12.sp else 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${item.position}° · ${item.points} pts",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GoldAccent
        )
    }
}

@Composable
private fun ShareStandingRowItem(index: Int, row: StandingWithStreakUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(
                if (index % 2 == 0) CardBackground else Background,
                RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${row.position}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            modifier = Modifier.width(20.dp)
        )
        AsyncImage(
            model = row.crestUri,
            contentDescription = row.teamName,
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Fit
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = row.teamName,
            fontSize = 12.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        listOf(row.played, row.won, row.drawn, row.lost).forEach { value ->
            Text(
                text = "$value",
                fontSize = 11.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(22.dp)
            )
        }
        Text(
            text = "${row.points}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GreenNeon,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(22.dp)
        )
        Row(
            modifier = Modifier.width(84.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            buildFiveDotsLeftToRight(row.lastFiveStreak).forEach { badge ->
                ShareStreakDot(badge)
            }
        }
    }
}

@Composable
private fun ShareStreakDot(result: StreakBadgeType?) {
    val bgColor = when (result) {
        StreakBadgeType.WIN -> Color(0xFF16A34A)
        StreakBadgeType.DRAW -> Color(0xFF64748B)
        StreakBadgeType.LOSS -> Color(0xFFEF4444)
        null -> Color.White
    }
    val symbol = when (result) {
        StreakBadgeType.WIN -> "✓"
        StreakBadgeType.DRAW -> "−"
        StreakBadgeType.LOSS -> "✕"
        null -> ""
    }
    val borderColor = when (result) {
        StreakBadgeType.LOSS -> Color.White
        null -> Color(0xFFCBD5E1)
        else -> bgColor
    }
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (symbol.isNotEmpty()) {
            Text(
                text = symbol,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
