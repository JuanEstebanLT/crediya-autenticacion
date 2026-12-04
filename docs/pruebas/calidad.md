# Calidad y verificación

## Informes previos a la revisión

Línea base registrada antes de las mejoras de pruebas. Los informes JaCoCo y PIT de esa compilación se leyeron en `build/reports/jacoco.xml` y `build/reports/pitest/mutations.xml` de cada módulo. La cobertura de JaCoCo mide las líneas del informe XML. La cobertura de líneas de PIT facilitada por el usuario mide las líneas evaluadas por PIT, con un universo diferente.

| Módulo | Líneas JaCoCo | Líneas PIT informadas | Mutaciones detectadas | Score PIT |
| --- | ---: | ---: | ---: | ---: |
| Use Case | 28/29 (96,6 %) | 97 % | 14/17 | 82 % |
| API REST | 23/58 (39,7 %) | 40 % | 10/29 | 34 % |
| JPA Repository | 41/70 (58,6 %) | 57 % | 16/31 | 52 % |
| App Service | 4/6 (66,7 %) | 100 % | 1/1 | 100 % |

En los XML de PIT, REST tenía 13 mutaciones sin cobertura y 6 supervivientes. Se concentraban en CORS, errores, deserialización y mapeos REST. JPA tenía 10 sin cobertura y 5 supervivientes, principalmente en la distinción de violaciones, mapeo y configuración. Las 3 supervivientes del caso de uso afectaban validaciones de texto y un límite del correo.

## Pruebas de la revisión

- Caso de uso con campos nulos, vacíos y en blanco, longitudes de entradas y límites del salario.
- Controlador con serialización de los campos, precisión del salario, JSON inválido, salario como texto y errores de dominio e inesperados.
- Preflight sobre el filtro real, con origen y métodos admitidos y rechazados.
- Adaptador con mapeo de campos y traducción selectiva por SQLState y restricción. La prueba de configuración comprueba dialecto y modo de DDL.
- Integración MVC y JPA con persistencia, rollback, concurrencia de dos registros y comprobación de que el log de conflicto omite correo, teléfono y salario.

## Verificación de PostgreSQL

Antes de reiniciar, registra un solicitante ficticio y guarda el `id_usuario` devuelto. Puedes usar la solicitud **Registro exitoso** de la colección. Después, utiliza el correo exacto registrado para consultar la fila:

```bash
docker compose stop app db
docker compose up --wait
docker compose ps
docker compose exec -T db psql -v ON_ERROR_STOP=1 -U crediya -d crediya
```

En `psql`, consulta `SELECT id_usuario, email FROM usuario WHERE email = 'correo-de-la-prueba@example.com';` con el correo ficticio del alta. El ID debe coincidir con la respuesta original. Reenvía el mismo JSON para esperar 409. Revisa `docker compose logs app db` y confirma que el correo de prueba no aparece en los logs. La comprobación conserva el volumen y opera sobre los servicios de esta composición.

El usuario confirmó una compilación Gradle exitosa, ambos contenedores saludables y la persistencia en PostgreSQL. También confirmó que el correo ficticio usado para probar el conflicto no apareció en los logs de `app` ni de `db`.

## Resultados de esta revisión

Se compilaron producción y pruebas con Java 21 y las dependencias en caché. **34 de 34 pruebas pasaron** en una ejecución directa de JUnit, incluidas las pruebas de arquitectura disponibles y la integración sobre H2. JaCoCo 0.8.15 instrumentó esa misma ejecución sobre una copia temporal. La siguiente medición agrega todas las pruebas y acredita cobertura cruzada entre módulos, por ejemplo cuando la integración de App Service ejecuta JPA y REST.

| Módulo | Líneas JaCoCo en la ejecución directa |
| --- | ---: |
| Model | 4/4 (100 %) |
| Use Case | 29/29 (100 %) |
| API REST | 56/58 (96,6 %) |
| JPA Repository | 70/70 (100 %) |
| App Service | 4/6 (66,7 %) |

La ejecución directa de JaCoCo usó un classpath de caché y mide toda la suite. El build posterior en Ubuntu terminó correctamente. Los resultados actuales de PIT se verificaron en los XML locales.

| Módulo | Mutaciones detectadas | Score PIT |
| --- | ---: | ---: |
| Use Case | 15/17 | 88 % |
| API REST | 25/29 | 86 % |
| JPA Repository | 29/31 | 94 % |
| App Service | 1/1 | 100 % |
| **Total** | **70/78** | **89,7 %** |

Para recalcular desde Ubuntu:

```bash
./gradlew clean build --no-daemon
./gradlew :usecase:pitest :api-rest:pitest :jpa-repository:pitest :app-service:pitest --no-daemon
```

## Newman

Antes de corregir el script de duplicados, la ejecución informada registró **13 solicitudes, 0 solicitudes fallidas, 26 aserciones aprobadas, 0 aserciones fallidas y 18 ms de respuesta media**. Newman informó además un error de sintaxis en el script de preparación. Esa ejecución acredita las aserciones completadas y deja sin acreditar el alta de preparación del duplicado.

El script corregido usa un callback de `pm.sendRequest`. Genera un correo ficticio nuevo, comprueba que el alta de preparación devuelve 201 y conserva las aserciones de 409 sobre la petición principal. Se validaron el JSON, la sintaxis de los scripts y el flujo con un cliente simulado. Para verificar la colección corregida contra el servicio, ejecuta desde Ubuntu:

```bash
newman run docs/postman/CrediYa-Autenticacion.postman_collection.json \
  -e docs/postman/CrediYa-Local.postman_environment.json
```

### Resultado definitivo en Ubuntu

La ejecución de la colección corregida registró **14 solicitudes HTTP**, **27 aserciones aprobadas**, **0 fallos** y **16,5 ms** de tiempo medio de respuesta. La colección contiene 13 ítems y realiza una solicitud adicional para preparar el conflicto. La aserción de preparación 201 y la de conflicto 409 aparecen aprobadas en el exporte de Newman. Se retiraron las cabeceras de correlación `Postman-Token` de la copia publicable. Las métricas, aserciones y resultados HTTP quedaron conservados. [Evidencia Newman](../evidencias/newman-hu01.json)
