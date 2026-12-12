package edu.cunoc.sa.execise1.courses.core;

import edu.cunoc.sa.execise1.courses.core.api.CourseInfo;
import edu.cunoc.sa.execise1.courses.core.api.ICourseLookup;
import edu.cunoc.sa.execise1.courses.core.port.out.ICourseRepository;
import edu.cunoc.sa.execise1.courses.domain.Course;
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
    public Optional<CourseInfo> findByIdForUpdate(Long courseId) {
        return repository.findByIdForUpdate(courseId).map(CourseLookup::toInfo);
    }

    @Override
    public List<CourseInfo> findAllByIds(Collection<Long> courseIds) {
        return repository.findAllByIds(courseIds).stream().map(CourseLookup::toInfo).toList();
    }

    private static CourseInfo toInfo(Course c) {
        return new CourseInfo(c.getId(), c.getCodigo(), c.getNombre(), c.getCupo());
    }
}
