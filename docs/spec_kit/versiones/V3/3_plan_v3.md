# Plan Arquitectónico y Estructura Técnica - V3 ("La liga Alfa Bravo")

## 1. Decisiones de Diseño
- **Renderizado Off-Screen en `Dispatchers.IO`**: `ShareStandingsGraphicUseCase` construye un `Bitmap` `ARGB_8888` de `1080 x 1440 px` con `android.graphics.Canvas`, evitando depender de una captura de pantalla visible o del tamaño físico del teléfono.
- **Componente Gemelo en Compose (`ShareableStandingsCard`)**: Replica la jerarquía visual (encabezado, podio Top 3 y filas Top 10) en `ui/standings/ShareableStandingsCard.kt` para previsualización y pruebas de UI en Compose.
- **Gestión Determinista de Memoria**: Precarga como máximo 10 escudos a `64 x 64 px` y libera tanto los escudos como el lienzo principal antes de abrir el chooser de Android.

## 2. Archivos Involucrados
```text
app/src/main/java/com/hograna/liga/
├── domain/
│   ├── model/
│   │   └── StandingsSharePayload.kt          // Contratos StandingsSharePayload y StandingWithStreakUiModel
│   └── usecase/
│       └── ShareStandingsGraphicUseCase.kt   // Recorte Top 10, render PNG 1080x1440 e Intent.ACTION_SEND
└── ui/
    └── standings/
        ├── StandingsViewModel.kt             // Acción shareTopTen() y manejo reactivo de errores
        ├── StandingsScreen.kt                // Botón de compartir en cabecera y diálogo opcional de vista previa
        └── ShareableStandingsCard.kt         // Tarjeta visual Compose del Top 10
```
