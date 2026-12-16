package edu.cunoc.sa.e3.enrollments.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface EnrollmentJpaRepository extends JpaRepository<EnrollmentJpaEntity, Long> {

    @Query(value = "SELECT EXISTS (SELECT 1 FROM enrollments WHERE student_id = :studentId AND course_id = :courseId)",
            nativeQuery = true)
    boolean existsByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Query(value = "SELECT course_id FROM enrollments WHERE student_id = :studentId ORDER BY id", nativeQuery = true)
    List<Long> findCourseIdsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT e FROM EnrollmentJpaEntity e WHERE e.courseId = :courseId AND e.enrolledAt >= :from AND e.enrolledAt <= :to ORDER BY e.enrolledAt ASC, e.studentId ASC")
    List<EnrollmentJpaEntity> findByCourseAndRange(@Param("courseId") Long courseId,
            @Param("from") Instant from, @Param("to") Instant to);
}
