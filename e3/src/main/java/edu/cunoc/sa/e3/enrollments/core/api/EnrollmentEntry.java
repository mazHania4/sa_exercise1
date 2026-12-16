package edu.cunoc.sa.e3.enrollments.core.api;

import java.time.Instant;

/** Vista de una inscripción que el módulo enrollments publica para composiciones. */
public record EnrollmentEntry(Long studentId, Instant enrolledAt) {
}
