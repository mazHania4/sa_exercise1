package edu.cunoc.sa.execise1.enrollments.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface EnrollmentJpaRepository extends JpaRepository<EnrollmentJpaEntity, Long> {

    @Query(value = "SELECT EXISTS (SELECT 1 FROM enrollments WHERE student_id = :studentId AND course_id = :courseId)",
            nativeQuery = true)
    boolean existsByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Query(value = "SELECT COUNT(*) FROM enrollments WHERE course_id = :courseId", nativeQuery = true)
    long countByCourse(@Param("courseId") Long courseId);

    @Query(value = "SELECT course_id FROM enrollments WHERE student_id = :studentId ORDER BY id", nativeQuery = true)
    List<Long> findCourseIdsByStudent(@Param("studentId") Long studentId);
}
