package edu.cunoc.sa.execise1.enrollments.core;

import edu.cunoc.sa.execise1.enrollments.core.api.IEnrollmentLookup;
import edu.cunoc.sa.execise1.enrollments.core.port.out.IEnrollmentRepository;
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
}
