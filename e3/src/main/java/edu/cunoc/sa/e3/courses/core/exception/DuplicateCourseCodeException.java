package edu.cunoc.sa.e3.courses.core.exception;

import edu.cunoc.sa.e3.shared.errors.ConflictException;

public class DuplicateCourseCodeException extends ConflictException {

    public DuplicateCourseCodeException(String codigo) {
        super("COURSE_CODE_DUPLICATED", "Ya existe un curso con el código '" + codigo + "'.");
    }
}
