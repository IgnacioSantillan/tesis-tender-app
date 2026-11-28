# Plan de QA y cierre del MVP

Estado: revisión del MVP. La versión de evaluación publicada es [1.0.3 (4)](https://github.com/IgnacioSantillan/tesis-tender-app/releases/tag/v1.0.3); su identificación se conserva en `evidence/releases/1.0.3.json` desde la raíz del repositorio.

## Proposito

Este documento convierte los criterios de aceptacion en un plan practico de verificacion para los cinco incrementos. No crea una matriz de trazabilidad independiente: el tablero Kanban, los criterios QA y la evidencia son suficientes para revisar el estado del MVP.

## Tipos de control

| Tipo | Uso | Resultado esperado |
|---|---|---|
| Unitario | Reglas, calculadoras, validaciones y mapeos. | Suite aprobada o fallo localizado. |
| Integracion | Android, backend, Supabase, clima y notificaciones. | Contrato y frontera comprobados. |
| Smoke HTTP | Health, OpenAPI y rutas protegidas. | Codigo HTTP y respuesta registrada. |
| Manual Android | Autenticacion, navegacion, formularios y estados. | Recorrido observado en dispositivo o emulador. |
| Visual | Dashboard, Nueva carga, Historial y Ajustes. | Captura redactada y criterio visual revisado. |
| Seguridad | Secretos, propiedad de datos y permisos. | Ausencia de exposicion y limitaciones documentadas. |

## Checklist por incremento

### Incremento 1. Preparacion tecnica y tecnologica

- [x] Proyecto Android compila con el entorno configurado.
- [x] Backend TypeScript compila.
- [x] La navegacion base existe.
- [x] El dominio inicial esta separado de la interfaz.
- [x] No se publican secretos ni configuraciones locales.

### Incremento 2. Acceso y configuracion del entorno domestico

- [x] Registro e inicio de sesion estan implementados.
- [x] La sesion se comunica con las rutas protegidas.
- [x] Hogar y ubicacion de secado se pueden representar.
- [x] Lavarropas del usuario se gestionan sin borrar cargas historicas.
- [ ] La persistencia de sesion debe revisarse frente a APIs deprecated.

### Incremento 3. Gestion de cargas y recomendacion meteorologica

- [x] Se puede crear una carga con sus datos de dominio.
- [x] El historial muestra cargas y estados.
- [x] El clima llega mediante el backend.
- [x] La prediccion devuelve puntaje, veredicto, duracion orientativa y razones.
- [x] La lluvia exterior puede forzar un resultado desfavorable.
- [x] Las ventanas horarias y la hora objetivo tienen pruebas.
- [x] La estimacion energetica se presenta como orientativa.

### Incremento 4. Seguimiento y automatizacion

- [x] Los estados de carga se actualizan y conservan historial.
- [x] El registro FCM y el opt-in estan representados.
- [x] Las notificaciones inmediatas tienen evidencia.
- [x] Los eventos de notificacion se auditan.
- [x] Se comprobó recepción de avisos diferidos en Android mediante registros y observación manual. El despacho periódico se realiza desde el backend con un servicio externo; la continuidad desatendida y la renovación automática siguen fuera de lo comprobado.

### Incremento 5. Integracion, validacion y cierre

- [x] Las pruebas Android estan registradas.
- [x] Las pruebas backend estan registradas.
- [x] El smoke test del backend y Supabase esta registrado.
- [x] Las capturas finales estan redactadas y seleccionadas.
- [x] La documentacion publica no contiene bloques internos de asistencia tecnica.
- [ ] Revisar RLS con pruebas negativas entre dos usuarios controlados.
- [ ] Revisar el guion final de demostracion.

## Criterios de cierre QA

El MVP puede presentarse como revisable cuando:

1. Las pruebas automatizadas disponibles pasan en un entorno configurado.
2. Las capacidades principales tienen evidencia automatizada, manual o visual.
3. Los pendientes no se presentan como validaciones cerradas.
4. Los secretos y datos personales no aparecen en el repositorio ni en las capturas.
5. La prediccion se describe como heuristica orientativa y no como precision fisica.
6. El tablero Kanban refleja los pendientes reales.

## Resultado actual

El MVP cuenta con comprobaciones automatizadas y recorridos manuales en teléfono. Para el APK 1.0.3 se registraron 172 pruebas Android en 36 suites, incluidas cuatro de interfaz con autenticación simulada. El tesista confirmó la navegación de recuperación y el mensaje en español; también informó el recorrido integrado y el uso por dos familiares. No se vuelven a presentar los avisos diferidos como una capacidad sin observar. Permanecen separados la auditoría de RLS desplegada, la renovación automática, la operación desatendida, el ensayo de defensa y la medición de precisión física del secado. Esta actualización documental no ejecutó pruebas nuevas.

## Evidencia

- `docs/quality/QA-002-Acceptance-Criteria-Matrix.md`
- `docs/quality/QA-003-Implementation-Review-Gate.md`
- `docs/quality/QA-005-MVP-Deployment-Review-Gate.md`
- `evidence/qa-runs/`
- `evidence/smoke-tests/`
