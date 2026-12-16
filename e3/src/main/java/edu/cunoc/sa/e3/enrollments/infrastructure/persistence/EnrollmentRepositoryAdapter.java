package edu.cunoc.sa.e3.enrollments.infrastructure.persistence;

import edu.cunoc.sa.e3.enrollments.core.api.EnrollmentEntry;
import edu.cunoc.sa.e3.enrollments.core.exception.CourseAlreadyAssignedException;
import edu.cunoc.sa.e3.enrollments.core.port.out.IEnrollmentRepository;
import edu.cunoc.sa.e3.enrollments.domain.Enrollment;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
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
        try {
            return mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(enrollment)));
        } catch (DataIntegrityViolationException ex) {
            // Inscripción duplicada concurrente: la restricción única de la BD decide.
            throw new CourseAlreadyAssignedException(enrollment.getStudentId(), enrollment.getCourseId());
        }
    }

    @Override
    public boolean existsByStudentIdAndCourseId(Long studentId, Long courseId) {
        return jpa.existsByStudentAndCourse(studentId, courseId);
    }

    @Override
    public List<Long> findCourseIdsByStudentId(Long studentId) {
        return jpa.findCourseIdsByStudent(studentId);
    }

    @Override
    public List<EnrollmentEntry> findByCourseIdInRange(Long courseId, Instant from, Instant to) {
        return jpa.findByCourseAndRange(courseId, from, to).stream()
                .map(e -> new EnrollmentEntry(e.getStudentId(), e.getEnrolledAt()))
                .toList();
    }
}
