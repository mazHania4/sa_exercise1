package edu.cunoc.sa.e3.enrollments.core.exception;

import edu.cunoc.sa.e3.shared.errors.ConflictException;

public class CourseAlreadyAssignedException extends ConflictException {

    public CourseAlreadyAssignedException(Long studentId, Long courseId) {
        super("COURSE_ALREADY_ASSIGNED",
                "El estudiante " + studentId + " ya tiene asignado el curso " + courseId + ".");
    }
}
