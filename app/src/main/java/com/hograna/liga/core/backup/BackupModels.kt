package com.hograna.liga.core.backup

import android.net.Uri
import kotlinx.serialization.Serializable

interface TournamentBackupContract {
    suspend fun exportToJsonUri(targetUri: Uri): Result<BackupSummary>
    suspend fun importFromJsonUri(sourceUri: Uri): Result<BackupSummary>
}

@Serializable
data class TournamentBackupPayload(
    val schemaVersion: Int = 4,
    val exportedAtTimestamp: Long,
    val appName: String = "La liga Alfa Bravo",
    val teams: List<TeamBackupDto>,
    val matches: List<MatchBackupDto>,
    val playerEvents: List<MatchPlayerEventBackupDto>,
    val knockoutTies: List<KnockoutTieBackupDto>,
    val driveVideoHighlights: List<VideoHighlightBackupDto>
)

@Serializable
data class TeamBackupDto(
    val id: Long,
    val name: String,
    val leagueOrigin: String,
    val crestUri: String,
    val captainName: String,
    val byeCount: Int
)

@Serializable
data class MatchBackupDto(
    val id: Long,
    val stage: String,
    val matchdayOrRound: Int,
    val creationMode: String = "AUTO",
    val knockoutTieId: Long? = null,
    val legNumber: Int,
    val homeTeamId: Long,
    val awayTeamId: Long?,
    val isBye: Boolean,
    val status: String,
    val homeGoals: Int,
    val awayGoals: Int,
    val homeGoalkeeperName: String? = null,
    val homeGoalkeeperSaves: Int = 0,
    val awayGoalkeeperName: String? = null,
    val awayGoalkeeperSaves: Int = 0,
    val homeFouls: Int,
    val awayFouls: Int,
    val mvpPlayerName: String? = null,
    val mvpRating: Double? = null,
    val customPosterBgUri: String? = null
)

@Serializable
data class MatchPlayerEventBackupDto(
    val id: Long,
    val matchId: Long,
    val teamId: Long,
    val playerName: String,
    val eventType: String,
    val count: Int
)

@Serializable
data class KnockoutTieBackupDto(
    val id: Long,
    val round: Int,
    val slotIndex: Int,
    val teamAId: Long? = null,
    val teamBId: Long? = null,
    val teamAPenalties: Int? = null,
    val teamBPenalties: Int? = null,
    val winnerTeamId: Long? = null
)

@Serializable
data class VideoHighlightBackupDto(
    val id: Long,
    val matchId: Long? = null,
    val scoringTeamId: Long? = null,
    val scorerName: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val scoreSummary: String,
    val scorersList: String,
    val videoSourceType: String,
    val videoUrlOrUri: String,
    val createdAt: Long
)

data class BackupSummary(
    val teams: Int,
    val matches: Int,
    val playerEvents: Int,
    val knockoutTies: Int,
    val driveVideos: Int
)
