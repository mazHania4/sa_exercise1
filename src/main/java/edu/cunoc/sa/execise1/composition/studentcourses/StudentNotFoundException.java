package edu.cunoc.sa.execise1.composition.studentcourses;

import edu.cunoc.sa.execise1.shared.errors.NotFoundException;

public class StudentNotFoundException extends NotFoundException {

    public StudentNotFoundException(Long studentId) {
        super("STUDENT_NOT_FOUND", "No existe el estudiante con id " + studentId + ".");
    }
}
