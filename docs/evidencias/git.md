# Preparación de GitHub

La auditoría confirmó que el proyecto todavía carece de repositorio Git inicializado. El directorio `.git` visible estaba vacío y Git devolvió `fatal: not a git repository`. El siguiente plan describe cambios propuestos sobre el estado actual, sin reconstruir etapas anteriores.

| Momento | Commit propuesto | Contenido |
| --- | --- | --- |
| Primero | `feat: incorporar CrediYa Autenticación con HU-01` | Estado funcional y auditado. Incluye `applications/`, `domain/`, `infrastructure/`, los scripts y archivos del Wrapper, Gradle y Lombok, `.gitignore`, `.env.example`, `compose.yaml`, `deployment/`, `README.md`, `docs/` y `.github/workflows/ci.yml`. |
| Posterior, si hay nueva evidencia | `docs: actualizar evidencias de la entrega` | Resultados nuevos verificables, sin exportes con datos reales, credenciales o cabeceras privadas. |
| Posterior, si hay cambios de automatización | `ci: ajustar la validación de pull requests` | Cambios de CI que correspondan tras observar las primeras ejecuciones. |

Conserva los scripts del Wrapper y `gradle/wrapper/gradle-wrapper.jar`, incluidos el permiso ejecutable de `gradlew` y el checksum de distribución. Los auxiliares `ArchitectureTest.java` y `Utils.java` ignorados dentro de `app-service` los genera el Scaffold al ejecutar `validateStructure`.

Antes de autorizar el primer commit, revisa la lista de archivos del índice, comprueba que la plantilla `.env.example` siga sin contraseña y conserva fuera de Git los archivos locales y reportes de build. La auditoría de archivos no acredita derechos de redistribución. Confirma con el responsable de la entrega el permiso para publicar el material académico y la licencia que corresponda antes de hacerlo público.
