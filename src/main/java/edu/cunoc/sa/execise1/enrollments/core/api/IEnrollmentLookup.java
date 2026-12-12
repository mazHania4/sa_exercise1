package edu.cunoc.sa.execise1.enrollments.core.api;

import java.util.List;

/** Contrato que el módulo enrollments publica para otros módulos. */
public interface IEnrollmentLookup {

    List<Long> findCourseIdsByStudentId(Long studentId);
}
