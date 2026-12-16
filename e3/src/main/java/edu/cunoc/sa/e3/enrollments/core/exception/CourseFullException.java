package edu.cunoc.sa.e3.enrollments.core.exception;

import edu.cunoc.sa.e3.shared.errors.ConflictException;

public class CourseFullException extends ConflictException {

    public CourseFullException(Long courseId) {
        super("COURSE_FULL", "El curso " + courseId + " no tiene cupo disponible.");
    }
}
