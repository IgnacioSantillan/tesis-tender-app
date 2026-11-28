# TenderApp

Aplicación Android para organizar el lavado y orientar el secado de ropa según el pronóstico, la ubicación y las características de cada carga. Este repositorio acompaña el proyecto de grado y contiene el código y sus respaldos técnicos.

## Descargar la aplicación

- [APK de evaluación 1.0.3 (4)](https://github.com/IgnacioSantillan/tesis-tender-app/releases/download/v1.0.3/TenderApp-1.0.3-recuperacion-debug.apk)
- [Versión, cambios y condiciones de uso](https://github.com/IgnacioSantillan/tesis-tender-app/releases/tag/v1.0.3)

Es una compilación debug para evaluación académica. Requiere Android 7.0 o posterior y conexión a Internet. Para instalarla, Android puede solicitar permiso para instalar aplicaciones desde el navegador o gestor de archivos utilizado.

## Contenido

- `app/`: cliente Android en Kotlin y Compose.
- `backend/`: API REST en NestJS.
- `supabase/migrations/`: esquema y migraciones.
- `docs/`: documentación técnica seleccionada.
- `evidence/`: capturas y registros de comprobaciones.
- [Guía de revisión](REVIEW-GUIDE.md): configuración, pruebas y límites.

La descripción de los cinco incrementos, las historias de usuario y el tablero Kanban se encuentra en el cuerpo de la tesis. Se retiraron las referencias al antiguo Anexo K y a la planilla que ya no forma parte de este repositorio.

## Alcance

El sistema funciona en línea. La recomendación y los consumos son orientativos. Los avisos se despachan desde el backend y requieren permisos, sesión y registro de dispositivo vigentes; no se ofrece funcionamiento sin conexión ni recordatorios locales. Las pruebas funcionales no acreditan precisión física del secado ni un estudio formal de usabilidad.

No se publican credenciales de administración, archivos de configuración privados ni datos de cuentas de prueba.
