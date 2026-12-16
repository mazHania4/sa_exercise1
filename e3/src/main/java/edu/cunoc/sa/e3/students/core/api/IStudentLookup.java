package edu.cunoc.sa.e3.students.core.api;

import java.util.Collection;
import java.util.List;

/** Contrato que el módulo students publica para otros módulos. */
public interface IStudentLookup {

    boolean existsById(Long studentId);

    /** Devuelve los estudiantes con los ids dados. Los ids inexistentes se ignoran. */
    List<StudentInfo> findAllByIds(Collection<Long> ids);
}
