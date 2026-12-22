# Contratos de Dominio y UI - V3

## 1. Contrato de Construcción y Exportación (`StandingsShareContract`)
```kotlin
data class StandingsSharePayload(
    val tournamentTitle: String = "La liga Alfa Bravo",
    val topThreePodium: List<StandingWithStreakUiModel>, // take(3)
    val topTenTable: List<StandingWithStreakUiModel>     // take(10) estricto
)

data class StandingWithStreakUiModel(
    val position: Int,
    val teamId: Long,
    val teamName: String,
    val crestUri: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val points: Int,
    val lastFiveStreak: List<StreakBadgeType>
)
```

## 2. Contrato del Caso de Uso (`ShareStandingsGraphicUseCase`)
- **`buildPayload(standings, streaks): StandingsSharePayload`**:
  - Valida `standings.isNotEmpty()`.
  - Limita estrictamente `topTenTable` a `10` elementos y `topThreePodium` a `3` elementos.
- **`renderToFile(standings, streaks): File`**:
  - Genera `context.cacheDir/shared_standings_top10.png` con dimensiones `1080 x 1440 px` y recicla todos los `Bitmap` temporales.
- **`share(standings, streaks)`**:
  - Invoca `renderToFile(...)` en `Dispatchers.IO` y lanza `Intent.ACTION_SEND` con `FileProvider`.

## 3. Contrato del Componente Visual (`ShareableStandingsCard`)
- **`@Composable fun ShareableStandingsCard(payload: StandingsSharePayload, modifier: Modifier = Modifier)`**:
  - Renderiza en Jetpack Compose el encabezado oficial, el podio Top 3 y las filas `1..10` con escudo, estadísticas, puntos en verde neón y los 5 indicadores de racha de izquierda a derecha.
