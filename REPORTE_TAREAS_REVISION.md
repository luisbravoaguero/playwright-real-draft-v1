# Revisión rápida de la base de código: problemas detectados y tareas propuestas

## 1) Tarea para corregir un error tipográfico
**Problema detectado**
- En `EmisionPolizaAutoNuevoPage`, el parámetro `procinvia` está mal escrito; debería ser `provincia` para mantener consistencia semántica y legibilidad.

**Ubicación**
- `src/main/java/com/mapfre/playwright/pageobjects/poliza/auto/emsion/EmisionPolizaAutoNuevoPage.java`

**Tarea propuesta**
- Renombrar el parámetro `procinvia` a `provincia` y actualizar su uso interno.
- Revisar si existen otros errores tipográficos cercanos (`summaryHeaderPolizaEmitada`, `nFinaciamiento`, paquete `emsion`) y crear subtareas de limpieza nomenclatural sin romper compatibilidad.

**Criterio de aceptación**
- El método queda con nombres correctos y coherentes en firma y cuerpo.
- No se introducen cambios funcionales en el flujo.

---

## 2) Tarea para solucionar un fallo funcional
**Problema detectado**
- En el llenado de “Datos del vehículo”, las respuestas de radio parecen estar cruzadas:
  - `nGaraje` recibe `responderAutoConducidoPorUnaPersona`.
  - `nUnicoConductor` recibe `responderGuardaElAutoEnUnGaraje`.
- Por los nombres de variables, lo esperado sería la asignación inversa.

**Ubicación**
- `src/main/java/com/mapfre/playwright/pageobjects/poliza/auto/emsion/EmisionPolizaAutoNuevoPage.java`

**Tarea propuesta**
- Corregir el mapeo de respuestas para que cada pregunta alimente el `name` de radio correspondiente.
- Añadir logs de dominio (sin `System.out.println`) para facilitar trazabilidad durante ejecución.

**Criterio de aceptación**
- El formulario persiste correctamente cada respuesta en su campo UI objetivo.
- La emisión no falla por selección inconsistente de radios.

---

## 3) Tarea para corregir comentario/discrepancia de documentación
**Problema detectado**
- Hay una discrepancia entre comentarios/documentación y la ruta real usada para exportación:
  - Comentarios y JavaDoc mencionan `target/Export/...` (E mayúscula).
  - El código usa `target/export/...` (e minúscula).
- Además, en `DocumentosSctrPage` un comentario habla de usar `Export` mayúscula, pero el `Paths.get(...)` está en minúscula.

**Ubicación**
- `src/main/java/com/mapfre/playwright/support/export/SctrExportService.java`
- `src/main/java/com/mapfre/playwright/pageobjects/poliza/sctr/DocumentosSctrPage.java`

**Tarea propuesta**
- Unificar convención de ruta (`export` o `Export`) en código y comentarios.
- Actualizar JavaDoc y comentarios para reflejar exactamente la implementación final.

**Criterio de aceptación**
- Comentarios y JavaDoc describen la ruta real sin contradicciones.
- No hay ambigüedad para usuarios Linux/CI (case-sensitive).

---

## 4) Tarea para mejorar una prueba
**Problema detectado**
- El step final del escenario SOAT (`visualiza la poliza descargada en pdf`) está vacío, por lo que la prueba no valida explícitamente el resultado de negocio al final del flujo.

**Ubicación**
- `src/test/java/com/mapfre/test/stepdefinitions/poliza/soat/DescargaSoatSteps.java`

**Tarea propuesta**
- Implementar una aserción final en ese step (por ejemplo, verificar existencia del archivo descargado y/o metadatos mínimos del PDF).
- Complementar con limpieza del archivo descargado o uso de carpeta temporal controlada por prueba.

**Criterio de aceptación**
- El step `Then` falla cuando no hay descarga válida y pasa cuando el PDF se descarga correctamente.
- La validación deja evidencia útil en reportes (ruta de archivo, nombre, timestamp, etc.).
