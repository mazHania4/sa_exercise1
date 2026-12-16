package edu.cunoc.sa.e3.enrollments.core.api;

import java.time.Instant;
import java.util.List;

/** Contrato que el módulo enrollments publica para otros módulos. */
public interface IEnrollmentLookup {

    List<Long> findCourseIdsByStudentId(Long studentId);

    /** Inscripciones del curso cuyo {@code enrolled_at} está en [{@code from}, {@code to}], ordenadas por fecha y luego por studentId. */
    List<EnrollmentEntry> findByCourseIdInRange(Long courseId, Instant from, Instant to);
}
