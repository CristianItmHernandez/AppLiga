package com.hograna.liga.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.hograna.liga.data.local.entity.KnockoutTieEntity
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity

@Dao
interface BackupDao {

    @Query("SELECT * FROM teams ORDER BY id ASC")
    suspend fun exportTeams(): List<TeamEntity>

    @Query("SELECT * FROM matches ORDER BY id ASC")
    suspend fun exportMatches(): List<MatchEntity>

    @Query("SELECT * FROM match_player_events ORDER BY id ASC")
    suspend fun exportPlayerEvents(): List<MatchPlayerEventEntity>

    @Query("SELECT * FROM knockout_ties ORDER BY id ASC")
    suspend fun exportKnockoutTies(): List<KnockoutTieEntity>

    @Query("SELECT * FROM video_highlights WHERE videoSourceType = 'GOOGLE_DRIVE' ORDER BY id ASC")
    suspend fun exportDriveVideoHighlights(): List<VideoHighlightEntity>

    @Query("DELETE FROM video_highlights")
    suspend fun clearVideos()

    @Query("DELETE FROM match_player_events")
    suspend fun clearPlayerEvents()

    @Query("DELETE FROM matches")
    suspend fun clearMatches()

    @Query("DELETE FROM knockout_ties")
    suspend fun clearKnockoutTies()

    @Query("DELETE FROM teams")
    suspend fun clearTeams()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeams(teams: List<TeamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKnockoutTies(ties: List<KnockoutTieEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerEvents(events: List<MatchPlayerEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoHighlightEntity>)

    @Transaction
    suspend fun restoreSnapshot(
        teams: List<TeamEntity>,
        ties: List<KnockoutTieEntity>,
        matches: List<MatchEntity>,
        events: List<MatchPlayerEventEntity>,
        driveVideos: List<VideoHighlightEntity>
    ) {
        clearVideos()
        clearPlayerEvents()
        clearMatches()
        clearKnockoutTies()
        clearTeams()
        if (teams.isNotEmpty()) insertTeams(teams)
        if (ties.isNotEmpty()) insertKnockoutTies(ties)
        if (matches.isNotEmpty()) insertMatches(matches)
        if (events.isNotEmpty()) insertPlayerEvents(events)
        if (driveVideos.isNotEmpty()) insertVideos(driveVideos)
    }
}
