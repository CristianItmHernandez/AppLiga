# Constitución del Proyecto: La liga Alfa Bravo (Android Kotlin - V3)

## 1. Resultado Esperado
Garantizar que la generación y compartición gráfica de la tabla oficial (**Top 10**) opere con consumo acotado de memoria RAM, arquitectura limpia de tres capas y persistencia reactiva en Room SQLite.

## 2. Principios Innegociables de Ingeniería
- **Identidad Oficial**: El nombre oficial visible en encabezados y gráficos exportados es **"La liga Alfa Bravo"**, acompañado del icono adaptativo de la Copa.
- **Eficiencia de RAM (Zero-Bloat)**:
  - Toda exportación gráfica de la tabla de posiciones se recorta estrictamente a los primeros 10 clubes (`.take(10)`).
  - Los escudos cargados con **Coil** para composición off-screen se escalan a `64x64 px` con `allowHardware(false)` y se reciclan (`Bitmap.recycle()`) en bloques `finally` inmediatamente después de generar el PNG.
  - El archivo temporal `shared_standings_top10.png` se sobrescribe en `context.cacheDir` para evitar acumulación de archivos en almacenamiento interno.
- **Arquitectura MVI / MVVM Limpia (3 Capas)**:
  - `ui`: Jetpack Compose puro (`StandingsScreen` y `ShareableStandingsCard`), sin acceso directo a `FileOutputStream` ni `Canvas` de exportación.
  - `domain`: Caso de uso `ShareStandingsGraphicUseCase` ejecutado en `Dispatchers.IO` y modelos inmutables (`StandingsSharePayload`, `StandingWithStreakUiModel`).
  - `data`: Room SQLite como única fuente de verdad (`StandingsDao` y `MatchDao`).
- **Validación Continua**: `./gradlew testDebugUnitTest` y `./gradlew assembleDebug` (con `lintDebug` integrado) deben finalizar sin errores.
