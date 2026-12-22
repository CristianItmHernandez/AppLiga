# Especificación Funcional y Criterios de Aceptación - V3 ("La liga Alfa Bravo")

## 1. Resumen Ejecutivo
Permite exportar y compartir en un toque una imagen HD (`1080 x 1440 px`) de la clasificación oficial desde la pantalla de Inicio, mostrando el Podio Top 3 y la tabla limitada a los primeros 10 equipos con sus estadísticas y rachas.

---

## 2. Acción Rápida en Apartado 1 (Inicio)
- **Ubicación**: Encabezado superior de `StandingsScreen` junto al título **Posiciones**.
- **Control Visual**: Botón de acción con icono de compartir (`Icons.Default.Share`), habilitado únicamente cuando existe al menos 1 equipo registrado en la tabla.
- **Vista Previa In-App**: Componente composable `ShareableStandingsCard` reutilizable para previsualización visual consistente con el PNG exportado.

---

## 3. Contenido Exacto del Gráfico Exportado (Top 10)
1. **Encabezado Oficial**:
   - Trofeo dorado + título **"La liga Alfa Bravo - Tabla Oficial (Top 10)"** y subtítulo **"CLASIFICACIÓN GENERAL"**.
2. **Podio Superior (Top 3)**:
   - Muestra 1° puesto al centro (mayor tamaño y corona dorada), 2° a la izquierda y 3° a la derecha, con escudo, nombre y puntos.
   - Si hay menos de 3 equipos registrados, adapta las posiciones disponibles sin fallar.
3. **Tabla Clasificatoria (Máximo 10 Equipos)**:
   - Si existen más de 10 equipos en el torneo, solo incluye los puestos `1` al `10` según el orden oficial (`Pts` DESC, `DG` DESC, `GF` DESC, nombre ASC).
   - Columnas obligatorias: `#`, `Equipo` (escudo circular + nombre a 1 línea con elipsis), `PJ`, `G`, `E`, `P`, `Pts` (resaltado en verde neón `#2ECC71`) y `Últimos 5`.
   - Indicadores de racha: victoria en verde (`✓`), empate en gris (`−`), derrota en rojo con anillo blanco (`✕`) y casillas pendientes en blanco neutro hasta completar 5 espacios de izquierda a derecha.

---

## 4. Flujo de Compartición Nativa
- Al pulsar compartir, la imagen PNG se escribe en `cacheDir/shared_standings_top10.png` y se expone mediante `FileProvider` con `Intent.ACTION_SEND` (`image/png`) y permiso temporal `FLAG_GRANT_READ_URI_PERMISSION`.
- Si ocurre cualquier error de E/S o carga de escudos, la pantalla muestra un mensaje claro en `Snackbar` sin cerrar la aplicación.
