package com.hograna.liga.ui.videos

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.hograna.liga.data.local.AppDatabase
import com.hograna.liga.data.local.entity.VideoHighlightEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class VideoHistoryDeletionFlowTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun deletingVideoEmitsAnEmptyReactiveList() = runTest {
        val video = VideoHighlightEntity(
            homeTeamName = "Local",
            awayTeamName = "Visitante",
            scoreSummary = "2 - 1",
            scorersList = "Goleador",
            videoSourceType = "GOOGLE_DRIVE",
            videoUrlOrUri = "https://drive.google.com/uc?id=file-id"
        )
        val id = database.videoHistoryDao().insertVideo(video)
        val insertedVideo = video.copy(id = id)

        database.videoHistoryDao().getAllVideos().test {
            assertEquals(listOf(insertedVideo), awaitItem())
            database.videoHistoryDao().deleteVideo(insertedVideo)
            assertTrue(awaitItem().isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
