package edu.cunoc.sa.e3.courses.core.exception;

import edu.cunoc.sa.e3.shared.errors.InvalidInputException;

public class InvalidCourseCapacityException extends InvalidInputException {

    public InvalidCourseCapacityException(int cupo) {
        super("COURSE_CAPACITY_INVALID", "El cupo debe ser mayor que cero (recibido: " + cupo + ").");
    }
}
