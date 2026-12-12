package edu.cunoc.sa.execise1.composition.studentcourses;

import edu.cunoc.sa.execise1.courses.core.api.ICourseLookup;
import edu.cunoc.sa.execise1.enrollments.core.api.IEnrollmentLookup;
import edu.cunoc.sa.execise1.students.core.api.IStudentLookup;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Une datos de students, enrollments y courses usando solo sus paquetes core/api.
 * Ningún módulo depende de esta composición.
 */
@Service
public class StudentCoursesComposition {

    private final IStudentLookup students;
    private final IEnrollmentLookup enrollments;
    private final ICourseLookup courses;

    public StudentCoursesComposition(IStudentLookup students, IEnrollmentLookup enrollments,
            ICourseLookup courses) {
        this.students = students;
        this.enrollments = enrollments;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public StudentCoursesResult handle(StudentCoursesQuery query) {
        Long studentId = query.studentId();
        if (!students.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        List<Long> courseIds = enrollments.findCourseIdsByStudentId(studentId);
        List<StudentCoursesResult.CourseItem> items = courses.findAllByIds(courseIds).stream()
                .map(c -> new StudentCoursesResult.CourseItem(c.id(), c.codigo(), c.nombre(), c.cupo()))
                .toList();
        return new StudentCoursesResult(studentId, items);
    }
}
