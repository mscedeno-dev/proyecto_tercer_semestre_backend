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
apoyo, en 4 sesiones de trabajo guiado entre el 1 y el 14 de diciembre de 2026. A continuación se
detalla, de forma transparente, qué se le pidió a la IA en cada sesión (con los prompts textuales
que dieron inicio a cada tarea), qué hizo la IA y qué decisiones y trabajo correspondieron
directamente al autor.

### Sesión 1 — Diagnóstico inicial (1-2 de diciembre, 2026)

El proyecto venía clonado del repositorio base del docente (`jhos-vac/proyecto_tercer_semestre_backend`)
y no corría. Prompts del autor que dieron inicio a esta sesión:

> "clona ese repositporio de git hub en mi escritorio y analizalo y explicame que es lo que hace ese
> backend y tambien porfa explicame que en si es lo que hace un backend"

> "conecta el back con mi base de datos de prostgress y enciende el back (ahora el profe dice que hay
> ciertos problemas en este back si los ves me vas diciendo que son y vamos viendo como se resuleve
> ya que hay que crear por versionamiento) y antes de hacer algo avisame"

> "papi segun el profe hay unn error cuando intentas iniciar el back ya se te genero o no segun el
> error es que el proyecto esta desactualizado o algo asi revisa bien eso porfi"

> "ahora revisa la base de datos revises los errores que tengas y creas el archivo v2 para arreglar
> la base de datos" / "por ahora solo la base de datos" (al decidir posponer la corrección de
> `Project.estimate`)

**Hizo la IA:** diagnosticó la causa raíz del error `Unsupported Database: PostgreSQL 18.3`
(incompatibilidad entre la versión de Flyway que trae Spring Boot 3.5.16 y PostgreSQL 18), propuso
fijar `flyway.version` a `11.20.3` y agregar la dependencia `flyway-database-postgresql`, actualizó
`spring-boot-starter-parent` a `3.5.16`, conectó el proyecto al PostgreSQL local del autor y redactó
`V2__fix_constraints.sql`.

**Hizo el autor:** pidió explícitamente avisarle antes de aplicar cambios ("antes de hacer algo
avisame"), decidió posponer a propósito la corrección de `Project.estimate`, y verificó el resultado
pidiendo peticiones `GET` reales contra el backend ya levantado.

### Sesión 2 — Relación entre `project`, `skills` y `users` (4-5 de diciembre, 2026)

El autor retomó el proyecto y pidió cambiar cómo se relacionaban las 3 tablas. Ante la pregunta de
cómo debía quedar esa relación, el autor respondió textualmente:

> "project a user y skills a project ese asi debe ser el nuevo flujo corrigue la base de datos v2 a
> esa manera y los dtos tmb a base de lo que yo tengo ya que copie al profe pero la finalidad es que
> la relacion quede de projecto a usuario y skills a projecto"

**Hizo la IA:** implementó esa decisión — migración `V3__users_relate_to_project.sql` (con backfill
de los datos existentes), ajustó `ProjectRepository`/`SkillsRepository`/`UsersRepository` de `Long` a
`Int` (para calzar con el cambio de tipo que el autor ya había hecho en los modelos desde IntelliJ) y
actualizó los DTOs (`ProjectDTO`, `SkillDTO`, `UsersDTO`).

**Hizo el autor:** tomó la decisión de diseño de aplanar la relación `project → skills → users` en
dos relaciones independientas desde `project` (en vez de que `users` dependiera de `skills`), cambió
por su cuenta el tipo de `id` de `Long?` a `Int?` en los 3 modelos, y pidió las pruebas de los nuevos
endpoints (`"a ver ahora haz endpoints get de prueba"`) antes de dar el cambio por cerrado.

### Sesión 3 — CRUD completo (8 de diciembre, 2026)

El docente pidió completar el CRUD de los 3 recursos. Prompt del autor:

> "haber papi ahora hable con el profe y toca agregarle todo el crud getid el get patch put delete
> post getlist en los service y controlers guiate porfa commo esta el cdigo para que siga con la
> misma forma y logica pero me gustaria entender como lo haces y como funciona asi que tal si me vas
> explicando"

**Hizo la IA:** auditó qué endpoints ya existían y cuáles faltaban (solo faltaban `PATCH` en
`Project` y `DELETE` en los 3 recursos) e implementó `ProjectsService.updateData()` +
`@PatchMapping` en `Project`, siguiendo el mismo patrón que ya usaba `Skills`/`Users`.

**Hizo el autor:** pidió explícitamente que, además del código, se le explicara cada cambio con
analogías y se verificara su comprensión antes de avanzar al siguiente endpoint (no quiso escribir
el código él mismo ni dividir el trabajo a medias) — ver modo de trabajo elegido en esa sesión.

### Sesión 4 — Cierre del CRUD, variables de entorno y publicación en GitHub (14 de diciembre, 2026)

> "termina de agregar el crud en donde te habia dicho"

> "no quiero que ahora subamos este back en un repositorio de git en mi cuenta de mscedeno-dev"

**Hizo la IA:** terminó el `DELETE` en los 3 recursos, detectó y corrigió el riesgo de tener las
credenciales de PostgreSQL en texto plano en `application.yml`, moviéndolas a variables de entorno
(`.env.example`), y subió el proyecto completo al repositorio
`https://github.com/mscedeno-dev/proyecto_tercer_semestre_backend` conservando el historial de
commits original (por eso el docente `jhos-vac`, autor del repositorio base, aparece también como
colaborador en GitHub). Los commits hechos junto con la IA en esta sesión incluyen el trailer
`Co-Authored-By: Claude Sonnet 5`, por lo que GitHub también muestra a la IA como colaboradora en
esos commits específicos — y por lo que se redactó esta misma declaración.

**Hizo el autor:** decidió el nombre de la cuenta y el repositorio de destino, y preguntó y confirmó
entender por qué aparecían tanto el docente como la IA en la lista de colaboradores de GitHub antes
de dejarlo así.

### Nota sobre los pendientes conocidos

Los puntos listados en "Pendientes conocidos" arriba (CORS sin `@Configuration`, `Project.estimate`
sin decimales, validación no usada, manejo de errores repetido) fueron detectados durante el
diagnóstico pero **no se corrigieron a propósito**, para no exceder lo que el autor pidió en cada
sesión.

### Declaración final

Los prompts citados arriba son transcripciones literales de lo escrito por el autor en cada sesión
(tal cual, sin corregir ortografía), usados aquí como evidencia real de qué se le pidió a la IA y
qué no. El autor declara comprender el funcionamiento del código entregado, haber tomado él mismo
las decisiones de diseño descritas, y asume la responsabilidad sobre el trabajo final entregado.
