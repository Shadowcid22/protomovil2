# Plan de Robustez para Validación de Prácticas

Este plan se enfoca en mejorar la pantalla de validación en Android para asegurar que los datos se procesen correctamente y facilitar el diagnóstico de problemas de conexión con el servidor.

## User Review Required

> [!IMPORTANT]
> El problema principal detectado es una discrepancia de tipos en el **servidor Node.js** (ObjectId vs String). Mientras aplicas el fix en el servidor, este cambio en Android añadirá herramientas para verificar qué está llegando realmente desde la API.

## Proposed Changes

### [UI Components]

#### [MODIFY] [InstitutionValidatePracticesPage.kt](file:///D:/protomovil2/app/src/main/java/com/example/desarrolloappmobili/ui/screens/InstitutionValidatePracticesPage.kt)
*   **Botón de Refrescar**: Se añadirá un icono en la parte superior derecha para reintentar la carga de datos sin tener que salir de la pantalla.
*   **Logs de Depuración**: Se incluirán mensajes de consola (`Log.d`) para imprimir cuántos estudiantes y postulaciones se están recibiendo, ayudando a confirmar si el servidor está devolviendo una lista vacía.
*   **Cruce de Datos Mejorado**: Se optimizará el `find` de estudiantes para que sea insensible a espacios en blanco accidentales que puedan venir del servidor.
*   **Estado Visual de Error**: Si la API devuelve un error (como 404 o 500), se mostrará un mensaje descriptivo en lugar de una pantalla vacía.

## Verification Plan

### Manual Verification
*   Presionar el botón de refrescar y verificar que se disparen las peticiones de red en el Logcat.
*   Confirmar que, una vez corregido el servidor, las tarjetas aparezcan automáticamente al refrescar.
