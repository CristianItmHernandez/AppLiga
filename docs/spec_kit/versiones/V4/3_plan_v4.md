# Plan Arquitectónico y Estructura Técnica - V4 ("La liga Alfa Bravo")

## 1. Stack Tecnológico y Serialización de Respaldo
- **Backup JSON (`kotlinx-serialization-json`)**: Exportación e importación mediante `ActivityResultContracts.CreateDocument("application/json")` y `ActivityResultContracts.OpenDocument()`.
- **Gestión de Teclado (`WindowInsets.ime`)**: Aplicado en el Paso 2 de `AddTeamModalSheet` y en `AddVideoHighlightSheet`.
- **Skill de Pruebas Automatizadas**:
  - **CashApp Turbine**: Verificación de emisiones reactivas en `StateFlow` (comprobando que al borrar un vídeo o importar un backup la UI recibe el nuevo estado en $< 50\text{ ms}$).
  - **Robolectric + Room In-Memory**: Pruebas reales de consultas SQL, llenado de rachas de izquierda a derecha y serialización JSON sin requerir emulador pesado.

## 2. Estructura de Carpetas del Proyecto (V4)
```text
app/src/main/java/com/alfabravo/liga/
├── core/
│   ├── settings/
│   │   ├── AppSettings.kt               // Incluye matchPosterBackgroundUri (fondo predeterminado o custom)
│   │   └── SettingsDataStore.kt
│   └── backup/
│       ├── BackupModels.kt              // DTOs @Serializable para exportar/importar todo (solo Drive en vídeos)
│       └── TournamentBackupManager.kt   // Lógica de lectura/escritura JSON con transacciones Room
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── dao/
│   │   │   ├── CatalogClubDao.kt
│   │   │   ├── TeamDao.kt
│   │   │   ├── MatchDao.kt
│   │   │   ├── StatsDao.kt
│   │   │   ├── VideoHistoryDao.kt
│   │   │   └── BackupDao.kt             // NUEVO: Inserción y volcado masivo transaccional
│   │   └── entity/
│   │       ├── CatalogClubEntity.kt
│   │       ├── TeamEntity.kt
│   │       ├── MatchEntity.kt
│   │       ├── MatchPlayerEventEntity.kt
│   │       ├── KnockoutTieEntity.kt
│   │       └── VideoHighlightEntity.kt
│   └── repository/
│       └── TournamentRepository.kt
├── domain/
│   └── usecase/
│       ├── GetTeamStreaksUseCase.kt           // ACTUALIZADO: 5 slots fijos (Blanco -> Verde/Rojo/Gris de izq. a der.)
│       ├── ExportTournamentDataUseCase.kt     // NUEVO: Exporta todo excepto vídeos locales (solo Google Drive)
│       ├── ImportTournamentDataUseCase.kt     // NUEVO: Limpia e importa todo el archivo JSON automáticamente
│       ├── GenerateAutoMatchdayUseCase.kt
│       ├── UpsertManualMatchUseCase.kt
│       ├── SetupKnockoutPhaseUseCase.kt
│       ├── CompleteMatchUseCase.kt            // Guarda 1 único portero por equipo sin lista dinámica
│       ├── ShareStandingsGraphicUseCase.kt    // Exporta imagen del Top 10 de la tabla
│       └── ShareMatchGraphicUseCase.kt        // Renderiza la tarjeta de la 1ra imagen con fondo personalizable
└── ui/
    ├── navigation/
    │   └── MainScaffoldWithFab.kt       // TopAppBar con Historial (izq), Ajustes y Menú 3 puntos (der)
    ├── components/
    │   └── FiveDotsStreakRow.kt         // NUEVO: 5 círculos blancos que se pintan de izq. a der. (Verde/Rojo/Gris)
    ├── standings/
    │   ├── StandingsScreen.kt
    │   ├── FullStreakHistorySheet.kt
    │   └── ShareableStandingsCard.kt
    ├── matches/
    │   ├── MatchesTabsScreen.kt         // Tocar partido -> abre MatchStatsPosterTab; botón Editar -> abre formulario
    │   ├── MatchStatsPosterDialog.kt    // NUEVO: Pestaña visual (1ra imagen) con botón "Cambiar Fondo"
    │   ├── MatchEditFormSheet.kt        // ACTUALIZADO: Sin botón "+ Agregar" en atajadas de portero (2da imagen)
    │   └── KnockoutBracketView.kt
    ├── teams/
    │   └── AddTeamTwoStepSheet.kt       // NUEVO: Paso 1 (Elegir club) -> Paso 2 (Nombre y Capitán visibles, 3ra imagen)
    ├── stats/
    │   └── LeagueStatsScreen.kt
    └── videos/
        └── VideoHistoryScreen.kt        // ACTUALIZADO: Partido completado + 2 equipos + Goleador + Fix eliminar (4ta imagen)
```