package edu.cunoc.sa.execise1.courses.core.api;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Contrato que el módulo courses publica para otros módulos. */
public interface ICourseLookup {

    /**
     * Busca el curso y bloquea su fila hasta el fin de la transacción del llamador;
     * sirve para comprobar el cupo sin sobreinscribir bajo concurrencia.
     */
    Optional<CourseInfo> findByIdForUpdate(Long courseId);

    /** Devuelve los cursos pedidos, ordenados por código. Ignora los ids inexistentes. */
    List<CourseInfo> findAllByIds(Collection<Long> courseIds);
}
