package edu.cunoc.sa.e3.composition.coursestudents;

import edu.cunoc.sa.e3.shared.errors.NotFoundException;

class CourseNotFoundException extends NotFoundException {

    CourseNotFoundException(String codigo) {
        super("COURSE_NOT_FOUND", "No existe el curso con código '" + codigo + "'.");
    }
}
