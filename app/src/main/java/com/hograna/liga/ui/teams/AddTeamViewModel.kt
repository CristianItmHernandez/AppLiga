package com.hograna.liga.ui.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hograna.liga.data.catalog.CatalogTeam
import com.hograna.liga.data.catalog.PredefinedTeamsCatalog
import com.hograna.liga.data.catalog.toCatalogTeam
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.repository.TournamentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogFilter(
    val league: String? = "UCL",
    val continent: String? = null,
    val query: String = ""
)

data class AddTeamUiState(
    val registeredTeamNames: Set<String> = emptySet(),
    val catalogClubs: List<CatalogTeam> = PredefinedTeamsCatalog.UCL,
    val isLoading: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddTeamViewModel @Inject constructor(
    private val repository: TournamentRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(CatalogFilter())
    private val _uiState = MutableStateFlow(AddTeamUiState())
    val uiState: StateFlow<AddTeamUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureCatalogSeeded()
        }
        observeRegisteredTeamsAndCatalog()
    }

    private fun observeRegisteredTeamsAndCatalog() {
        viewModelScope.launch {
            combine(
                repository.getAllTeams(),
                _filter.flatMapLatest { filter ->
                    repository.observeCatalogClubs(
                        league = filter.league,
                        continent = filter.continent,
                        query = filter.query
                    )
                }
            ) { teams, catalogEntities ->
                teams.map { it.name }.toSet() to catalogEntities.map { it.toCatalogTeam() }
            }.collect { (registeredNames, clubs) ->
                _uiState.update {
                    it.copy(
                        registeredTeamNames = registeredNames,
                        catalogClubs = clubs
                    )
                }
            }
        }
    }

    fun updateCatalogFilter(league: String?, continent: String?, query: String) {
        _filter.value = CatalogFilter(league = league, continent = continent, query = query)
    }

    suspend fun addTeamFromCatalog(
        catalogTeam: CatalogTeam,
        captainName: String,
        teamName: String = catalogTeam.name
    ): Result<Unit> =
        saveTeam(
            TeamEntity(
                name = teamName.trim(),
                leagueOrigin = catalogTeam.leagueOrigin,
                crestUri = catalogTeam.crestUrl,
                captainName = captainName.trim()
            )
        )

    suspend fun addCustomTeam(
        name: String,
        captainName: String,
        crestUri: String
    ): Result<Unit> {
        if (name.isBlank() || captainName.isBlank() || crestUri.isBlank()) {
            return Result.failure(IllegalArgumentException("Completa el nombre, capitán y escudo"))
        }
        return saveTeam(
            TeamEntity(
                name = name.trim(),
                leagueOrigin = "CUSTOM",
                crestUri = crestUri,
                captainName = captainName.trim()
            )
        )
    }

    private suspend fun saveTeam(team: TeamEntity): Result<Unit> {
        _uiState.update { it.copy(isLoading = true, error = null) }
        return try {
            repository.insertTeam(team)
            Result.success(Unit)
        } catch (error: Exception) {
            _uiState.update { it.copy(error = error.message ?: "No se pudo registrar el equipo") }
            Result.failure(error)
        } finally {
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
