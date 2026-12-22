# Decisiones Técnicas y Alternativas Evaluadas - V4

## Evaluación de Continuidad V2 / V3 / V4 (Estado Final)

- **V2 / V4 Catálogo Mundial en Room**: `CatalogClubEntity` y `CatalogClubDao` están integrados en `AppDatabase` (versión 3, `MIGRATION_2_3`) y se siembran automáticamente combinando `PredefinedTeamsCatalog` y `assets/world_clubs_catalog.json` con soporte para Champions, Europa League, Libertadores, Liga Colombiana, Liga Mexicana, América, Europa, Asia y África.
- **V2 / V4 Sistema de Rachas e Historial Completo**: `GetTeamStreaksUseCase` expone tanto las rachas completas como `TeamFiveDotsStreak` (`StreakDotColor`: `WHITE`, `GREEN`, `RED`, `GRAY` llenados de izquierda a derecha), y el botón de **Historial** en la esquina superior izquierda del `CenterAlignedTopAppBar` abre `FullStreakHistorySheet`.
- **V2 / V4 Ajustes con Jetpack DataStore**: `AppSettings` y `SettingsDataStore` persisten Modo Día/Noche, tipografías (`SANS_SERIF`, `SPORTS_CONDENSED`, `SERIF`, `MONOSPACE`) y el fondo predeterminado del póster, accesibles desde el icono de **Ajustes** en la esquina superior derecha.
- **V2 / V4 Eliminatorias Configurables desde 4 Equipos**: `SetupKnockoutPhaseUseCase` e `InitializeKnockoutBracketUseCase` soportan cuadros de **4 (Semifinales), 8 (Cuartos) o 16 (Octavos)** equipos con cruce por tabla (`1° vs N°`), sorteo aleatorio o asignación manual, además de opción de reinicio.
- **V3 Compartir Top 10 Completo**: `ShareableStandingsCard` (vista previa Compose) y `ShareStandingsGraphicUseCase` (`1080 x 1440 px` en `cacheDir/shared_standings_top10.png`) están conectados en `StandingsScreen` y cubiertos por pruebas automatizadas (`ShareStandingsTop10Test`), junto con el Spec-Kit completo de 8 documentos en `docs/spec_kit/versiones/V3/`.
- **V4 Esquema Completo, Póster, Vídeos y Backup**: `MatchEntity` persiste `creationMode`, el único portero titular por equipo (`homeGoalkeeperName`, `homeGoalkeeperSaves`, `awayGoalkeeperName`, `awayGoalkeeperSaves`) y `customPosterBgUri` (con `bg_default_match_poster` como fondo predeterminado); `VideoHistoryScreen` aplica `imePadding()` y libera `ExoPlayer` con `stop()`, `clearMediaItems()` y `release()`; y `TournamentBackupManager` implementa `TournamentBackupContract` sobre `BackupDao`.

## 1. Algoritmo de Rachas de Izquierda a Derecha con 5 Círculos Base Blancos
- **Requerimiento**: En la sección principal deben mostrarse siempre 5 círculos blancos por defecto que se van llenando de izquierda a derecha conforme el equipo termina partidos (verde = victoria, rojo = derrota, gris = empate).
- **Decisión**:
  - Definir `enum class StreakSlotColor { WHITE_EMPTY, GREEN_WIN, RED_LOSS, GRAY_DRAW }`.
  - Si un equipo ha jugado $k$ partidos completados ($0 \le k \le 5$), se toman esos $k$ resultados en orden cronológico y se rellenan las posiciones $0 \dots k-1$ (de izquierda a derecha); las posiciones restantes $k \dots 4$ se rellenan con `WHITE_EMPTY` (círculo blanco).
  - Si el equipo ha jugado más de 5 partidos ($k > 5$), se toman los últimos 5 (`takeLast(5)`) y se colocan de izquierda a derecha en las posiciones $0 \dots 4$.

