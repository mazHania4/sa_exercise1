package edu.cunoc.sa.e3.composition.coursestudents;

import java.time.Instant;
import java.util.List;

record CourseStudentsResult(String courseCode, String courseName, Instant from, Instant to,
        List<StudentItem> students) {

    record StudentItem(Long studentId, String carne, String nombre, String correo, Instant enrolledAt) {
    }
}
