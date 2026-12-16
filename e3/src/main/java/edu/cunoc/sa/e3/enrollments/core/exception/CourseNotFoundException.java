package edu.cunoc.sa.e3.enrollments.core.exception;

import edu.cunoc.sa.e3.shared.errors.NotFoundException;

public class CourseNotFoundException extends NotFoundException {

    public CourseNotFoundException(Long courseId) {
        super("COURSE_NOT_FOUND", "No existe el curso con id " + courseId + ".");
    }
}
