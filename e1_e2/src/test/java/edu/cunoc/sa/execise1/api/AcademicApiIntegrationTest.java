package edu.cunoc.sa.execise1.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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

    // ---- helpers ----
    private long createStudent() throws Exception {
        return idOf(mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON)
                .content(student(unique("S")))).andExpect(status().isCreated()).andReturn());
    }

    private long createCourse(String codigo, int cupo) throws Exception {
        return idOf(mvc.perform(post("/api/courses").contentType(MediaType.APPLICATION_JSON)
                .content(course(codigo, cupo))).andExpect(status().isCreated()).andReturn());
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
