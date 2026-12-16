package edu.cunoc.sa.execise1.courses.core.port.out;

import edu.cunoc.sa.execise1.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ICourseRepository {

    Course save(Course course);

    boolean existsByCodigo(String codigo);

    /** Lee el curso bloqueando su fila hasta que termine la transacción en curso. */
    Optional<Course> findByIdForUpdate(Long id);

    List<Course> findAllByIds(Collection<Long> ids);
}
