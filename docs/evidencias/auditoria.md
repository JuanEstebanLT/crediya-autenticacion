# Auditoría de entrega

| Área revisada | Hallazgo y resolución |
| --- | --- |
| Modelo, caso de uso y puerto | Las validaciones y la normalización están en el dominio. El puerto no depende de JPA. Se preservaron contrato y reglas, con pruebas de campos requeridos, límites y normalización. |
| DTO y mapeo REST | La separación de entrada, salida y dominio permite controlar el contrato JSON. El deserializador exige un número JSON y conserva su precisión. Se añadieron pruebas de mapeo y deserialización. |
| Controlador y excepciones | Errores de cliente y negocio se traducen a respuestas controladas. Un fallo inesperado devuelve un mensaje genérico y registra su tipo. Se añadió una prueba que provoca ese fallo mediante un mock. |
| Entidad, adaptador y transacción | El adaptador concretiza el puerto y hace `flush` dentro de la transacción. La restricción única arbitra el conflicto. Se probaron causas JPA, mapeos, persistencia y rollback, así como dos escrituras concurrentes. |
| Código del Scaffold | El controlador de ejemplo, el mapeador genérico y `AdapterOperations` no participan en el alta. Se conservan como parte del código base y sus pruebas. |
| Configuración JPA y SQL | El esquema tiene unicidad, FK opcional y rango salarial. El modo `validate` detecta desajustes de mapeo, mientras que el SQL idempotente crea el esquema inicial. Se documentó que el SQL inicial no aplica cambios sobre tablas existentes. |
| Dependencias Gradle | Se conservaron las convenciones y versiones. Los informes previos confirman que JaCoCo, PIT y las comprobaciones de arquitectura se ejecutaban. No se realizó un escaneo actualizado de CVE. |
| Logs y privacidad | El XML previo contiene salida de la categoría `org.hibernate.orm.jdbc.error`. Esa categoría puede incluir valores de restricciones. Se silenció de forma específica junto a la traza de parámetros JDBC. En PostgreSQL se configuraron mensajes breves y se evitó incluir sentencias ordinarias en el log de errores. Se mantuvo el evento operativo de correo duplicado. La prueba de integración comprobó ese evento y la ausencia del correo, teléfono y salario enviados. |
| Secretos | Se eliminó la contraseña predeterminada de Compose. Ahora requiere `DB_PASSWORD`. El archivo de ejemplo contiene solo variables y los artefactos privados se ignoran. Las variables de entorno de un contenedor siguen siendo visibles para operadores con acceso a Docker. |
| Docker y red | El Dockerfile usa el JAR del Scaffold y ejecuta la JVM como usuario sin privilegios. La publicación de Compose permanece en localhost y PostgreSQL no publica puerto. Fuera de Compose, Spring ahora escucha en loopback. La consola H2 se deshabilitó. |
| CORS y cabeceras | CORS limita los orígenes locales y los métodos a GET/POST. El filtro configura CSP, HSTS, protección MIME y control de caché. Las pruebas de preflight ahora ejercitan el filtro efectivo. La aplicación de estas cabeceras no sustituye autenticación ni TLS fuera de la práctica local. |

La verificación de privacidad cubre el flujo ejercitado y la configuración por defecto. El contrato de alta no maneja tokens ni recibe documentos o contraseñas. Los logs de operadores externos y las trazas que se habiliten manualmente quedan fuera de la comprobación. Las pruebas con el servidor PostgreSQL reconfigurado requieren el motor Docker.

## Auditoría final de publicación

Se revisaron 65 archivos candidatos a publicación con las reglas raíz y anidadas de exclusión. Los archivos publicables no presentaron formatos reconocibles de tokens GitHub, claves AWS, claves privadas, JWT ni URLs con credenciales. Las contraseñas de PostgreSQL provienen de variables de entorno y la plantilla está vacía. H2 utiliza el usuario estándar de desarrollo con contraseña vacía. La auditoría no leyó credenciales de GitHub ni los directorios privados excluidos.

La comprobación del exporte Newman incluyó variables, autenticación, cabeceras, cookies y los cuerpos de respuesta decodificados. El entorno contiene solo `http://localhost:8080`, los cuerpos contienen datos de prueba ficticios y la copia publicada omite las cabeceras de correlación `Postman-Token`. No se detectaron cabeceras de autenticación ni cookies. [Evidencia Newman](newman-hu01.json)

Se simuló un clon con solo los archivos candidatos. El Wrapper ejecutó `--version` con Gradle 9.9.1 y Java 21. La distribución configurada y el JAR coincidieron con los checksums oficiales. Compose validó su configuración con una contraseña de prueba. La verificación de `clean validateStructure` quedó bloqueada al inicializar el servicio de sockets de Gradle en el sandbox. No se ejecutó el workflow en GitHub. El build satisfactorio y la arquitectura validada corresponden a la ejecución en Ubuntu reportada por el usuario. [Checksums de Gradle](https://gradle.org/release-checksums/)
