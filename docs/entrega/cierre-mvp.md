# Cierre del MVP v1.0.0 — CrediYa Autenticación

## Información general

- Fecha: 4 de diciembre de 2026.
- Proyecto: CrediYa Autenticación.
- Milestone: MVP v1.0.
- Historia de usuario: HU-01.
- Repositorio: JuanEstebanLT/crediya-autenticacion.
- Commit base: d6fcc43.

## Alcance funcional

Implementación del registro de usuarios mediante
POST /api/v1/usuarios, siguiendo la arquitectura
hexagonal del Scaffold Bancolombia.

El microservicio incorpora validaciones de entrada,
unicidad del correo electrónico, manejo controlado
de excepciones y persistencia transaccional.

## Tecnologías

- Java 21.
- Spring Boot.
- Scaffold Bancolombia.
- Gradle Wrapper 9.9.1.
- Spring Data JPA.
- PostgreSQL 17.
- Docker y Docker Compose.
- JUnit, JaCoCo y PIT.
- Postman y Newman.
- GitHub Actions.

## Resultados verificados

| Indicador | Resultado |
|---|---|
| Compilación local | BUILD SUCCESSFUL |
| Arquitectura Scaffold | Validada |
| Pruebas JUnit en ejecución directa | 34/34 |
| Mutaciones PIT detectadas | 70/78 |
| Efectividad PIT | 89,7 % |
| Solicitudes Newman | 14/14 |
| Aserciones Newman | 27/27 |
| Fallos Newman | 0 |
| Persistencia PostgreSQL | Verificada |
| Docker Compose | Operativo |
| CI en main | Success |
| CI en develop | Success |
| Artefactos de CI | 2 disponibles |

## Evidencias de integración continua

- Main: https://github.com/JuanEstebanLT/crediya-autenticacion/actions/runs/47276979141
- Develop: https://github.com/JuanEstebanLT/crediya-autenticacion/actions/runs/47276979411

## Gestión del proyecto

Se registraron una historia de usuario y once tareas
técnicas en GitHub Issues, vinculadas al milestone
MVP v1.0 y al GitHub Project número 9.

Las actividades realizadas antes de inicializar Git
fueron documentadas retrospectivamente, sin fabricar
commits ni pull requests históricos.

## Estrategia de ramas

- main: versiones estables.
- develop: integración de cambios.
- feat/*: nuevas funcionalidades.
- fix/*: correcciones.
- docs/*: documentación.
- chore/*: mantenimiento y configuración.

## Seguridad y limitaciones

El repositorio permanece privado mientras se confirman
los permisos de publicación del material académico.

GitHub devolvió HTTP 403 al consultar la protección
de ramas y los rulesets, debido a las restricciones
del plan para repositorios privados.

Como medida procedimental, los cambios deberán
integrarse mediante pull requests y verificarse
con GitHub Actions antes de realizar el merge.

Esta medida no sustituye una protección automática
de ramas.

Los archivos sensibles y las credenciales se excluyen
del control de versiones.

## Alcance de la versión

La versión v1.0.0 corresponde exclusivamente a la
implementación de HU-01: registro de usuarios.

No incluye funcionalidades adicionales de inicio
de sesión, emisión de JWT ni gestión de solicitudes
de crédito.

## Criterios de cierre

- Validar el pull request de documentación.
- Integrar los cambios en develop y main.
- Confirmar la integración continua definitiva.
- Publicar el release v1.0.0.
- Cerrar TT-11 y el milestone MVP v1.0.

## Conclusión

El alcance funcional de HU-01 se encuentra implementado
y verificado mediante pruebas automatizadas, pruebas
funcionales y comprobaciones de persistencia.

La formalización del release queda sujeta al
cumplimiento de los criterios de cierre anteriores.
