# Guía Rápida y Validación Automatizada - V3

## 1. Ejecución de Pruebas y Compilación
```bash
# Ejecutar pruebas unitarias y de renderizado Top 10 en JVM (Robolectric + Compose)
./gradlew testDebugUnitTest

# Compilar APK Debug con lintDebug integrado
./gradlew assembleDebug
```

## 2. Casos Verificados Automatizadamente (`ShareStandingsTop10Test`)
1. **Recorte Estricto al Top 10**: Con 12 equipos en la tabla, `buildPayload` incluye exactamente 10 filas en `topTenTable` (posiciones `1..10`) y 3 en `topThreePodium`.
2. **Generación Off-Screen de PNG HD**: `renderToFile` escribe `shared_standings_top10.png` en `cacheDir` con dimensiones exactas `1080 x 1440 px` y tamaño no vacío.
3. **Componente Compose `ShareableStandingsCard`**: Renderiza el título oficial, el podio y únicamente los primeros 10 equipos sin mostrar el equipo 11 ni el 12.

## 3. Verificación Rápida en la App
1. Abrir **Inicio (Posiciones)** con equipos registrados.
2. Tocar el icono de **Compartir** en la esquina superior derecha de la sección **Posiciones**.
3. Confirmar que se abre el selector nativo de Android con la imagen PNG del Top 10 lista para enviar por WhatsApp o Telegram.
