# Modelo de Datos V3 (Proyecciones y Payload de Compartición Top 10)

## 1. Fuente de Datos SQLite (Sin Tablas Duplicadas)
La V3 no duplica tablas en SQLite: consume directamente la proyección reactiva `StandingRow` calculada por `StandingsDao.getStandings()` sobre `teams` y `matches` (`stage = 'REGULAR'`, `status = 'COMPLETED'`, `isBye = 0`) junto con la racha cronológica producida por `GetTeamStreaksUseCase`.

## 2. Modelos de Dominio de Exportación (`StandingsSharePayload.kt`)

### `StandingsSharePayload`
| Propiedad | Tipo | Regla | Descripción |
| :--- | :--- | :--- | :--- |
| `tournamentTitle` | `String` | Default `"La liga Alfa Bravo"` | Nombre oficial mostrado en el encabezado |
| `topThreePodium` | `List<StandingWithStreakUiModel>` | `rows.take(3)` | Primeros 3 clubes para el podio superior |
| `topTenTable` | `List<StandingWithStreakUiModel>` | `standings.take(10)` | Máximo 10 filas renderizadas en la tabla |

### `StandingWithStreakUiModel`
| Propiedad | Tipo | Descripción |
| :--- | :--- | :--- |
| `position` | `Int` | Puesto oficial (`1..10`) |
| `teamId` | `Long` | Identificador del equipo en Room |
| `teamName` | `String` | Nombre oficial del club |
| `crestUri` | `String` | URI o URL del escudo |
| `played` | `Int` | Partidos jugados (`PJ`) |
| `won` | `Int` | Victorias (`G`) |
| `drawn` | `Int` | Empates (`E`) |
| `lost` | `Int` | Derrotas (`P`) |
| `points` | `Int` | Puntos acumulados (`Pts`) |
| `lastFiveStreak` | `List<StreakBadgeType>` | Hasta 5 resultados recientes en orden cronológico de izquierda a derecha |
