# Arquitectura y datos

El puerto de entrada HTTP transforma JSON en un modelo de dominio. El caso de uso valida y normaliza. El puerto `UserRepository` permite que el caso de uso permanezca independiente de Spring Data, Hibernate y PostgreSQL. El adaptador abre o reutiliza una transacción, guarda y hace `flush` para clasificar un conflicto de integridad antes de devolver el resultado.

```mermaid
flowchart LR
    HTTP[Cliente HTTP] --> MVC[Spring MVC]
    MVC --> UC[UserUseCase]
    UC --> PORT[UserRepository]
    JPA[JPARepositoryAdapter] -. implementa .-> PORT
    JPA --> PG[(PostgreSQL)]
    APP[App Service] -. ensambla .-> MVC
    APP -. ensambla .-> JPA
```

```mermaid
erDiagram
    ROL o|--o{ USUARIO : asignacion
    ROL {
        bigint unique_id PK
        varchar nombre
        varchar descripcion
    }
    USUARIO {
        bigint id_usuario PK
        varchar nombre
        varchar apellido
        varchar email UK
        varchar documento_identidad
        varchar telefono
        bigint id_rol FK
        numeric salario_base
        date fecha_nacimiento
        varchar direccion
    }
```

`usuario.id_rol` y `usuario.documento_identidad` admiten nulos. El puerto de entrada de la HU-01 acepta los siete campos definidos en la historia. `schema.sql` crea las tablas al arrancar y Hibernate valida su estructura. La restricción única sobre `email` decide entre escrituras simultáneas y evita las carreras de una comprobación previa en Java.
