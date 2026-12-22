package com.hograna.liga.ui.navigation

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hograna.liga.core.backup.BackupSummary
import com.hograna.liga.domain.usecase.ExportTournamentDataUseCase
import com.hograna.liga.domain.usecase.ImportTournamentDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TournamentBackupUiState(
    val isWorking: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false
)

@HiltViewModel
class TournamentBackupViewModel @Inject constructor(
    private val exportBackup: ExportTournamentDataUseCase,
    private val importBackup: ImportTournamentDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TournamentBackupUiState())
    val uiState: StateFlow<TournamentBackupUiState> = _uiState.asStateFlow()

    fun export(uri: Uri) {
        runBackup {
            val summary = exportBackup(uri)
            "Respaldo exportado: ${summary.teams} equipos, ${summary.matches} partidos y " +
                "${summary.driveVideos} vídeos de Drive"
        }
    }

    fun import(uri: Uri) {
        runBackup {
            val summary = importBackup(uri)
            "Respaldo restaurado: ${summary.teams} equipos, ${summary.matches} partidos y " +
                "${summary.driveVideos} vídeos de Drive"
        }
    }

    fun dismissMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    private fun runBackup(operation: suspend () -> String) {
        viewModelScope.launch {
            _uiState.value = TournamentBackupUiState(isWorking = true)
            try {
                _uiState.value = TournamentBackupUiState(message = operation())
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.value = TournamentBackupUiState(
                    message = error.message ?: "No se pudo completar la operación de respaldo",
                    isError = true
                )
            }
        }
    }
}
