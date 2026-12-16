# API de inscripción académica

Registra estudiantes y cursos y asigna cursos a estudiantes.
Java 25 · Spring Boot 4.2 · Spring Data JPA · PostgreSQL · Flyway · MapStruct.

## Arranque (un solo comando)

```bash
cp .env.example .env && docker compose up -d && ./mvnw spring-boot:run
```

Ajuste `.env` si lo necesita (no se versiona). La API queda en `http://localhost:8080`.
Flyway crea el esquema (`src/main/resources/db/migration/V1__create_initial_schema.sql`).
En Windows use `mvnw.cmd`. El wrapper es mínimo; puede regenerarse con
`mvn wrapper:wrapper -Dmaven=3.9.11`.

## Pruebas

```bash
./mvnw verify
```

Las pruebas de integración usan Testcontainers (requieren Docker; se omiten si no hay).

## Endpoints

| Método | Ruta | Éxito | Errores |
|---|---|---|---|
| POST | `/api/students` | 201 | 400, 409 `STUDENT_CARNE_DUPLICATED` |
| POST | `/api/courses` | 201 | 400, 409 `COURSE_CODE_DUPLICATED` |
| POST | `/api/students/{id}/courses` | 201 | 400, 404 `STUDENT_NOT_FOUND`/`COURSE_NOT_FOUND`, 409 `COURSE_ALREADY_ASSIGNED`/`COURSE_FULL` |
| GET | `/api/students/{id}/courses` | 200 | 400, 404 `STUDENT_NOT_FOUND` |

Contrato completo: [`docs/openapi.yaml`](docs/openapi.yaml). Errores: Problem Details (RFC 9457),
`application/problem+json`, con `code` y, en validación, `errors[{field,message}]`.

## Arquitectura

```
<modulo>/features/<caso>/web    <Caso>Endpoint (Request, Response y WebMapper internos)
<modulo>/features/<caso>/core   Command|Query, UseCase, Result
<modulo>/domain                 Java puro (records)
<modulo>/core/{api,port/out,exception}
<modulo>/infrastructure/persistence   JpaEntity, JpaRepository, mapper MapStruct, adaptador
composition/studentcourses      GET cursos del estudiante: une students + enrollments + courses vía core/api
shared/errors                   NotFound/Conflict/InvalidInput + GlobalExceptionHandler
```

Módulos: `students`, `courses`, `enrollments`. `enrollments` consume `IStudentLookup` e `ICourseLookup`
(publicados en `core/api`). La asignación bloquea la fila del curso (`SELECT … FOR UPDATE`) dentro de
la transacción del `handle`, de modo que dos asignaciones simultáneas no superan el cupo; además la BD
garantiza `UNIQUE (student_id, course_id)`. `DependencyRulesTest` verifica pureza del dominio y que
`core` no depende de HTTP/JPA ni un slice de otro.
