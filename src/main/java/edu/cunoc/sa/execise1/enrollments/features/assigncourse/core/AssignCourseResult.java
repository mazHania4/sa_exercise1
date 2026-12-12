package edu.cunoc.sa.execise1.enrollments.features.assigncourse.core;

import java.time.Instant;

public record AssignCourseResult(Long enrollmentId, Long studentId, Long courseId, Instant enrolledAt) {
}
