# Spec v5: Tarjeta Compartible de Partido (Matchday Summary)

## 1. Formato y Estética General
- **Lienzo:** `1080 × 1080 px` (1:1) o `1080 × 1350 px` (4:5).
- **Fondo y Marco:** Degradado azul profundo a azul real con destellos geométricos, líneas de luz y partículas sutiles. Marco perimetral fino con brillo cian/azul y esquinas suavemente biseladas.

## 2. Estructura por Zonas (Arriba -> Abajo)
1. **Cabecera (Torneo + Escudos + Marcador):**
   - Centro arriba: Emblema del torneo + texto pequeño en mayúsculas (`tournamentName`).
   - Laterales: Escudo local (`homeBadge`) y visitante (`awayBadge`) con sus nombres en mayúsculas debajo.
   - Centro (entre escudos): Marcador grande (`homeScore - awayScore`) en blanco con resplandor/sombra.
2. **Cuerpo Estadístico (3 filas simétricas):**
   - Columna central: Etiquetas en mayúsculas (`GOLEADORES`, `ASISTIDORES`, `PARADAS`) con separadores horizontales finos.
   - Columnas laterales (Local izq / Visitante der): Cajas rectangulares con borde azul luminoso y relleno oscuro translúcido.
   - Contenido por fila: Jugador(es) + icono de métrica (`⚽`, `👟`, `🧤`) repetido según conteo + `(N)`. Ej: `Mbappé ⚽⚽ (2)`, `Joan García 🧤🧤🧤🧤 (4)`. Si está vacío, mostrar `—`.
3. **Pie (MVP):**
   - Centrado al final: Título `MVP` en dorado/ámbar + línea divisoria + `[mvpName]  [mvpRating] ⭐`.

## 3. Modelo de Datos (Android)
```kotlin
data class StatEntry(val playerName: String, val count: Int)

data class MatchShareUiModel(
    val tournamentName: String,
    val tournamentLogo: Any?, // DrawableRes / Uri
    val homeTeamName: String,
    val homeBadge: Any?,      // DrawableRes / Uri
    val awayTeamName: String,
    val awayBadge: Any?,      // DrawableRes / Uri
    val homeScore: Int,
    val awayScore: Int,
    val homeScorers: List<StatEntry>,
    val awayScorers: List<StatEntry>,
    val homeAssists: List<StatEntry>,
    val awayAssists: List<StatEntry>,
    val homeSaves: List<StatEntry>,
    val awaySaves: List<StatEntry>,
    val mvpName: String,
    val mvpRating: Double
)
```

## 4. Implementación Android y Reglas Anti-Desborde
- **Renderizado Off-Screen:**
  - *Jetpack Compose:* Montar Composable de tamaño fijo (`1080×1080` o `1080×1350`) y capturar mediante `Picture` / `RenderNode` (API 29+) o `Canvas` / `drawIntoCanvas` hacia `Bitmap` (sin depender de scroll o teclado).
  - *XML/Views:* Inflar en `FrameLayout` con `MeasureSpec.EXACTLY` y dibujar en `Bitmap`.
- **Escudos en Bitmap:** Precargar con Coil/Glide usando `allowHardware(false)` para evitar crash de software rendering.
- **Límite de Iconos:** Si `count >= 4` (o hay múltiples jugadores), limitar repetición visual a máx. `3–4` iconos y priorizar el texto `(N)` para evitar desbordes horizontales.
- **Altura Dinámica:** Cajas estadísticas con `wrapContentHeight` (igualando altura mínima con su caja pareja) para que listas largas nunca pisen el bloque `MVP`.

## 5. Exportación y Compartir
- Guardar `Bitmap` como PNG/JPEG en `context.cacheDir/shares/` (no contaminar galería).
- Exponer URI mediante `FileProvider`.
- Lanzar `Intent.ACTION_SEND` (`image/png`) con `Intent.FLAG_GRANT_READ_URI_PERMISSION`.

## 6. Plantilla de Texto Plano (Caption / Copiar)
```text
🏆 [tournamentName] — Jornada [N]

[homeTeamName] [homeScore] - [awayScore] [awayTeamName]

⚽ GOLEADORES
• [homeTeamName]: [Jugador] ([N])
• [awayTeamName]: [Jugador] ([N])

👟 ASISTIDORES
• [homeTeamName]: [Jugador] ([N])
• [awayTeamName]: [Jugador] ([N])

🧤 PARADAS
• [homeTeamName]: [Portero] ([N])
• [awayTeamName]: [Portero] ([N])

⭐ MVP: [mvpName] — [mvpRating]
```