# Constitución del Proyecto: La liga Alfa Bravo (Android Kotlin - V4)

## 1. Principios Innegociables de Ingeniería
- **Identidad Oficial**: El nombre de la aplicación es **"La liga Alfa Bravo"** (`AndroidManifest.xml` y `strings.xml`), con icono adaptativo (`ic_launcher`) de la Copa de la Champions League.
- **Eficiencia de RAM y Reactividad Estricta (Zero-Bloat)**:
  - Uso estricto de `LazyColumn` y `LazyRow` con claves únicas (`key = { it.id }`) para garantizar que al eliminar un ítem (como un vídeo del historial o un partido) el nodo desaparezca instantáneamente de la UI y se libere su memoria.
  - Liberación obligatoria de `ExoPlayer` (`player.stop()`, `player.clearMediaItems()`, `player.release()`) inmediatamente al eliminar un registro de vídeo o al salir de la pestaña.
  - Serialización ligera con **Kotlinx Serialization (`kotlinx.serialization.json`)** para la exportación e importación completa de la base de datos en un único archivo `.json` sin cargar objetos pesados en memoria.
- **Arquitectura MVI / MVVM Limpia (3 Capas)**:
  - `ui`: Jetpack Compose puro con manejo de `imePadding()` / `WindowInsets.ime` en flujos de múltiples pasos para que el teclado nunca tape los campos de entrada.
  - `domain`: Casos de uso atómicos en Kotlin (importador/exportador JSON, motor de rachas de izquierda a derecha, renderizador de póster de partido con fondo intercambiable).
  - `data`: Room SQLite local (Single Source of Truth) con transacciones `@Transaction` + **Jetpack DataStore Preferences**.
- **Nuevo Estándar de Pruebas Automatizadas (Testing Skill)**:
  - Se reemplaza el smoke test puramente manual por una suite de pruebas automatizadas en JVM usando **Robolectric + Room In-Memory Database + CashApp Turbine (Flow Testing) + Compose UI Test**, ejecutable con `./gradlew testDebugUnitTest`.
- **Comando Único de Compilación**: `./gradlew assembleDebug` compila, valida y genera el APK listo para instalar.