# Plan de Trabajo por Fases - V3 ("La liga Alfa Bravo")

## Fase Única: Exportación y Vista Previa Gráfica de la Tabla Oficial (Top 10)
- [x] **Tarea S.1**: Implementar `ShareableStandingsCard.kt` en `ui/standings/` y el renderizador Canvas con Podio Top 3 + Tabla con escudo, estadísticas (`PJ`, `G`, `E`, `P`), puntos en verde neón y rachas de 5 partidos, restringida estrictamente a `.take(10)`.
- [x] **Tarea S.2**: Implementar `ShareStandingsGraphicUseCase.kt` en `domain/usecase/` que tome los primeros 10 equipos de la tabla actual, resuelva sus escudos con Coil en `64x64 px`, exporte `shared_standings_top10.png` (`1080 x 1440 px`) a `cacheDir`, recicle los bitmaps y lance `Intent.ACTION_SEND` con `FileProvider`.
- [x] **Tarea S.3**: Conectar el botón de **Compartir Tabla** y vista previa en la cabecera de `StandingsScreen.kt` (Apartado 1) con `StandingsViewModel.shareTopTen()`, validado mediante pruebas automatizadas Robolectric/Compose (`ShareStandingsTop10Test`) y `./gradlew assembleDebug`.
