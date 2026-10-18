# Walkthrough - Filtro Funcional por Ubicación y Especialidad

He implementado un sistema de filtrado avanzado y dinámico en la pantalla principal del alumno (`StudentHomePage.kt`), permitiendo búsquedas precisas por **Región**, **Comuna** y **Áreas de Interés**.

## Cambios Principales

### 1. Panel de Filtros Renovado
- Se reemplazó el panel estático por un overlay interactivo que permite seleccionar:
    - **Ubicación Dinámica**: Seleccionar una región carga automáticamente las comunas correspondientes usando el servicio `LocationData`.
    - **Áreas de Interés**: Una cuadrícula táctil para elegir múltiples especialidades (Programación, Gastronomía, etc.).
- Se añadieron botones de **"Limpiar"** y **"Aplicar"** para un control total del usuario.

### 2. Lógica de Filtrado Multicriterio
- La lista de ofertas ahora se actualiza en tiempo real combinando:
    - Texto ingresado en la barra de búsqueda.
    - Ubicación geográfica (Región y/o Comuna).
    - Múltiples sectores técnicos seleccionados.
- Si no hay coincidencias, se muestra un mensaje informativo amigable.

### 3. Chips de Control
- Se añadieron **Chips interactivos** en la parte superior de la lista que muestran los filtros activos.
- Los usuarios pueden eliminar un filtro específico (como una comuna o especialidad) simplemente tocando la "X" del chip, sin necesidad de abrir el panel de nuevo.

---
> [!TIP]
> **Cómo probarlo:**
> 1. Toca el icono de filtro al lado del buscador.
> 2. Selecciona una región (ej: Región Metropolitana).
> 3. Abre el desplegable de Comuna y verás las ciudades locales.
> 4. Selecciona un área (ej: Programación) y pulsa **Aplicar**.
> 5. ¡Listo! Verás solo las prácticas que cumplen con todos tus criterios.
