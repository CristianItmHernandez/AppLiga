package com.hograna.liga.domain.usecase

import android.net.Uri
import com.hograna.liga.core.backup.BackupSummary
import com.hograna.liga.core.backup.TournamentBackupContract
import javax.inject.Inject

class ExportTournamentDataUseCase @Inject constructor(
    private val backupContract: TournamentBackupContract
) {
    suspend operator fun invoke(uri: Uri): BackupSummary =
        backupContract.exportToJsonUri(uri).getOrThrow()

    suspend fun exportResult(uri: Uri): Result<BackupSummary> =
        backupContract.exportToJsonUri(uri)
}
