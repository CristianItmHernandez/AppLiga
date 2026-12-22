# Contratos de Dominio, UI y Respaldo - V4

## 1. Contrato de Rachas de 5 Círculos de Izquierda a Derecha (`GetTeamStreaksUseCase`)
```kotlin
enum class StreakDotColor {
    WHITE, // Círculo blanco (vacío / partido aún no jugado)
    GREEN, // Círculo verde (partido ganado)
    RED,   // Círculo rojo (partido perdido)
    GRAY   // Círculo gris (partido empatado)
}

data class TeamFiveDotsStreak(
    val teamId: Long,
    // Siempre tiene exactamente tamaño 5. Se llena de izquierda (índice 0) a derecha (índice 4).
    val fiveDotsLeftToRight: List<StreakDotColor> = List(5) { StreakDotColor.WHITE }
)
```
- **Lógica garantizada**:
  ```kotlin
  fun buildFiveDotsLeftToRight(completedResultsChronological: List<StreakDotColor>): List<StreakDotColor> {
      val recent = completedResultsChronological.takeLast(5)
      return List(5) { index ->
          if (index < recent.size) recent[index] else StreakDotColor.WHITE
      }
  }
  ```

---

## 2. Contrato de la Pestaña Gráfica del Partido (`MatchStatsPosterContract`)
- **Al presionar la tarjeta de un partido en la lista de jornadas (`onClick`)**:
  - Se abre `MatchStatsPosterDialog(matchId, onChangeBackground, onShare, onClose)`.
  - Muestra la tarjeta gráfica idéntica a la primera imagen con:
    - Fondo predeterminado (`bg_default_match_poster`) o el fondo elegido por el usuario.
    - Escudos y nombres dinámicos de `homeTeam` y `awayTeam`.
    - Marcador final, lista de **Goleadores**, **Asistidores**, **Atajadas del único portero de cada equipo** y el **MVP** con su puntaje decimal.
- **Al presionar el botón "Editar" dentro de la tarjeta del partido**:
  - Abre `MatchEditFormSheet(matchId)` donde se llenan los datos y las atajadas de portero tienen un único registro fijo por equipo (sin botón *"Agregar"*).

---

## 3. Contrato de Exportación e Importación Total (`TournamentBackupContract`)
```kotlin
interface TournamentBackupContract {
    /**
     * Exporta equipos, jornadas, partidos, resultados, tabla de posiciones,
     * estadísticas y únicamente el historial de vídeos con link de Google Drive.
     */
    suspend fun exportToJsonUri(targetUri: Uri): Result<BackupSummary>

    /**
     * Importa el archivo JSON y rellena automáticamente todas las tablas de la app
     * en una única transacción atómica.
     */
    suspend fun importFromJsonUri(sourceUri: Uri): Result<BackupSummary>
}
```

---

## 4. Contrato del Historial de Vídeos y Eliminación Limpia (`VideoHistoryContract`)
- **`addHighlight(matchId, selectedTeamId, scorerName, sourceType, urlOrUri)`**:
  - Valida que `selectedTeamId` sea estrictamente `match.homeTeamId` o `match.awayTeamId`.
- **`deleteHighlight(highlightId)`**:
  - Elimina el registro en SQLite y emite inmediatamente la nueva lista sin el elemento borrado para desmontar el `ExoPlayer` asociado.