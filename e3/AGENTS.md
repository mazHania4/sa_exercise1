# AGENTS.md

Guía para agentes y personas que continúen el desarrollo de este proyecto.
Léela completa antes de tocar código. Si una regla de aquí choca con una petición, avisa y pregunta antes de romperla.

## 1. Qué es este proyecto

API REST de una unidad académica.

- **Stack**: Java 25, Spring Boot 4.2, Spring Data JPA, PostgreSQL (Docker Compose), Flyway, MapStruct, Jakarta Bean Validation.
- **Paquete raíz**: `edu.cunoc.sa.e3`.
- **Un solo módulo Maven**, con Maven Wrapper (`./mvnw`).

### Endpoints actuales

| Método | Ruta | Éxito | Errores |
|---|---|---|---|
| POST | `/api/students` | 201 | 400, 409 `STUDENT_CARNE_DUPLICATED` |
| POST | `/api/courses` | 201 | 400, 409 `COURSE_CODE_DUPLICATED` |
| POST | `/api/students/{id}/courses` | 201 | 400, 404 `STUDENT_NOT_FOUND` / `COURSE_NOT_FOUND`, 409 `COURSE_ALREADY_ASSIGNED` / `COURSE_FULL` |
| GET | `/api/students/{id}/courses` | 200 | 400, 404 `STUDENT_NOT_FOUND` |
| GET | `/api/courses/{code}/students?from=...&to=...` | 200 | 400 `INVALID_DATE_RANGE` / `MISSING_PARAMETER` / `INVALID_PARAMETER`, 404 `COURSE_NOT_FOUND` |

Reglas de negocio: carné único; código de curso único; cupo > 0; al asignar, estudiante y curso existen, el curso no se repite y hay cupo. `cupo_disponible` es la única fuente de verdad del cupo restante y se decrementa atómicamente al asignar. Para listar estudiantes de un curso, `from` debe ser anterior a `to`.

## 2. Comandos

```bash
cp .env.example .env                 # una vez; .env no se versiona
docker compose up -d                 # PostgreSQL
./mvnw spring-boot:run               # arranca la API en :8080
./mvnw verify                        # compila + pruebas (integración requiere Docker)
```

- Prueba manual: `requests.http` (IntelliJ HTTP Client / REST Client). Ejecutar en orden desde la petición 1.
- Contrato: `docs/openapi.yaml`.

## 3. Arquitectura

Vertical Slice + hexagonal (puertos y adaptadores) + regla de dependencias de Clean Architecture + REPR, de forma pragmática.

```
<modulo>/features/<caso>/web    <Caso>Endpoint (UN solo archivo; Request, Response y WebMapper como tipos internos)
<modulo>/features/<caso>/core   <Caso>Command|Query, <Caso>UseCase, <Caso>Result
<modulo>/domain                 Java puro (records)
<modulo>/core/api               contrato que el módulo publica a otros módulos (interfaces I…)
<modulo>/core/port/out          puertos de salida (BD, correo, almacenamiento)
<modulo>/core/exception         excepciones de aplicación
<modulo>/core/readmodel         modelos de lectura
<modulo>/infrastructure/<resp>  persistence, notification, storage… un subpaquete por responsabilidad
composition/<consulta>          consultas que unen varios módulos (Query, Composition, Result, Endpoint)
shared/errors                   NotFound/Conflict/InvalidInput + GlobalExceptionHandler
shared/config                   configuración transversal (p. ej. Clock)
```

Módulos actuales: `students`, `courses`, `enrollments` (+ `composition/studentcourses`).

### Reglas obligatorias

