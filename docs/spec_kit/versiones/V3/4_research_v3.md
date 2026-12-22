# Decisiones Técnicas y Alternativas Evaluadas - V3

## 1. Renderizado en Canvas Nativo vs Captura de Vista Compose
| Opción | Ventaja | Desventaja | Decisión |
| :--- | :--- | :--- | :--- |
| `Canvas` sobre `Bitmap` (`1080x1440`) | Resolución fija garantizada en cualquier pantalla y ejecución 100% en `Dispatchers.IO`. | Requiere código explícito de dibujo. | **Elegida** para exportación PNG determinista. |
| `Picture` / `View.drawToBitmap()` | Reutiliza directamente nodos de UI. | Depende del ancho del dispositivo y del hilo principal. | Descartada para el archivo exportado; se mantiene `ShareableStandingsCard` para vista previa en Compose. |

## 2. Límite Estricto de 10 Equipos (`.take(10)`)
- **Problema**: Un torneo con 20 o 32 equipos generaría imágenes demasiado altas, ilegibles en WhatsApp y costosas en RAM.
- **Decisión**: Recortar siempre con `standings.take(10)` al construir `StandingsSharePayload`, asegurando que como máximo se decodifiquen 10 miniaturas de `64x64 px` (~160 KB en total) y que las 10 filas encajen con tipografía legible dentro del lienzo `1080 x 1440 px`.

## 3. Compatibilidad de Rachas V3 + V4
- El renderizador dibuja los 5 espacios de izquierda a derecha: los partidos jugados conservan su color e icono distintivo (`✓` verde, `−` gris, `✕` rojo con doble anillo) y los espacios aún no jugados se muestran como círculos blancos neutros, manteniendo coherencia total con la tabla principal.
