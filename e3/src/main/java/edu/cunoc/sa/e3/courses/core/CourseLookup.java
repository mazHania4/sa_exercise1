package edu.cunoc.sa.e3.courses.core;

import edu.cunoc.sa.e3.courses.core.api.CourseInfo;
import edu.cunoc.sa.e3.courses.core.api.ICourseLookup;
import edu.cunoc.sa.e3.courses.core.port.out.ICourseRepository;
import edu.cunoc.sa.e3.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class CourseLookup implements ICourseLookup {

    private final ICourseRepository repository;

    CourseLookup(ICourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<CourseInfo> findByCode(String codigo) {
        return repository.findByCode(codigo).map(CourseLookup::toInfo);
    }

    @Override
    public List<CourseInfo> findAllByIds(Collection<Long> courseIds) {
        return repository.findAllByIds(courseIds).stream().map(CourseLookup::toInfo).toList();
    }

    private static CourseInfo toInfo(Course c) {
        return new CourseInfo(c.getId(), c.getCodigo(), c.getNombre(), c.getCupo());
    }
}
