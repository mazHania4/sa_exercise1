package edu.cunoc.sa.execise1.enrollments.infrastructure.persistence;

import edu.cunoc.sa.execise1.enrollments.core.port.out.IEnrollmentRepository;
import edu.cunoc.sa.execise1.enrollments.domain.Enrollment;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
class EnrollmentRepositoryAdapter implements IEnrollmentRepository {

    private final EnrollmentJpaRepository jpa;
    private final EnrollmentPersistenceMapper mapper;

    EnrollmentRepositoryAdapter(EnrollmentJpaRepository jpa, EnrollmentPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Enrollment save(Enrollment enrollment) {
        return mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(enrollment)));
    }

    @Override
    public boolean existsByStudentIdAndCourseId(Long studentId, Long courseId) {
        return jpa.existsByStudentAndCourse(studentId, courseId);
    }

    @Override
    public long countByCourseId(Long courseId) {
        return jpa.countByCourse(courseId);
    }

    @Override
    public List<Long> findCourseIdsByStudentId(Long studentId) {
        return jpa.findCourseIdsByStudent(studentId);
    }
}
