# Guía de revisión

## Probar el entregable

1. Descargar el APK desde [la versión 1.0.3](https://github.com/IgnacioSantillan/tesis-tender-app/releases/tag/v1.0.3).
2. Instalarlo en un teléfono Android con conexión a Internet y utilizar una cuenta propia de prueba.
3. Recorrer acceso y recuperación de contraseña; configurar hogar y lavarropas; crear una carga; consultar la recomendación y el historial.
4. Si se prueban avisos, habilitar las notificaciones y mantener vigentes la sesión y el registro del dispositivo. La continuidad desatendida y la renovación automática no se presentan como comprobadas.

## Revisar el código

- `app/` contiene el cliente Android y sus pruebas en `app/src/test/`.
- `backend/` contiene la API y las pruebas de servicios y controladores.
- `supabase/migrations/` conserva la evolución del esquema. Su presencia no demuestra que todas las políticas desplegadas hayan recibido una auditoría de seguridad.
- Los README de backend y Supabase describen la configuración de cada componente. La compilación Android requiere un JDK compatible, Android SDK y configuración local de Supabase y Firebase; las claves privadas no forman parte del repositorio.

Para Android: `./gradlew testDebugUnitTest assembleDebug` (en Windows, `gradlew.bat`). Para backend: `npm ci`, `npm test -- --runInBand` y `npm run build`, dentro de `backend/`.

## Interpretar las comprobaciones

La identificación del instalador y el resumen de sus pruebas están en [el registro de la versión](evidence/releases/1.0.3.json). Los resultados automatizados son del entorno indicado en ese registro; las pruebas con dobles no sustituyen la recepción de correo ni las comprobaciones en un teléfono real.

La navegación de recuperación y el mensaje en español fueron confirmados manualmente por el tesista. También se informó el recorrido del MVP y uso exploratorio por dos familiares. No equivalen a una evaluación formal de usabilidad ni a mediciones físicas del secado.

Los archivos de `evidence/qa-runs/` y `evidence/smoke-tests/` son registros históricos. Se conserva su fecha y resultado original, incluso cuando hubo correcciones posteriores. Las capturas de `evidence/screenshots/` muestran el resultado visual de sus versiones.

El código publicado incorpora las correcciones de recuperación, mensajes de acceso y exclusión de despachos simultáneos dentro de un proceso del backend. Esta última protección no demuestra coordinación entre réplicas ni confirma su despliegue en el servidor.
