package edu.cunoc.sa.e3.courses.core.port.out;

import edu.cunoc.sa.e3.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ICourseRepository {

    Course save(Course course);

    boolean existsByCodigo(String codigo);

    Optional<Course> findByCode(String codigo);

    List<Course> findAllByIds(Collection<Long> ids);
}
