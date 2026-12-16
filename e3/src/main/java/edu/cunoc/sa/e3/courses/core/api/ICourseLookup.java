package edu.cunoc.sa.e3.courses.core.api;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Contrato que el módulo courses publica para otros módulos. */
public interface ICourseLookup {

    /** Busca un curso por su código. */
    Optional<CourseInfo> findByCode(String codigo);

    /** Devuelve los cursos pedidos, ordenados por código. Ignora los ids inexistentes. */
    List<CourseInfo> findAllByIds(Collection<Long> courseIds);
}