**Dependencias y capas**
1. `domain` es Java puro: sin Spring, sin Jakarta Persistence, sin Jakarta Validation, sin MapStruct.
2. Los `UseCase` no reciben Requests ni devuelven Responses; no usan entidades JPA, `ResponseEntity`, `MultipartFile` ni `HttpStatus`. Reciben un Command/Query y devuelven un Result o un modelo de lectura.
3. Dominio separado de la entidad JPA: `<Entidad>JpaEntity` y su mapper viven en `infrastructure/persistence`; el adaptador implementa los puertos de salida.
4. Un slice **no llama a otro slice**.
5. Entre módulos solo se habla por interfaces publicadas en `<modulo>/core/api`. `port/out` es solo para lo que el módulo necesita de afuera.
6. Una consulta que une datos de varios módulos es una **composición** en `composition/<consulta>`: solo usa `core/api` de los módulos y ningún módulo depende de ella. No es un módulo.
7. Si un módulo necesita lanzar "no encontrado" de otro, define su propia excepción en su `core/exception` (no importa excepciones de otro módulo).

**Web**
8. Los Endpoints solo traducen HTTP (ruta, código de estado, cabeceras). Sin `@ExceptionHandler` locales, sin reglas de negocio.
9. Validación de forma en el Request con Jakarta Bean Validation, **un mensaje por restricción** (en español), activada con `@Valid`. Las reglas de negocio viven en el UseCase o en el dominio.
10. Mappers con **MapStruct** (`@Mapper(componentModel = "spring")`). Los de web van como interfaz anidada en el Endpoint (visibilidad de paquete, no `private`, porque MapStruct genera una clase aparte).

**Errores**
11. Un único manejador global: `shared/errors/GlobalExceptionHandler` (`@RestControllerAdvice`) con `ProblemDetail` (RFC 9457, `application/problem+json`).
12. Las excepciones de aplicación no conocen HTTP: heredan de `NotFoundException` (404), `ConflictException` (409) o `InvalidInputException` (400) y llevan un `code` estable (`MAYUSCULAS_CON_GUION_BAJO`). El manejador traduce tipo → código HTTP.
13. Formato de error: `type` (`urn:cunoc:problem:<tipo>`), `title`, `status`, `detail`, `instance`, `code` y, en validación, `errors: [{field, message}]`.

**Persistencia**
14. Esquema solo por Flyway. `resources/db/migration/V<secuencial>__<descripcion>.sql`; nunca se edita una migración ya aplicada (si el alcance cambia, se acuerda explícitamente). `spring.jpa.hibernate.ddl-auto=validate`. SQL compatible con PostgreSQL.
15. La transacción se declara en el método `handle` del UseCase que escribe (`@Transactional`). Los adaptadores no deciden la transacción de un caso de uso.
16. Se aprovecha la facilidad que brinda el ORM para las consultas sencillas. Para consultas complejas se usan **queries nativas** en un adaptador de `infrastructure/persistence`, con **parámetros seguros con nombre** (`:param` + `@Param`). Nunca concatenar valores en el SQL.
17. Las entidades JPA no se relacionan entre módulos (se guardan ids, no `@ManyToOne` entre módulos).

**Nombres y estilo**
18. Contratos que son interfaces llevan prefijo `I` (`IStudentLookup`, `IEnrollmentRepository`). Los repositorios de Spring Data (`<Entidad>JpaRepository`) **no** lo llevan.
19. Sin DDD táctico (value objects, agregados, factories), sin Mediator, sin módulos Maven.
20. Sin dependencias nuevas ni requisitos funcionales nuevos salvo que la tarea lo pida expresamente.
21. Se conservan rutas, códigos HTTP y JSON de éxito, salvo en la tarea que pida cambiarlos. El formato de errores, `docs/openapi.yaml` y las aserciones de pruebas de integración cambian solo cuando la tarea lo pida.

**Seguridad y configuración**
22. Las credenciales nunca se versionan: llegan por variables de entorno o `.env` (ignorado por Git). `.env.example` documenta las variables con valores ficticios. Nunca commitear `.env`.

