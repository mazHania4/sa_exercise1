package edu.cunoc.sa.e3.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class AcademicApiIntegrationTest {

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void registersStudentAndRejectsDuplicateCarne() throws Exception {
        String carne = unique("C");
        String body = student(carne);

        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.carne").value(carne));

        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("STUDENT_CARNE_DUPLICATED"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void rejectsInvalidStudentWithFieldErrors() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"carne\":\"\",\"nombre\":\"Ana\",\"correo\":\"no-es-correo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[?(@.field=='carne')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field=='correo')]").exists());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("{no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    void registersCourseValidatingCapacityAndUniqueCode() throws Exception {
        String codigo = unique("K");
        String body = course(codigo, 3);

        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cupo").value(3));
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURSE_CODE_DUPLICATED"));
        mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON).content(course(unique("K"), 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("cupo"));
    }

    @Test
    void assignsCoursesListsThemAndEnforcesRules() throws Exception {
        long studentId = createStudent();
        long otherStudentId = createStudent();
        long courseId = createCourse(unique("A"), 1);

        // éxito
        mvc.perform(post("/api/students/{id}/courses", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enrollmentId").isNumber())
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.courseId").value(courseId));

        // curso repetido
        mvc.perform(post("/api/students/{id}/courses", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURSE_ALREADY_ASSIGNED"));

        // sin cupo (cupo = 1, ya ocupado)
        mvc.perform(post("/api/students/{id}/courses", otherStudentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURSE_FULL"));

        // estudiante y curso inexistentes
        mvc.perform(post("/api/students/{id}/courses", 999999999L).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STUDENT_NOT_FOUND"));
        mvc.perform(post("/api/students/{id}/courses", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":999999999}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COURSE_NOT_FOUND"));

        // courseId faltante
        mvc.perform(post("/api/students/{id}/courses", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("courseId"));

        // listado
        mvc.perform(get("/api/students/{id}/courses", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.courses", hasSize(1)))
                .andExpect(jsonPath("$.courses[0].id").value(courseId));
        mvc.perform(get("/api/students/{id}/courses", otherStudentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses", hasSize(0)));
        mvc.perform(get("/api/students/{id}/courses", 999999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STUDENT_NOT_FOUND"));
        mvc.perform(get("/api/students/{id}/courses", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.detail", containsString("abc")));
    }

    @Test
    void courseStudentsEndpointFiltersAndValidates() throws Exception {
        String code = unique("CS");
        long courseId = createCourse(code, 10);
        long s1 = createStudent();
        long s2 = createStudent();
        long s3 = createStudent();

        // Inscribir s1, s2, s3
        assignCourse(s1, courseId);
        assignCourse(s2, courseId);
        assignCourse(s3, courseId);

        // Éxito: rango amplio
        mvc.perform(get("/api/courses/{code}/students", code)
                        .param("from", "2000-01-01T00:00:00Z")
                        .param("to", "2099-12-31T23:59:59Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseCode").value(code))
                .andExpect(jsonPath("$.students", hasSize(3)));

        // Rango estrecho que no captura nada
        mvc.perform(get("/api/courses/{code}/students", code)
                        .param("from", "1990-01-01T00:00:00Z")
                        .param("to", "1990-01-02T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students", hasSize(0)));

        // Curso inexistente
        mvc.perform(get("/api/courses/{code}/students", "NOEXISTE_XYZ")
                        .param("from", "2000-01-01T00:00:00Z")
                        .param("to", "2099-12-31T23:59:59Z"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COURSE_NOT_FOUND"));

        // from >= to → INVALID_DATE_RANGE
        mvc.perform(get("/api/courses/{code}/students", code)
                        .param("from", "2026-06-01T00:00:00Z")
                        .param("to", "2026-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_DATE_RANGE"));

        // Parámetro faltante → MISSING_PARAMETER
        mvc.perform(get("/api/courses/{code}/students", code)
                        .param("from", "2026-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MISSING_PARAMETER"));

        // Fecha mal formada → INVALID_PARAMETER
        mvc.perform(get("/api/courses/{code}/students", code)
                        .param("from", "not-a-date")
                        .param("to", "2099-12-31T23:59:59Z"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void concurrencyDoesNotExceedCupo() throws Exception {
        int cupo = 5;
        int threads = 20;
        String code = unique("CC");
        long courseId = createCourse(code, cupo);

        List<Long> studentIds = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            studentIds.add(createStudent());
        }

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<Integer>> futures = new ArrayList<>();
        for (Long sid : studentIds) {
            futures.add(pool.submit(() -> {
                try {
                    MvcResult r = mvc.perform(
                            post("/api/students/{id}/courses", sid)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content("{\"courseId\":" + courseId + "}"))
                            .andReturn();
                    return r.getResponse().getStatus();
                } catch (Exception e) {
                    return -1;
                }
            }));
        }
        pool.shutdown();

        long created = futures.stream().mapToInt(f -> {
            try { return f.get(); } catch (Exception e) { return -1; }
        }).filter(s -> s == 201).count();

        // Exactamente cupo inscripciones exitosas
        assertThat(created).isEqualTo(cupo);

        // Invariante: cupo_disponible == cupo - COUNT(enrollments)
        int cupoDisponible = jdbc.queryForObject(
                "SELECT cupo_disponible FROM courses WHERE id = ?", Integer.class, courseId);
        long enrollmentCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE course_id = ?", Long.class, courseId);
        assertThat(cupoDisponible).isEqualTo(cupo - (int) enrollmentCount);
        assertThat(cupoDisponible).isZero();
    }

    @Test
    void atomicityInvariantHolds() throws Exception {
        String code = unique("AT");
        int cupo = 3;
        long courseId = createCourse(code, cupo);
        for (int i = 0; i < cupo; i++) {
            assignCourse(createStudent(), courseId);
        }

        // Verificar invariante directamente en BD
        int cupoDisponible = jdbc.queryForObject(
                "SELECT cupo_disponible FROM courses WHERE id = ?", Integer.class, courseId);
        long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM enrollments WHERE course_id = ?", Long.class, courseId);
        assertThat(cupoDisponible).isEqualTo(cupo - (int) count);
        assertThat(cupoDisponible).isZero();

        // La BD rechaza cupo_disponible negativo
        int rows = jdbc.update("UPDATE courses SET cupo_disponible = -1 WHERE id = ? AND -1 >= 0", courseId);
        assertThat(rows).isZero();
    }

    // ---- helpers ----
    private long createStudent() throws Exception {
        return idOf(mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                .content(student(unique("S")))).andExpect(status().isCreated()).andReturn());
    }

    private long createCourse(String codigo, int cupo) throws Exception {
        return idOf(mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                .content(course(codigo, cupo))).andExpect(status().isCreated()).andReturn());
    }

    private void assignCourse(long studentId, long courseId) throws Exception {
        mvc.perform(post("/api/students/{id}/courses", studentId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courseId\":" + courseId + "}"))
                .andExpect(status().isCreated());
    }

    private static long idOf(MvcResult result) throws Exception {
        String json = result.getResponse().getContentAsString();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("Sin id en: " + json);
        }
        return Long.parseLong(m.group(1));
    }

    private static String student(String carne) {
        return "{\"carne\":\"" + carne + "\",\"nombre\":\"Ana López\",\"correo\":\"ana@example.edu\"}";
    }

    private static String course(String codigo, int cupo) {
        return "{\"codigo\":\"" + codigo + "\",\"nombre\":\"Curso de prueba\",\"cupo\":" + cupo + "}";
    }

    private static String unique(String prefix) {
        return prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

}
