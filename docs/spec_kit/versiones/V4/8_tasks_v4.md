# Plan de Trabajo por Fases - V4 ("La liga Alfa Bravo")

## Fase 1: Rachas de Izquierda a Derecha (5 Círculos Blancos) y Rediseño de Agregar Equipo en 2 Pasos
- [x] **Tarea 1.1**: Actualizar `GetTeamStreaksUseCase` y construir el componente `FiveDotsStreakRow` en el Apartado 1 para que muestre siempre 5 círculos blancos iniciales y los vaya pintando de **izquierda a derecha** (Verde si gana, Rojo si pierde, Gris si empata).
- [x] **Tarea 1.2**: Rediseñar `AddTeamTwoStepSheet` (Botón Central `+`) dividiéndolo en 2 pestañas/pasos: **Paso 1** para buscar y elegir el club del catálogo, y **Paso 2** (con `imePadding()` despejado en la parte superior) para ver el escudo, escribir el nombre del equipo/capitán con visibilidad total y confirmar.

## Fase 2: Nueva Pestaña Gráfica al Presionar Partido y Quitar "Agregar" en Porteros
- [x] **Tarea 2.1**: En `MatchEditFormSheet` (segunda imagen), eliminar el botón **"+ Agregar"** de la sección de atajadas, dejando únicamente el campo fijo del portero titular de cada equipo y su cantidad de atajadas.
- [x] **Tarea 2.2**: Crear `MatchStatsPosterDialog` (primera imagen) con el diseño de goleadores, asistidores, atajadas, MVP, escudos y nombres dinámicos según el partido, incluyendo el fondo de la primera imagen como predeterminado y la opción de **"Cambiar Fondo"**.
- [x] **Tarea 2.3**: Configurar las tarjetas de partido en la sección de jornadas para que al **presionar la casilla del partido** se abra la nueva pestaña `MatchStatsPosterDialog`, manteniendo en la tarjeta los botones independientes para **Editar**, **Eliminar** y **Compartir**.

## Fase 3: Rediseño del Historial de Goles, Fix de Eliminación y Menú de 3 Puntos (Importar/Exportar)
- [x] **Tarea 3.1**: Actualizar `VideoHistoryScreen` (cuarta imagen) para que al agregar un historial se elija un **partido ya completado con su marcador**, se seleccione **uno de los dos equipos**, se escriba el **nombre del goleador** y solo se muestren los botones de vídeo en **Google Drive** o **Local**.
- [x] **Tarea 3.2**: Corregir el borrado en `VideoHistoryScreen` y `VideoHistoryViewModel` (usando `key = { it.id }` en `LazyColumn` y liberación inmediata de `ExoPlayer` en `DisposableEffect`) para que al eliminar un historial desaparezca inmediatamente y no se siga mostrando el vídeo subido.
- [x] **Tarea 3.3**: Añadir el menú de **3 puntos (`⋮`) en la esquina superior derecha** del `TopAppBar` e implementar `ExportTournamentDataUseCase` e `ImportTournamentDataUseCase` para guardar y restaurar automáticamente **TODOS** los datos (tabla, equipos, jornadas, partidos, resultados, estadísticas e historial únicamente con links de Google Drive, excluyendo vídeos locales).

## Fase 4: Pruebas con Nueva Testing Skill (Robolectric + Turbine + Compose UI)
- [x] **Tarea 4.1**: Configurar y ejecutar la nueva suite de pruebas automatizadas (`FiveDotsStreakUseCaseTest`, `VideoHistoryDeletionFlowTest` con Turbine, `TournamentBackupRoundTripTest`, `ShareStandingsTop10Test` y `V4SpecCompletenessTest`) junto con `./gradlew assembleDebug` y `lintDebug`.