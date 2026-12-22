package com.hograna.liga.core.backup

import android.content.Context
import android.net.Uri
import com.hograna.liga.data.local.AppDatabase
import com.hograna.liga.data.local.entity.KnockoutTieEntity
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TournamentBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase
) : TournamentBackupContract {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    override suspend fun exportToJsonUri(targetUri: Uri): Result<BackupSummary> =
        try {
            val content = exportToJsonString()
            withContext(Dispatchers.IO) {
                val output = context.contentResolver.openOutputStream(targetUri, "wt")
                    ?: throw IllegalStateException("No se pudo abrir el archivo de respaldo")
                output.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
            }
            Result.success(summary(json.decodeFromString<TournamentBackupPayload>(content)))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }

    suspend fun exportToJsonString(): String = withContext(Dispatchers.IO) {
        val backupDao = database.backupDao()
        val teams = backupDao.exportTeams()
        val matches = backupDao.exportMatches()
        val events = backupDao.exportPlayerEvents()
        val ties = backupDao.exportKnockoutTies()
        val driveVideos = backupDao.exportDriveVideoHighlights()
            .filter { it.videoSourceType == DRIVE_SOURCE }
            .map { video ->
                VideoHighlightBackupDto(
                    id = video.id,
                    matchId = video.matchId,
                    scoringTeamId = video.scoringTeamId,
                    scorerName = video.scorerName,
                    homeTeamName = video.homeTeamName,
                    awayTeamName = video.awayTeamName,
                    scoreSummary = video.scoreSummary,
                    scorersList = video.scorersList,
                    videoSourceType = video.videoSourceType,
                    videoUrlOrUri = video.videoUrlOrUri,
                    createdAt = video.createdAt
                )
            }
        val payload = TournamentBackupPayload(
            exportedAtTimestamp = System.currentTimeMillis(),
            teams = teams.map { it.toBackupDto() },
            matches = matches.map { it.toBackupDto() },
            playerEvents = events.map { it.toBackupDto() },
            knockoutTies = ties.map { it.toBackupDto() },
            driveVideoHighlights = driveVideos
        )
        json.encodeToString(payload)
    }

    override suspend fun importFromJsonUri(sourceUri: Uri): Result<BackupSummary> =
        try {
            val content = withContext(Dispatchers.IO) {
                val input = context.contentResolver.openInputStream(sourceUri)
                    ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado")
                input.bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            Result.success(importFromJsonString(content))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }

    suspend fun importFromJsonString(content: String): BackupSummary = withContext(Dispatchers.IO) {
        val payload = try {
            json.decodeFromString<TournamentBackupPayload>(content)
        } catch (error: SerializationException) {
            throw IllegalArgumentException("El archivo no contiene un respaldo válido", error)
        }
        validate(payload)
        val driveVideos = payload.driveVideoHighlights
            .filter { it.videoSourceType == DRIVE_SOURCE }
        database.backupDao().restoreSnapshot(
            teams = payload.teams.map { it.toEntity() },
            ties = payload.knockoutTies.map { it.toEntity() },
            matches = payload.matches.map { it.toEntity() },
            events = payload.playerEvents.map { it.toEntity() },
            driveVideos = driveVideos.map { it.toEntity() }
        )
        BackupSummary(
            teams = payload.teams.size,
            matches = payload.matches.size,
            playerEvents = payload.playerEvents.size,
            knockoutTies = payload.knockoutTies.size,
            driveVideos = driveVideos.size
        )
    }

    private fun validate(payload: TournamentBackupPayload) {
        require(payload.schemaVersion == 4) {
            "Versión de respaldo no compatible: ${payload.schemaVersion}"
        }
        val teamIds = payload.teams.map { it.id }.toSet()
        val matchIds = payload.matches.map { it.id }.toSet()
        val tieIds = payload.knockoutTies.map { it.id }.toSet()
        val driveVideoIds = payload.driveVideoHighlights
            .filter { it.videoSourceType == DRIVE_SOURCE }
            .map { it.id }
        require(teamIds.size == payload.teams.size && teamIds.all { it > 0 }) {
            "El respaldo contiene IDs de equipo inválidos o duplicados"
        }
        require(matchIds.size == payload.matches.size && matchIds.all { it > 0 }) {
            "El respaldo contiene IDs de partido inválidos o duplicados"
        }
        require(tieIds.size == payload.knockoutTies.size && tieIds.all { it > 0 }) {
            "El respaldo contiene IDs de llave inválidos o duplicados"
        }
        require(
            driveVideoIds.size == driveVideoIds.toSet().size &&
                driveVideoIds.all { it > 0 }
        ) {
            "El respaldo contiene IDs de vídeo de Drive inválidos o duplicados"
        }
        val matchesById = payload.matches.associateBy { it.id }
        payload.matches.forEach { match ->
            require(match.homeTeamId in teamIds) { "Un partido hace referencia a un equipo inexistente" }
            require(match.awayTeamId == null || match.awayTeamId in teamIds) {
                "Un partido visitante hace referencia a un equipo inexistente"
            }
            require(match.knockoutTieId == null || match.knockoutTieId in tieIds) {
                "Un partido hace referencia a una llave inexistente"
            }
        }
        payload.knockoutTies.forEach { tie ->
            require(listOfNotNull(tie.teamAId, tie.teamBId, tie.winnerTeamId).all { it in teamIds }) {
                "Una llave hace referencia a un equipo inexistente"
            }
        }
        payload.playerEvents.forEach { event ->
            val match = matchesById[event.matchId]
                ?: throw IllegalArgumentException("Un evento hace referencia a un partido inexistente")
            require(
                event.teamId in teamIds &&
                    (event.teamId == match.homeTeamId || event.teamId == match.awayTeamId)
            ) {
                "Un evento no pertenece a uno de los equipos del partido"
            }
        }
        payload.driveVideoHighlights
            .filter { it.videoSourceType == DRIVE_SOURCE }
            .forEach { video ->
                if (video.matchId != null && video.scoringTeamId != null) {
                    val match = matchesById[video.matchId]
                        ?: throw IllegalArgumentException("Un vídeo hace referencia a un partido inexistente")
                    require(
                        video.scoringTeamId == match.homeTeamId ||
                            video.scoringTeamId == match.awayTeamId
                    ) {
                        "Un vídeo no pertenece a uno de los equipos del partido"
                    }
                }
            }
    }

    private fun summary(payload: TournamentBackupPayload) = BackupSummary(
        teams = payload.teams.size,
        matches = payload.matches.size,
        playerEvents = payload.playerEvents.size,
        knockoutTies = payload.knockoutTies.size,
        driveVideos = payload.driveVideoHighlights.count { it.videoSourceType == DRIVE_SOURCE }
    )

    private fun TeamEntity.toBackupDto() = TeamBackupDto(
        id, name, leagueOrigin, crestUri, captainName, byeCount
    )

    private fun MatchEntity.toBackupDto() = MatchBackupDto(
        id = id,
        stage = stage,
        matchdayOrRound = matchdayOrRound,
        creationMode = creationMode,
        knockoutTieId = knockoutTieId,
        legNumber = legNumber,
        homeTeamId = homeTeamId,
        awayTeamId = awayTeamId,
        isBye = isBye,
        status = status,
        homeGoals = homeGoals,
        awayGoals = awayGoals,
        homeGoalkeeperName = homeGoalkeeperName,
        homeGoalkeeperSaves = homeGoalkeeperSaves,
        awayGoalkeeperName = awayGoalkeeperName,
        awayGoalkeeperSaves = awayGoalkeeperSaves,
        homeFouls = homeFouls,
        awayFouls = awayFouls,
        mvpPlayerName = mvpPlayerName,
        mvpRating = mvpRating,
        customPosterBgUri = customPosterBgUri
    )

    private fun MatchPlayerEventEntity.toBackupDto() = MatchPlayerEventBackupDto(
        id, matchId, teamId, playerName, eventType, count
    )

    private fun KnockoutTieEntity.toBackupDto() = KnockoutTieBackupDto(
        id, round, slotIndex, teamAId, teamBId, teamAPenalties, teamBPenalties, winnerTeamId
    )

    private fun TeamBackupDto.toEntity() = TeamEntity(
        id, name, leagueOrigin, crestUri, captainName, byeCount
    )

    private fun MatchBackupDto.toEntity() = MatchEntity(
        id = id,
        stage = stage,
        matchdayOrRound = matchdayOrRound,
        creationMode = creationMode,
        knockoutTieId = knockoutTieId,
        legNumber = legNumber,
        homeTeamId = homeTeamId,
        awayTeamId = awayTeamId,
        isBye = isBye,
        status = status,
        homeGoals = homeGoals,
        awayGoals = awayGoals,
        homeGoalkeeperName = homeGoalkeeperName,
        homeGoalkeeperSaves = homeGoalkeeperSaves,
        awayGoalkeeperName = awayGoalkeeperName,
        awayGoalkeeperSaves = awayGoalkeeperSaves,
        homeFouls = homeFouls,
        awayFouls = awayFouls,
        mvpPlayerName = mvpPlayerName,
        mvpRating = mvpRating,
        customPosterBgUri = customPosterBgUri
    )

    private fun MatchPlayerEventBackupDto.toEntity() = MatchPlayerEventEntity(
        id, matchId, teamId, playerName, eventType, count
    )

    private fun KnockoutTieBackupDto.toEntity() = KnockoutTieEntity(
        id, round, slotIndex, teamAId, teamBId, teamAPenalties, teamBPenalties, winnerTeamId
    )

    private fun VideoHighlightBackupDto.toEntity() = VideoHighlightEntity(
        id = id,
        matchId = matchId,
        scoringTeamId = scoringTeamId,
        scorerName = scorerName,
        homeTeamName = homeTeamName,
        awayTeamName = awayTeamName,
        scoreSummary = scoreSummary,
        scorersList = scorersList,
        videoSourceType = videoSourceType,
        videoUrlOrUri = videoUrlOrUri,
        createdAt = createdAt
    )

    private companion object {
        const val DRIVE_SOURCE = "GOOGLE_DRIVE"
    }
}
