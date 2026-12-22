package com.hograna.liga.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(
    tableName = "video_highlights",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["scoringTeamId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("matchId"), Index("scoringTeamId")]
)
data class VideoHighlightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchId: Long? = null,
    val scoringTeamId: Long? = null,
    @ColumnInfo(defaultValue = "''")
    val scorerName: String = "",
    val homeTeamName: String,
    val awayTeamName: String,
    /** e.g. "3 - 1" */
    val scoreSummary: String,
    /** Comma-separated scorer names */
    val scorersList: String,
    /** GOOGLE_DRIVE | LOCAL_URI */
    val videoSourceType: String,
    /** Transformed Drive stream URL or persistent local URI */
    val videoUrlOrUri: String,
    val createdAt: Long = System.currentTimeMillis()
)
