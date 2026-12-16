package edu.cunoc.sa.e3.composition.coursestudents;

import java.time.Instant;

record CourseStudentsQuery(String courseCode, Instant from, Instant to) {
}
