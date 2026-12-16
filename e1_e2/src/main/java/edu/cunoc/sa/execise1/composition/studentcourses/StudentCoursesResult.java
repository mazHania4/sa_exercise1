package edu.cunoc.sa.execise1.composition.studentcourses;

import java.util.List;

public record StudentCoursesResult(Long studentId, List<CourseItem> courses) {

    public record CourseItem(Long id, String codigo, String nombre, int cupo) {
    }
}
