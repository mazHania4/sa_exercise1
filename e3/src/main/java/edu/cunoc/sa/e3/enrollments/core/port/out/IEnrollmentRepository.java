package edu.cunoc.sa.e3.enrollments.core.port.out;

import edu.cunoc.sa.e3.enrollments.core.api.EnrollmentEntry;
import edu.cunoc.sa.e3.enrollments.domain.Enrollment;
import java.time.Instant;
import java.util.List;

public interface IEnrollmentRepository {

    Enrollment save(Enrollment enrollment);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    List<Long> findCourseIdsByStudentId(Long studentId);

    List<EnrollmentEntry> findByCourseIdInRange(Long courseId, Instant from, Instant to);
}
