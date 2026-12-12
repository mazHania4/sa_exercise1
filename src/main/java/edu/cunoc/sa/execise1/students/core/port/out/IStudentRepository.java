package edu.cunoc.sa.execise1.students.core.port.out;

import edu.cunoc.sa.execise1.students.domain.Student;

public interface IStudentRepository {

    Student save(Student student);

    boolean existsByCarne(String carne);

    boolean existsById(Long id);
}