**Concurrencia (ya resuelta, no romper)**
23. «Asignar curso» bloquea la fila del curso (SELECT … FOR UPDATE vía ICourseLookup.findByIdForUpdate) dentro de la transacción del handle para no superar el cupo. La BD refuerza con UNIQUE (student_id, course_id), UNIQUE (carne), UNIQUE (codigo) y CHECK (cupo > 0). Los adaptadores traducen DataIntegrityViolationException a la excepción de conflicto correspondiente.

## 4. Cómo añadir un caso de uso (receta)

1. Decide el módulo. Si une datos de varios módulos y no escribe, usa `composition/<consulta>`.
2. Crea `features/<caso>/core`: `<Caso>Command|Query`, `<Caso>Result`, `<Caso>UseCase` (`@Service`; `@Transactional` en `handle` si escribe).
3. Si necesita algo de otro módulo, consume su interfaz en `core/api` (añádela allí si falta, con su implementación en `core/`).
4. Si necesita persistencia nueva: método en el puerto `port/out`, query nativa con parámetros con nombre en `<Entidad>JpaRepository`, implementación en el adaptador. Si cambia el esquema, ver regla 14.
5. Crea `features/<caso>/web/<Caso>Endpoint` (Request con validación y mensajes, Response, WebMapper MapStruct).
6. Excepciones nuevas en `core/exception` heredando de las bases de `shared/errors`, con `code` estable.
7. Actualiza `docs/openapi.yaml` (éxito **y** errores, incluido el nuevo `code` en el enum de `Problem`), `requests.http` y el README si cambia la tabla de endpoints.
8. Pruebas (ver sección 5).

## 5. Pruebas

- **Unitarias** del UseCase con Mockito (sin Spring): una por regla de negocio y por camino de éxito. Ejemplo: `AssignCourseUseCaseTest`.
- **Integración** `AcademicApiIntegrationTest`: MockMvc + Testcontainers (PostgreSQL real). Verifican código HTTP, `code` del error y campos de validación. Se omiten sin Docker (`disabledWithoutDocker`).
- **Arquitectura** `DependencyRulesTest`: dominio puro, `core` sin HTTP/JPA/web/infrastructure, sin llamadas entre slices. Si añades una regla de la sección 3 comprobable por imports, amplía este test.
- Las pruebas no dependen de `.env`: la integración inyecta el datasource con `@DynamicPropertySource`.
- Antes de dar algo por terminado: `./mvnw verify` en verde.

## 6. Trabajo con agentes

### Principios
- **Un agente, un slice/tarea acotada.** No mezclar cambios no relacionados en una misma tarea.
- **Lee antes de escribir**: revisa un slice existente (`students/features/register` y `enrollments/features/assigncourse` son las referencias) y copia su forma.
- **No inventes**: si falta información (reglas, formatos, nombres), pregunta en lugar de suponer. No añadas funcionalidad no pedida.
- **Verifica**: compila y corre pruebas; si no puedes ejecutar algo, dilo explícitamente en el resumen en vez de afirmar que funciona.
- **Cambios pequeños y revisables**: un commit por unidad lógica, mensaje en español, imperativo, descriptivo.

### Definición de terminado (checklist)
- [ ] Respeta las reglas de la sección 3 (el test de arquitectura pasa).
- [ ] Validación de entrada con mensajes; errores vía excepciones de `shared/errors`.
- [ ] Pruebas unitarias + integración del caso, y `./mvnw verify` en verde.
- [ ] `docs/openapi.yaml` actualizado (éxito y errores) y válido.
- [ ] `requests.http` cubre éxito y errores del caso.
- [ ] Sin credenciales ni `.env` en el commit.
- [ ] Resumen final: qué cambió, qué se verificó y qué **no** se pudo verificar.

### Fuera de alcance salvo petición expresa
Autenticación/autorización, paginación, actualización/borrado de recursos, desasignar cursos, nuevas dependencias, nuevas migraciones, DDD táctico, mediador, multi-módulo Maven.

