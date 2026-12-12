package edu.cunoc.sa.execise1.students.core.exception;

import edu.cunoc.sa.execise1.shared.errors.ConflictException;

public class DuplicateCarneException extends ConflictException {

    public DuplicateCarneException(String carne) {
        super("STUDENT_CARNE_DUPLICATED", "Ya existe un estudiante con el carné '" + carne + "'.");
    }
}
