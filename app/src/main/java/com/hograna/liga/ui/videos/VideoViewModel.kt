package com.hograna.liga.ui.videos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity
import com.hograna.liga.data.repository.TournamentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VideoUiState(
    val videos: List<VideoHighlightEntity> = emptyList(),
    val completedMatches: List<VideoMatchOption> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

data class VideoMatchOption(
    val match: MatchEntity,
    val homeTeam: TeamEntity,
    val awayTeam: TeamEntity
)

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val repository: TournamentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoUiState())
    val uiState: StateFlow<VideoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getAllVideos(),
                repository.getCompletedMatches(),
                repository.getAllTeams()
            ) { videos, matches, teams ->
                val teamsById = teams.associateBy { it.id }
                val options = matches.mapNotNull { match ->
                    val awayTeam = match.awayTeamId?.let(teamsById::get)
                    val homeTeam = teamsById[match.homeTeamId]
                    if (homeTeam == null || awayTeam == null) null
                    else VideoMatchOption(match, homeTeam, awayTeam)
                }
                videos to options
            }.collect { (videos, matches) ->
                _uiState.update {
                    it.copy(videos = videos, completedMatches = matches, isLoading = false)
                }
            }
        }
    }

    fun getScorersForMatchAndTeam(matchId: Long, teamId: Long) =
        repository.getPlayerEventsForMatch(matchId).map { events ->
            events.filter { it.eventType == "GOAL" && it.teamId == teamId }
        }

    fun deleteVideo(video: VideoHighlightEntity) {
        viewModelScope.launch {
            try {
                repository.deleteVideo(video)
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "No se pudo eliminar el vídeo") }
            }
        }
    }

    fun addVideo(video: VideoHighlightEntity) {
        viewModelScope.launch {
            try {
                val matchId = video.matchId
                    ?: throw IllegalArgumentException("Selecciona un partido finalizado")
                val teamId = video.scoringTeamId
                    ?: throw IllegalArgumentException("Selecciona el equipo goleador")
                val match = repository.getMatchById(matchId)
                    ?: throw IllegalArgumentException("El partido seleccionado ya no existe")
                check(match.status == "COMPLETED" && !match.isBye) {
                    "Solo se pueden registrar vídeos de partidos finalizados"
                }
                check(teamId == match.homeTeamId || teamId == match.awayTeamId) {
                    "El equipo seleccionado no participó en este partido"
                }
                require(video.scorerName.isNotBlank()) { "Escribe el nombre del goleador" }
                repository.insertVideo(video)
                _uiState.update { it.copy(error = null) }
            } catch (error: Exception) {
                _uiState.update { it.copy(error = error.message ?: "No se pudo guardar el vídeo") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
