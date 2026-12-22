# Modelo de Datos V4 (Room SQLite Schema + DTO de Exportación/Importación)

## A. Entidades Room SQLite

### 1. `teams` (`TeamEntity`)
| Columna | Tipo | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | ID único del equipo |
| `name` | `TEXT` | `UNIQUE NOT NULL` | Nombre del club |
| `leagueOrigin` | `TEXT` | `NOT NULL` | Liga o continente de origen |
| `crestUri` | `TEXT` | `NOT NULL` | Referencia al escudo |
| `captainName` | `TEXT` | `NOT NULL` | Nombre del capitán (ingresado en la Pestaña 2) |
| `byeCount` | `INTEGER` | `NOT NULL DEFAULT 0` | Contador de descansos en jornadas impares |

### 2. `matches` (`MatchEntity`)
Incluye directamente el único portero por equipo y sus atajadas (además de su reflejo en `match_player_events` para la tabla general de atajadores), eliminando la necesidad de listas múltiples de porteros por partido.
| Columna | Tipo | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | ID del partido |
| `stage` | `TEXT` | `NOT NULL` | `REGULAR` o `KNOCKOUT` |
| `matchdayOrRound` | `INTEGER` | `NOT NULL` | Jornada ($1 \dots N$) o Ronda ($16, 8, 4, 2, 1$) |
| `creationMode` | `TEXT` | `NOT NULL DEFAULT 'AUTO'` | `AUTO`, `MANUAL`, `STANDINGS_SEEDED` |
| `knockoutTieId` | `INTEGER` | `NULLABLE` | FK a `knockout_ties.id` |
| `legNumber` | `INTEGER` | `NOT NULL DEFAULT 1` | `1` (Ida / Único), `2` (Vuelta) |
| `homeTeamId` | `INTEGER` | `NOT NULL REFERENCES teams(id)` | Equipo Local |
| `awayTeamId` | `INTEGER` | `NULLABLE REFERENCES teams(id)` | Equipo Visitante |
| `isBye` | `INTEGER` | `NOT NULL DEFAULT 0` | `1` si descansa |
| `status` | `TEXT` | `NOT NULL DEFAULT 'PENDING'` | `PENDING` o `COMPLETED` |
| `homeGoals` | `INTEGER` | `NOT NULL DEFAULT 0` | Goles local |
| `awayGoals` | `INTEGER` | `NOT NULL DEFAULT 0` | Goles visitante |
| `homeGoalkeeperName`| `TEXT` | `NULLABLE` | Único portero del equipo local |
| `homeGoalkeeperSaves`| `INTEGER` | `NOT NULL DEFAULT 0` | Atajadas del portero local |
| `awayGoalkeeperName`| `TEXT` | `NULLABLE` | Único portero del equipo visitante |
| `awayGoalkeeperSaves`| `INTEGER` | `NOT NULL DEFAULT 0` | Atajadas del portero visitante |
| `homeFouls` | `INTEGER` | `NOT NULL DEFAULT 0` | Faltas local |
| `awayFouls` | `INTEGER` | `NOT NULL DEFAULT 0` | Faltas visitante |
| `mvpPlayerName` | `TEXT` | `NULLABLE` | Jugador MVP del partido |
| `mvpRating` | `REAL` | `NULLABLE` | Calificación decimal (`9.9`, `9.2`) |
| `customPosterBgUri` | `TEXT` | `NULLABLE` | URI de fondo personalizado (`NULL` = usa el predeterminado de la 1ra imagen) |

### 3. `match_player_events` (`MatchPlayerEventEntity`)
Almacena `GOAL`, `ASSIST`, `SAVE` (1 registro por portero), `YELLOW_CARD` y `RED_CARD`.

### 4. `knockout_ties` (`KnockoutTieEntity`)
Almacena las series de eliminatorias desde mínimo 4 equipos (Ida, Vuelta, Global y Penales).

### 5. `video_highlights` (`VideoHighlightEntity`)
| Columna | Tipo | Restricciones | Descripción |
| :--- | :--- | :--- | :--- |
| `id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | ID único del historial |
| `matchId` | `INTEGER` | `NOT NULL REFERENCES matches(id) ON DELETE CASCADE` | Partido completado elegido |
| `scoringTeamId` | `INTEGER` | `NOT NULL REFERENCES teams(id)` | Uno de los 2 equipos del partido |
| `scorerName` | `TEXT` | `NOT NULL` | Nombre del goleador escrito por el usuario |
| `videoSourceType`| `TEXT` | `NOT NULL` | `GOOGLE_DRIVE` o `LOCAL_URI` |
| `videoUrlOrUri` | `TEXT` | `NOT NULL` | Enlace de Drive o URI de galería |
| `createdAt` | `INTEGER` | `NOT NULL` | Timestamp |

---

## B. Modelo Serializable de Importación y Exportación (`TournamentBackupPayload`)
```kotlin
@Serializable
data class TournamentBackupPayload(
    val schemaVersion: Int = 4,
    val exportedAtTimestamp: Long,
    val appName: String = "La liga Alfa Bravo",
    val teams: List<TeamBackupDto>,
    val matches: List<MatchBackupDto>,
    val playerEvents: List<MatchPlayerEventBackupDto>,
    val knockoutTies: List<KnockoutTieBackupDto>,
    // EXCLUSIVO: Solo contiene registros donde videoSourceType == "GOOGLE_DRIVE"
    val driveVideoHighlights: List<VideoHighlightBackupDto>
)
```