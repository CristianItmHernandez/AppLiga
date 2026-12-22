# Especificación Funcional y Criterios de Aceptación - V4 ("La liga Alfa Bravo")

## 1. Barra Superior (TopAppBar) y Menú de 3 Puntos (Importar / Exportar Todo)
- **Esquina Superior Izquierda**: Botón con **símbolo de Historial** que abre el modal con el historial completo de rachas de todos los equipos.
- **Centro**: Título **"La liga Alfa Bravo"**.
- **Esquina Superior Derecha**:
  1. Icono de **Ajustes** (Modo Día/Noche, tipografías).
  2. **Menú de 3 Puntos (`⋮` MoreVert Icon)**: Despliega las opciones:
     - **Exportar Datos (Backup)**: Guarda en un archivo `.json` descargable/compartible **TODOS** los datos de la app: equipos agregados (incluyendo capitanes y escudos), jornadas, partidos, resultados y actas completas (goles, goleadores, asistencias, atajadas, tarjetas, MVP), llaves de eliminatorias, tabla de posiciones, tabla de estadísticas y el **historial de vídeos únicamente con links de Google Drive** (excluyendo automáticamente los vídeos subidos desde el almacenamiento local del teléfono).
     - **Importar Datos (Restaurar)**: Abre el selector de archivos del sistema para elegir un archivo de respaldo previamente exportado; al seleccionarlo, restaura y llena automáticamente toda la aplicación (tabla, equipos, jornadas, estadísticas, eliminatorias e historial de Google Drive) en una sola operación.

---

## 2. Apartado 1: Tabla de Posiciones y Nuevo Sistema de Rachas (Izquierda a Derecha)
- **Podio Superior (Top 3)** y botón para **Compartir Imagen del Top 10** de la tabla.
- **Regla Visual de las Rachas ("Últimos 5") en la Tabla Principal**:
  - Cada equipo muestra siempre una fila de **5 círculos fijos**.
  - **Estado Inicial (Sin jugar)**: Los 5 círculos se muestran **blancos** (vacíos/neutros).
  - **Llenado de Izquierda a Derecha**: A medida que el equipo finaliza partidos en la sección de jornadas, los círculos blancos se van rellenando en orden cronológico **de izquierda a derecha** ($1^\circ$ círculo a la izquierda $\rightarrow 5^\circ$ círculo a la derecha):
    - **Ganó el partido**: Círculo de color **Verde** (`#16A34A`).
    - **Perdió el partido**: Círculo de color **Rojo** (`#EF4444`).
    - **Empató el partido**: Círculo de color **Gris** (`#64748B`).
  - Cuando el equipo supera los 5 partidos jugados, la ventana muestra los 5 más recientes manteniendo el orden de lectura de izquierda a derecha, y el historial completo puede verse en el botón superior izquierdo.

---

## 3. Módulo Central [+]: Rediseño en 2 Pestañas/Pasos al Agregar Equipo
Para evitar que el teclado oculte lo que se escribe (como ocurría al tener el buscador de clubes y el campo de texto en la misma vista), el registro de equipo se divide en **2 pasos claros (Pestaña 1 $\rightarrow$ Pestaña 2)**:
- **Paso / Pestaña 1: Elegir el Club**:
  - Muestra exclusivamente el buscador, los filtros por liga/continente (Champions, Europa League, Libertadores, Liga Colombiana, Liga Mexicana, América, Europa, Asia, África) y la cuadrícula/lista de clubes con su escudo (o el botón para subir escudo personalizado).
  - Al tocar un club de la lista, avanza automáticamente a la **Pestaña 2**.
- **Paso / Pestaña 2: Datos del Equipo y Confirmación**:
  - Vista limpia en la parte superior de la pantalla (con soporte `imePadding` para que el teclado jamás cubra los textos) mostrando en grande el escudo seleccionado.
  - Permite ver/confirmar el **Nombre del Equipo** y escribir con total visibilidad el **Nombre del Capitán**.
  - Botón grande de **"Confirmar y Agregar Equipo"** y botón "Atrás" por si desea cambiar de club.

---

## 4. Apartado 2: Partidos, Vista Gráfica al Presionar y Formulario Simplificado de Porteros

### A. Nuevo Comportamiento al Presionar la Casilla de un Partido (Pestaña de Vista Gráfica)
- **En la lista de Jornadas / Eliminatorias**:
  - Cada tarjeta de partido conserva visibles sus botones de acción rápida: **Editar** (icono de lápiz para ingresar/modificar los datos del acta), **Eliminar** (icono de papelera) y **Compartir** (icono de WhatsApp/compartir).
  - **Al presionar directamente sobre la casilla del partido**: Ya **no** abre el formulario de edición de datos, sino que abre una **Pestaña / Pantalla de Vista Previa del Póster del Partido** (tal cual el diseño de la primera imagen de referencia):
    - Muestra el diseño gráfico con los escudos y nombres de los dos equipos según el partido seleccionado, el marcador final, la sección de **Goleadores**, **Asistidores**, **Atajadas de Portero** y el badge destacado del **MVP del partido con su puntuación decimal (`9.9`)**.
    - **Fondo Personalizable**: Incluye por defecto el **fondo estético de la primera imagen como predeterminado**, y en la parte inferior/superior de esa pestaña ofrece un botón **"Cambiar Fondo"** (permitiendo elegir entre fondos predefinidos de estadio/champions o una imagen de la galería) antes de compartir o guardar.

### B. Simplificación al Ingresar las Atajadas de Portero (Modal de Edición de Datos)
- Al tocar el botón **"Editar"** del partido (segunda imagen de referencia):
  - En la sección de **Atajadas de Portero**, se **elimina el botón "+ Agregar"**.
  - Solo existe **1 campo fijo de portero por cada equipo** (Nombre del portero local + cantidad de atajadas, y Nombre del portero visitante + cantidad de atajadas), sin opción ni necesidad de añadir más porteros adicionales.

---

## 5. Apartado 3: Tabla General de Estadísticas
- Mantiene las 3 pestañas principales en orden: **Máximos Goleadores**, **Máximos Asistidores** y **Máximos Atajadores**, además de **Tarjetas Amarillas** y **Tarjetas Rojas**, ordenadas de mayor a menor.

---

## 6. Apartado 4: Rediseño del Historial de Vídeos y Corrección de Eliminación
- **Formulario Simplificado al Subir Vídeo**:
  1. **Selector de Partido Completado**: Despliega únicamente los partidos ya finalizados con su marcador (ej. `Real Madrid 2 - 1 Chelsea`).
  2. **Elección de Uno de los Dos Equipos**: Una vez elegido el partido, muestra únicamente **2 botones/chips seleccionables** correspondientes a los dos clubes que jugaron ese partido.
  3. **Nombre del Goleador**: Un único campo de texto claro para escribir el nombre del goleador.
  4. **Botones de Fuente de Vídeo (Cuarta Imagen)**: Se conservan únicamente los dos botones limpios de origen: **"Link de Google Drive"** y **"Vídeo Local (Galería)"**.
- **Corrección Definitiva al Eliminar un Historial**:
  - Cuando el usuario presiona eliminar sobre un vídeo del historial:
    1. Se detiene y libera inmediatamente la instancia del reproductor de ese ítem.
    2. Se ejecuta el `DELETE` en Room SQLite.
    3. La lista reactiva (`StateFlow`) con `key = { it.id }` remueve instantáneamente la tarjeta y el reproductor de la pantalla para que el vídeo eliminado **nunca más quede pegado o visible**.