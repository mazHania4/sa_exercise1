package edu.cunoc.sa.execise1.enrollments.core.exception;

import edu.cunoc.sa.execise1.shared.errors.ConflictException;

public class CourseAlreadyAssignedException extends ConflictException {

    public CourseAlreadyAssignedException(Long studentId, Long courseId) {
        super("COURSE_ALREADY_ASSIGNED",
                "El estudiante " + studentId + " ya tiene asignado el curso " + courseId + ".");
    }
}
