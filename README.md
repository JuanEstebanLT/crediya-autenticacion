# CrediYa Autenticación

Microservicio académico para registrar solicitantes. La HU-01 busca capturar sus datos básicos, validar el correo y el salario, y confirmar el alta en una base relacional mediante una operación transaccional.

## Alcance

El administrador o asesor registra nombres, apellidos, fecha de nacimiento, dirección, teléfono, correo y salario base. Nombres, apellidos, correo y salario son obligatorios. El correo debe tener formato válido y ser único. El salario debe ser numérico y estar entre 0 y 15000000 inclusive. El registro confirmado debe sobrevivir al reinicio de los contenedores. La [HU-01 y su matriz de trazabilidad](docs/historias-de-usuario/hu-01.md) detallan las comprobaciones.

## Stack y estructura

| Tecnología | Versión o uso |
| --- | --- |
| Java | 21 |
| Gradle Wrapper | 9.9.1 |
| Spring Boot | 4.1.2 |
| Scaffold Clean Architecture de Bancolombia | 5.2.1 |
| HTTP y persistencia | Spring MVC, Spring Data JPA, Hibernate y JDBC |
| Base local y de pruebas | PostgreSQL 17 en Compose y H2 para pruebas |
| Calidad | JUnit, Mockito, ArchUnit, JaCoCo y PIT |

```text
applications/app-service/                         Arranque, configuración y pruebas integradas
domain/model/                                     Modelo de dominio y puerto de salida
domain/usecase/                                   Caso de uso y validaciones
infrastructure/entry-points/api-rest/             Contrato HTTP y tratamiento de errores
infrastructure/driven-adapters/jpa-repository/    Persistencia y mapeo JPA
deployment/                                      Dockerfile
docs/                                            Arquitectura, HU, pruebas, evidencias y Postman
```

## Arquitectura hexagonal

```mermaid
flowchart LR
    REST[Spring MVC] --> UC[UserUseCase]
    UC --> PORT[Puerto UserRepository]
    JPA[Adaptador JPA] -. implementa .-> PORT
    JPA --> PG[(PostgreSQL)]
```

El dominio controla la validación y la normalización. El adaptador fija el límite transaccional y traduce la violación de la restricción de correo a un conflicto. La restricción de base de datos decide entre registros concurrentes. El [modelo de arquitectura y diagrama entidad-relación](docs/arquitectura/modelo.md) documenta las tablas, el cableado y las decisiones de persistencia.

## Requisitos y configuración

Se requiere Java 21, la distribución del Wrapper y Docker con Compose para ejecutar PostgreSQL en contenedores. La primera compilación necesita acceso a los repositorios de dependencias.

| Variable | Uso |
| --- | --- |
| `DB_PASSWORD` | Obligatoria con Compose o perfil `postgres`. Guardar en `.env` local o exportar desde la terminal. |
| `APP_PORT` | Puerto de Compose en localhost. Por defecto, 8080. |
| `DB_URL` | Perfil `postgres` fuera de Compose. Por defecto, `jdbc:postgresql://localhost:5432/crediya?logServerErrorDetail=false`. Compose usa `db` como host. |
| `DB_USER` | Usuario PostgreSQL. Por defecto, `crediya`. |
| `LOGGING_LEVEL_CO_COM_CREDIYA_API` | Nivel de traza de la API. Por defecto, `INFO`. |

Usa [`.env.example`](.env.example) como plantilla y restringe los permisos de tu copia local con `chmod 600 .env`. Con un volumen existente, conserva la contraseña con la que se inicializó PostgreSQL. Cambiar la variable de Compose por sí sola no modifica la contraseña del rol. El proyecto ignora `.env` y respaldos locales.

### Gradle

Desde la raíz de un clon nuevo, ejecuta primero la validación del Scaffold. Esta genera los auxiliares de arquitectura necesarios para esa ruta de trabajo.

```bash
./gradlew clean validateStructure --no-daemon
./gradlew build --no-daemon
./gradlew :app-service:bootRun --no-daemon
```

Sin perfil activo, el servicio escucha en `127.0.0.1:8080` y usa H2 en memoria. Para usar PostgreSQL fuera de Compose, configura `SPRING_PROFILES_ACTIVE=postgres`, `DB_PASSWORD` y, si corresponde, `DB_URL` y `DB_USER`. Crea la base y el rol antes de arrancar.

### Docker Compose y PostgreSQL

En un clon nuevo, copia `.env.example` a `.env` y completa `DB_PASSWORD`, o exporta esa variable en la terminal. Ejecuta desde la raíz:

```bash
./gradlew clean validateStructure --no-daemon
./gradlew build --no-daemon
docker compose config --quiet
docker compose up --build --wait
docker compose ps
curl -fsS "http://localhost:${APP_PORT:-8080}/actuator/health"
```

