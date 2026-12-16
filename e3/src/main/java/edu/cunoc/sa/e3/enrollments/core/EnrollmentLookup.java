package edu.cunoc.sa.e3.enrollments.core;

import edu.cunoc.sa.e3.enrollments.core.api.EnrollmentEntry;
import edu.cunoc.sa.e3.enrollments.core.api.IEnrollmentLookup;
import edu.cunoc.sa.e3.enrollments.core.port.out.IEnrollmentRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class EnrollmentLookup implements IEnrollmentLookup {

    private final IEnrollmentRepository repository;

    EnrollmentLookup(IEnrollmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Long> findCourseIdsByStudentId(Long studentId) {
        return repository.findCourseIdsByStudentId(studentId);
    }

    @Override
    public List<EnrollmentEntry> findByCourseIdInRange(Long courseId, Instant from, Instant to) {
        return repository.findByCourseIdInRange(courseId, from, to);
    }
}
