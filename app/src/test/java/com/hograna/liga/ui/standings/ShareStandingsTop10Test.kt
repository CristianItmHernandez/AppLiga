package com.hograna.liga.ui.standings

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.hograna.liga.domain.model.StandingRow
import com.hograna.liga.domain.model.StreakBadgeType
import com.hograna.liga.domain.usecase.ShareStandingsGraphicUseCase
import com.hograna.liga.ui.theme.HogRanaTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class ShareStandingsTop10Test {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleTwelveStandings: List<StandingRow> = (1..12).map { index ->
        StandingRow(
            teamId = index.toLong(),
            teamName = "Club Numero $index",
            crestUri = "",
            captainName = "Capitan $index",
            played = 5,
            won = (12 - index).coerceAtMost(5),
            drawn = 0,
            lost = 0,
            goalsFor = 25 - index,
            goalsAgainst = index,
            points = (13 - index) * 3
        )
    }

    @Test
    fun buildPayloadAndRenderToFileStrictlyLimitToTop10InHdPng() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val useCase = ShareStandingsGraphicUseCase(context)
        val streaks = mapOf(
            1L to listOf(StreakBadgeType.WIN, StreakBadgeType.DRAW, StreakBadgeType.LOSS)
        )

        val payload = useCase.buildPayload(sampleTwelveStandings, streaks)
        assertEquals(3, payload.topThreePodium.size)
        assertEquals(10, payload.topTenTable.size)
        assertEquals("Club Numero 1", payload.topTenTable.first().teamName)
        assertEquals("Club Numero 10", payload.topTenTable.last().teamName)

        val pngFile = useCase.renderToFile(sampleTwelveStandings, streaks)
        assertTrue(pngFile.exists() && pngFile.length() > 0L)

        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(pngFile.absolutePath, options)
        assertEquals(1080, options.outWidth)
        assertEquals(1440, options.outHeight)
    }

    @Test
    fun shareableStandingsCardDisplaysTop10AndExcludesTeamsBeyondTenth() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val payload = ShareStandingsGraphicUseCase(context)
            .buildPayload(sampleTwelveStandings, emptyMap())

        composeTestRule.setContent {
            HogRanaTheme {
                ShareableStandingsCard(payload = payload)
            }
        }

        composeTestRule.onNodeWithText("🏆 La liga Alfa Bravo - Tabla Oficial (Top 10)")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Club Numero 10").assertIsDisplayed()
        composeTestRule.onNodeWithText("Club Numero 11").assertDoesNotExist()
        composeTestRule.onNodeWithText("Club Numero 12").assertDoesNotExist()
    }
}
