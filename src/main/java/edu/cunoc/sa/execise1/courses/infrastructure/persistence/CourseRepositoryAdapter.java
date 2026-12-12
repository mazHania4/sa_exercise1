package edu.cunoc.sa.execise1.courses.infrastructure.persistence;

import edu.cunoc.sa.execise1.courses.core.exception.DuplicateCourseCodeException;
import edu.cunoc.sa.execise1.courses.core.port.out.ICourseRepository;
import edu.cunoc.sa.execise1.courses.domain.Course;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class CourseRepositoryAdapter implements ICourseRepository {

    private final CourseJpaRepository jpa;
    private final CoursePersistenceMapper mapper;

    CourseRepositoryAdapter(CourseJpaRepository jpa, CoursePersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Course save(Course course) {
        try {
            return mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(course)));
        } catch (DataIntegrityViolationException ex) {
            // Carrera entre la verificación previa y el INSERT: la restricción única de la BD decide.
            throw new DuplicateCourseCodeException(course.getCodigo());
        }
    }

    @Override
    public boolean existsByCodigo(String codigo) {
        return jpa.existsByCodigo(codigo);
    }

    @Override
    public Optional<Course> findByIdForUpdate(Long id) {
        return jpa.findByIdForUpdate(id).map(mapper::toDomain);
    }

    @Override
    public List<Course> findAllByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return jpa.findAllByIds(ids).stream().map(mapper::toDomain).toList();
    }
}