## 2. Separación entre "Ver Tarjeta Gráfica del Partido" (Tap) y "Editar Datos" (Botón Editar)
- **Requerimiento**: Al presionar la casilla de un partido en las jornadas, no debe abrir el formulario de carga de datos, sino una pestaña con la imagen de estadísticas (como la primera imagen de referencia) con goleadores, asistidores, atajadas y MVP, permitiendo cambiar el fondo (dejando el de la primera imagen como predeterminado). Los botones de editar, eliminar y compartir siguen en la tarjeta del partido. Además, en el formulario de edición, quitar el botón "Agregar" en las atajadas de portero.
- **Decisión**:
  - En `MatchCard`:
    - `Modifier.clickable { onOpenMatchPoster(matchId) }` abre `MatchStatsPosterDialog`.
    - El botón `IconButton(onClick = { onEditMatch(matchId) })` abre `MatchEditFormSheet`.
  - En `MatchEditFormSheet`, reemplazar la lista dinámica `SnapshotStateList<GoalkeeperSaveInput>` por dos campos únicos de estado (`homeGoalkeeperName` + `homeSavesCount` y `awayGoalkeeperName` + `awaySavesCount`), eliminando el botón `+ Agregar`.
  - En `MatchStatsPosterDialog`, renderizar el diseño exacto de la primera imagen sobre un `Box` cuyo fondo por defecto es `R.drawable.bg_default_match_poster` (el fondo oscuro/estadio de la primera imagen) y añadir un selector superior *"Cambiar Fondo"* que guarda la preferencia en `SettingsDataStore` o por partido.

## 3. Rediseño en 2 Pestañas para Agregar Equipo (Solución al Problema del Teclado)
- **Problema (Tercera Imagen)**: Cuando el buscador, la lista de clubes y el campo de texto del capitán están en la misma vista modal, al abrirse el teclado virtual en Android no se ve lo que el usuario escribe.
- **Decisión**: Implementar una máquina de estados `enum class AddTeamStep { STEP_1_SELECT_CLUB, STEP_2_ENTER_DETAILS }`:
  - En `STEP_1_SELECT_CLUB`, el usuario navega o busca el club cómodamente. Al seleccionarlo, el estado cambia a `STEP_2_ENTER_DETAILS`.
  - En `STEP_2_ENTER_DETAILS`, desaparece el catálogo y solo se muestran en la parte superior el escudo elegido, el campo de nombre del equipo (editable si es personalizado o de confirmación) y el campo **Nombre del Capitán**, con `Modifier.imePadding()`, garantizando un 100% de visibilidad mientras se escribe.

## 4. Corrección del Bug de Eliminación en Historial de Vídeos y Nuevo Selector
- **Problema (Cuarta Imagen)**: Al eliminar un historial, el vídeo subido seguía mostrándose en pantalla porque el `ExoPlayer` y el estado local del ítem no se limpiaban con una `key` única en el `LazyColumn`.
- **Decisión**:
  - En `VideoHistoryScreen`, usar `items(items = videos, key = { it.id })` dentro del `LazyColumn`.
  - Envolver el reproductor de cada tarjeta en un `DisposableEffect(video.id)` que invoque `exoPlayer.release()` apenas el `video.id` salga de la composición tras ejecutarse `videoHistoryDao.deleteById(video.id)`.
  - Simplificar el modal de creación para que solo contenga: (1) Dropdown de partidos completados con su marcador, (2) Selector de 2 botones con los dos equipos de ese partido, (3) TextField para el nombre del goleador, y (4) Los dos botones de la cuarta imagen (*Google Drive* / *Vídeo Local*).

## 5. Exportación e Importación Total (Menú de 3 Puntos) Excluyendo Vídeos Locales
- **Requerimiento**: Guardar y restaurar absolutamente todo (tabla, equipos, jornadas, partidos, resultados, estadísticas e historial) desde un menú de 3 puntos arriba a la derecha, filtrando el historial para que solo se exporten los vídeos con link de Google Drive (`videoSourceType == 'GOOGLE_DRIVE'`).
- **Decisión**:
  - `ExportTournamentDataUseCase` consulta todas las tablas de Room, filtra `video_highlights` con `WHERE videoSourceType = 'GOOGLE_DRIVE'`, empaqueta todo en `TournamentBackupPayload` (`@Serializable`) y lo escribe en el URI elegido por el usuario.
  - `ImportTournamentDataUseCase` lee el archivo JSON dentro de `database.withTransaction { ... }`, limpia el estado actual y restaura con sus IDs exactos los equipos, jornadas, partidos, eventos de jugadores (que alimentan automáticamente la tabla de posiciones y la tabla de estadísticas) y los vídeos de Google Drive.