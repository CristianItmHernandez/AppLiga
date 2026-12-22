# Spec v5: Validaciones, Estabilidad y Reglas de Negocio

## 1. Validaciones de Formulario (Mostrar error inline por campo)
- **Equipo repetido en partido:** Validar `localId != visitanteId`. Error: `"Un equipo no puede jugar contra sí mismo"`.
- **Equipo duplicado en jornada:** Verificar que ni `localId` ni `visitanteId` tengan ya un partido en la misma jornada. Error: `"El equipo [Nombre] ya juega en esta jornada"`.
- **Campos vacíos:** Bloquear guardado si faltan equipos o si nombres están vacíos (`.trim().isEmpty()`). Error: `"Campo obligatorio"`.
- **Calificación MVP:** Validar formato numérico y rango `0.0` a `10.0`. Error: `"Ingresa un valor entre 0.0 y 10.0"`.

## 2. Prevención de Cierres (Crash-Free)
- **PROHIBIDO** usar `!!` (not-null assertion). Usar llamadas seguras `?.` y valores por defecto.
- Usar `.firstOrNull()` / `.getOrNull(index)` en lugar de acceso directo por índice `[0]`.
- Envolver carga de escudos/URIs en `try/catch` con un ícono genérico de respaldo si el archivo no existe.

## 3. Borrado de Jornadas y Equipos que Descansan
- **Limpieza automática en cascada (`@Transaction`):** Al eliminar un partido, consultar `count` de partidos restantes en esa jornada. Si `count == 0`, eliminar automáticamente los registros de **equipos que descansan** de esa jornada (evitar descansos huérfanos).
- **Borrar jornada completa:** Mostrar `AlertDialog` de confirmación y eliminar en orden: `videos/eventos -> partidos -> descansos -> jornada`.

## 4. Selector de Goleador en Videos (Combo-Box)
- Reemplazar `TextField` libre por `ExposedDropdownMenuBox` (Combo-Box).
- **Fuente de datos:** Lista de jugadores con goles registrados en ese partido (o plantilla del partido).
- **Estado vacío:** Si no hay goleadores registrados aún, deshabilitar acción y mostrar aviso: `"Agrega al menos un goleador primero"`.

## 5. Marcador Automático (Sin sumatoria manual)
- **Eliminar** inputs manuales o botones `+ / -` para el marcador global.
- **Cálculo reactivo:**
  - `golesLocal = goleadoresLocal.sumOf { it.cantidad }` (o `.size` si es 1 registro por gol).
  - `golesVisitante = goleadoresVisitante.sumOf { it.cantidad }`.
- El marcador se recalcula instantáneamente al agregar o quitar un goleador.