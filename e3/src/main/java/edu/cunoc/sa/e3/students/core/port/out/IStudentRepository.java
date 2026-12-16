package edu.cunoc.sa.e3.students.core.port.out;

import edu.cunoc.sa.e3.students.domain.Student;
import java.util.Collection;
import java.util.List;

public interface IStudentRepository {

    Student save(Student student);

    boolean existsByCarne(String carne);

    boolean existsById(Long id);

    List<Student> findAllByIds(Collection<Long> ids);
}