El Dockerfile usa el JAR que genera el Scaffold y ejecuta Java como usuario sin privilegios. Compose publica HTTP únicamente en la interfaz local y deja PostgreSQL en la red interna. El volumen `postgres-data` conserva las filas. El perfil `postgres` crea las tablas con `schema.sql` y valida el esquema con Hibernate.

## Endpoint de registro

`POST /api/v1/usuarios` con `Content-Type: application/json`. La fecha opcional usa `AAAA-MM-DD`. El teléfono se envía como texto y el salario como número JSON.

```json
{
  "nombres": "Ana",
  "apellidos": "Pérez",
  "fecha_nacimiento": "1990-05-20",
  "direccion": "Calle ficticia 1",
  "telefono": "+573000000001",
  "correo_electronico": "ana@example.com",
  "salario_base": 1500000.25
}
```

Ejemplo de respuesta `201 Created`:

```json
{
  "id_usuario": 17,
  "nombres": "Ana",
  "apellidos": "Pérez",
  "fecha_nacimiento": "1990-05-20",
  "direccion": "Calle ficticia 1",
  "telefono": "+573000000001",
  "correo_electronico": "ana@example.com",
  "salario_base": 1500000.25
}
```

| HTTP | Resultado |
| --- | --- |
| 201 | Registro confirmado. El cuerpo contiene el ID generado. |
| 400 | Formato inválido, campo requerido ausente o salario fuera del rango. |
| 409 | Correo ya registrado. |
| 415 | Tipo de contenido incompatible. |
| 500 | Error inesperado con un mensaje genérico. |

Ejemplo de error con `application/problem+json`:

```json
{
  "title": "Conflict",
  "status": 409,
  "detail": "El correo electrónico ya está registrado",
  "instance": "/api/v1/usuarios"
}
```

Importa la [colección Postman](docs/postman/CrediYa-Autenticacion.postman_collection.json) y selecciona el [entorno local](docs/postman/CrediYa-Local.postman_environment.json). Incluye trece solicitudes con aserciones. Los registros válidos usan correos ficticios nuevos en cada ejecución. La solicitud de duplicado crea su propio registro de preparación.

## Pruebas, métricas y evidencias

```bash
./gradlew test --no-daemon
./gradlew clean build --no-daemon
```

La validación final registró **BUILD SUCCESSFUL**, arquitectura hexagonal validada y **34 pruebas JUnit aprobadas** en ejecución directa. PIT detectó **70 de 78 mutaciones (89,7 %)**. La [evidencia Newman](docs/evidencias/newman-hu01.json) registra **14 solicitudes, 27 aserciones aprobadas y cero fallos**, con una respuesta media de **16,5 ms**. PostgreSQL 17 y Compose se verificaron en Ubuntu, incluida la persistencia tras reinicios y la ausencia del correo ficticio en los logs de los dos contenedores.

GitHub Actions ejecuta la validación del Scaffold y el build con Java 21 en pushes y pull requests para `main` y `develop`. Los reportes que se generen quedan disponibles como artefactos por 14 días. El workflow no necesita credenciales de PostgreSQL porque las pruebas de integración usan H2. [Workflow de CI](.github/workflows/ci.yml)

Consulta la [guía de pruebas y métricas](docs/pruebas/calidad.md), la [auditoría de código y seguridad](docs/evidencias/auditoria.md) y el [plan del primer commit](docs/evidencias/git.md).

## Seguridad y limitaciones

Los errores HTTP omiten detalles internos. Los logs del registro contienen el resultado, el ID creado o el tipo de fallo. La categoría JDBC de Hibernate que imprime valores de restricciones está silenciada. PostgreSQL usa mensajes de servidor breves y mantiene los errores sin registrar el SQL de la solicitud. La consola H2 está deshabilitada.

El servicio es para práctica local. La HU-01 carece de autenticación, roles operativos y API de consulta. El DDL inicial es idempotente y las evoluciones de bases existentes requieren migraciones explícitas. La verificación de PostgreSQL y la colección requieren un servicio activo. Los valores vigentes de calidad y las comprobaciones pendientes se registran en la guía de pruebas.

## Referencias oficiales

- [Scaffold Clean Architecture](https://github.com/bancolombia/scaffold-clean-architecture)
- [Spring Boot](https://docs.spring.io/spring-boot/)
- [Gradle Wrapper](https://docs.gradle.org/9.9.1/userguide/gradle_wrapper.html)
- [Docker Compose](https://docs.docker.com/compose/)
- [PostgreSQL 17, errores y logs](https://www.postgresql.org/docs/17/runtime-config-logging.html)
- [JaCoCo](https://www.jacoco.org/jacoco/)
- [PIT](https://pitest.org/)
- [Esquema Postman Collection v2.1](https://schema.postman.com/collection/json/v2.1.0/draft-07/collection.json)
- [Sintaxis de workflows de GitHub Actions](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax)
- [Checksums de distribución y Wrapper de Gradle](https://gradle.org/release-checksums/)
