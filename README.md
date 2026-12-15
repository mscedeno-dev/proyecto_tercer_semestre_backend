# Proyecto Tercer Semestre - Backend

Backend REST en **Kotlin + Spring Boot** (arquitectura Controller → Service → Repository) con
persistencia en **PostgreSQL** mediante **Flyway**. Expone 3 recursos: `projects`, `skills` y
`users`.

## Stack

- Kotlin 2.1.10 / Java 21
- Spring Boot 3.5.16 (starter-web, starter-data-jpa)
- PostgreSQL 18 + Flyway 11.20.3 (`flyway-database-postgresql`)
- Maven (`mvnw`)

## Modelo de datos

- `project (1) → skills (N)` vía `skills.id_project`.
- `project (1) → users (N)` vía `users.id_project`.
- `skills` y `users` no se relacionan entre sí de forma directa.

Migraciones en `src/main/resources/db/migration`:
- `V1__init.sql`: esquema inicial.
- `V2__fix_constraints.sql`: `NOT NULL` y `UNIQUE` en campos clave, índices en FKs.
- `V3__users_relate_to_project.sql`: mueve la relación de `users` desde `skills` (vía `id_skill`)
  hacia `project` directo (vía `id_project`), con backfill de datos existentes.

## Endpoints

Cada recurso (`/project`, `/skills`, `/users`) expone CRUD completo:
`GET /`, `GET /{id}`, `POST /`, `PUT /`, `PATCH /`, `DELETE /{id}`.

Además, `GET /projectSkills` devuelve cada proyecto con sus `skills` y `users` anidados.

## Configuración

Las credenciales de base de datos se leen de variables de entorno (ver `.env.example`):

```
DB_URL=jdbc:postgresql://localhost:5432/proyecto_tercer_semestre
DB_USERNAME=postgres
DB_PASSWORD=changeme
```

## Pendientes conocidos

- `CorsConfig` no tiene la anotación `@Configuration`, por lo que ese bean nunca se registra
  (mientras tanto, los `@CrossOrigin` de cada controller permiten el origen configurado ahí).
- `Project.estimate` está mapeado como `Int` en Kotlin, pero la columna es `NUMERIC(10,5)` en la
  base de datos (se pierden decimales). Pendiente a propósito, pospuesto para una iteración futura.
- No se usa `spring-boot-starter-validation` en ningún DTO/modelo a pesar de estar en el `pom.xml`.
- Manejo de errores repetido con `catch (ex: Exception)` genérico en los 3 `Service`.

## Declaración de uso de Inteligencia Artificial

Este proyecto se desarrolló con la asistencia de **Claude Code (Anthropic)** como herramienta de
apoyo. A continuación se detalla, de forma transparente, en qué consistió esa asistencia y qué
decisiones y trabajo correspondieron directamente al autor del proyecto.

**Contexto:** el proyecto se recibió ya clonado de un repositorio base, y un docente señaló que
presentaba errores y estaba desactualizado al intentar ejecutarlo. A partir de ahí se hizo un
diagnóstico guiado, error por error, con confirmación previa del autor antes de aplicar cada
cambio importante.

**Tareas en las que se usó asistencia de IA:**
- Diagnóstico de la causa raíz del error `Unsupported Database: PostgreSQL 18.3` (incompatibilidad
  entre la versión de Flyway que trae Spring Boot 3.5.16 y PostgreSQL 18) y propuesta de la
  solución: fijar `flyway.version` a `11.20.3` y agregar la dependencia
  `flyway-database-postgresql`.
- Actualización de `spring-boot-starter-parent` a la versión `3.5.16`.
- Redacción de las migraciones `V2__fix_constraints.sql` y `V3__users_relate_to_project.sql`
  (incluyendo el backfill de datos al mover la relación de `users`).
- Ajuste de `ProjectRepository`, `SkillsRepository` y `UsersRepository` de `Long` a `Int` para que
  coincidieran con el cambio de tipo que el autor ya había hecho en los modelos.
- Implementación de los endpoints `GET /{id}` faltantes en los 3 controllers.
- Implementación del `PATCH` faltante en `Project` y del `DELETE` en los 3 recursos, siguiendo el
  mismo patrón (`ResponseStatusException(NOT_FOUND)`) que ya usaban los métodos existentes.
- Migración de las credenciales de PostgreSQL desde texto plano en `application.yml` hacia
  variables de entorno (`.env.example`), tras detectar ese riesgo de seguridad.
- Redacción de este README.

**Decisiones y trabajo que correspondieron directamente al autor:**
- La decisión de aplanar la relación `project → skills → users` a dos relaciones independientes
  (`project → skills` y `project → users`) fue indicada explícitamente por el autor; la IA solo
  implementó esa decisión en código y migraciones.
- El cambio de tipo de `id` de `Long?` a `Int?` en los 3 modelos (`Project`, `Skills`, `Users`) lo
  hizo el autor por su cuenta en IntelliJ IDEA, antes de pedir ayuda para arreglar la compilación
  resultante.
- Cada cambio relevante (actualización de dependencias, nueva migración, cambio de relación entre
  entidades) fue revisado y confirmado por el autor antes de aplicarse.
- Las pruebas de extremo a extremo (compilación, migraciones contra PostgreSQL local, pruebas de
  los endpoints con `curl` y verificación de datos con `psql`) fueron ejecutadas y verificadas
  manualmente, no simuladas.
- La decisión de posponer la corrección de `Project.estimate` (tipo `Int` vs columna
  `NUMERIC(10,5)`) fue explícita del autor, para abordarla en una iteración futura.

El autor declara comprender el funcionamiento del código entregado y asume la responsabilidad
sobre las decisiones de diseño tomadas en este proyecto.
