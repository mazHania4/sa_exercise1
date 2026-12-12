package edu.cunoc.sa.execise1.courses.core.exception;

import edu.cunoc.sa.execise1.shared.errors.ConflictException;

public class DuplicateCourseCodeException extends ConflictException {

    public DuplicateCourseCodeException(String codigo) {
        super("COURSE_CODE_DUPLICATED", "Ya existe un curso con el código '" + codigo + "'.");
    }
}
