# Suite de Pruebas Automatizadas (Testing Skill) y Validación - V4

## 1. Nueva Skill de Pruebas Automatizadas (Robolectric + Turbine + Room In-Memory)
En lugar de depender solo de pruebas manuales lentas, la V4 utiliza una **Skill de Verificación Reactiva en JVM** que valida las reglas críticas en segundos sin abrir emulador:

```bash
# Ejecutar la suite completa de pruebas automatizadas V4
./gradlew testDebugUnitTest

# Compilar e instalar el APK final
./gradlew assembleDebug && ./gradlew installDebug
```

### Casos de Prueba Automatizados Incluidos en `app/src/test/`:
1. **`FiveDotsStreakUseCaseTest`**:
   - Verifica que un equipo con $0$ partidos tenga `[WHITE, WHITE, WHITE, WHITE, WHITE]`.
   - Verifica que tras ganar el partido 1, perder el 2 y empatar el 3, el arreglo sea exactamente `[GREEN, RED, GRAY, WHITE, WHITE]` (llenado estricto de izquierda a derecha).
2. **`VideoHistoryDeletionFlowTest` (con CashApp Turbine)**:
   - Inserta un vídeo en Room In-Memory, recolecta el `Flow` con `turbine`, invoca `deleteHighlight(id)` y afirma (`assertThat(awaitItem()).isEmpty()`) que el vídeo desaparece inmediatamente del flujo de la UI.
3. **`TournamentBackupRoundTripTest`**:
   - Crea equipos, jornadas, actas de partidos con MVP/atajadas, 1 vídeo de Google Drive y 1 vídeo local.
   - Ejecuta `exportToJsonString()`, verifica que el vídeo local **no** fue incluido y que el de Google Drive **sí** está.
   - Limpia la base de datos, ejecuta `importFromJsonString()` y comprueba que la tabla de posiciones, rachas, jornadas, estadísticas e historial de Drive se reconstruyen al 100% de forma automática.

---

## 2. Verificación Visual Rápida en Dispositivo
1. **Rachas Izquierda a Derecha**: En la página principal, comprobar los 5 círculos blancos iniciales y cómo se pintan de izquierda a derecha en verde, rojo o gris.
2. **Presionar Partido vs Editar Partido**:
   - Tocar la tarjeta de un partido de jornada: verificar que abre la pestaña con la imagen de estadísticas (goleadores, asistidores, atajadas y MVP) con el fondo predeterminado y el botón para cambiar el fondo.
   - Tocar el botón "Editar" del partido: verificar que en la sección de atajadas ya **no** aparece el botón "Agregar".
3. **Agregar Equipo en 2 Pasos**: Tocar el botón central `+`, elegir primero el club en la primera pestaña y confirmar que pasa a la segunda pestaña donde se escribe el nombre del capitán viendo claramente lo que se escribe.
4. **Historial de Goles**: Elegir un partido completado con su marcador, seleccionar uno de los 2 equipos, escribir el nombre del goleador y subir el vídeo (con los botones de Drive o Local). Eliminar un vídeo y comprobar que desaparece al instante.
5. **Menú de 3 Puntos (Importar / Exportar)**: En la esquina superior derecha, pulsar los 3 puntos (`⋮`), exportar el archivo de respaldo, borrar datos o cambiar de dispositivo e importar el archivo verificando que todo se llena automáticamente.