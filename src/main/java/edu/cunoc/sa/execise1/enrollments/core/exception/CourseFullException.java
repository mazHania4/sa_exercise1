package edu.cunoc.sa.execise1.enrollments.core.exception;

import edu.cunoc.sa.execise1.shared.errors.ConflictException;

public class CourseFullException extends ConflictException {

    public CourseFullException(Long courseId, int cupo) {
        super("COURSE_FULL", "El curso " + courseId + " no tiene cupo disponible (cupo total: " + cupo + ").");
    }
}
