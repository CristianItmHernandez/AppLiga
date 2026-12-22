package com.hograna.liga.domain.usecase

import android.net.Uri
import com.hograna.liga.core.backup.BackupSummary
import com.hograna.liga.core.backup.TournamentBackupContract
import javax.inject.Inject

class ImportTournamentDataUseCase @Inject constructor(
    private val backupContract: TournamentBackupContract
) {
    suspend operator fun invoke(uri: Uri): BackupSummary =
        backupContract.importFromJsonUri(uri).getOrThrow()

    suspend fun importResult(uri: Uri): Result<BackupSummary> =
        backupContract.importFromJsonUri(uri)
}
