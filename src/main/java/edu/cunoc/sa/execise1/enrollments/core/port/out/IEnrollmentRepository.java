package edu.cunoc.sa.execise1.enrollments.core.port.out;

import edu.cunoc.sa.execise1.enrollments.domain.Enrollment;
import java.util.List;

public interface IEnrollmentRepository {

    Enrollment save(Enrollment enrollment);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    long countByCourseId(Long courseId);

    List<Long> findCourseIdsByStudentId(Long studentId);
}
