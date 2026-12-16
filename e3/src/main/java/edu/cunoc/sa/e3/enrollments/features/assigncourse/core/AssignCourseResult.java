package edu.cunoc.sa.e3.enrollments.features.assigncourse.core;

import java.time.Instant;

public record AssignCourseResult(Long enrollmentId, Long studentId, Long courseId, Instant enrolledAt) {
}
