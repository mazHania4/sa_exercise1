package edu.cunoc.sa.e3.composition.coursestudents;

import edu.cunoc.sa.e3.courses.core.api.CourseInfo;
import edu.cunoc.sa.e3.courses.core.api.ICourseLookup;
import edu.cunoc.sa.e3.enrollments.core.api.EnrollmentEntry;
import edu.cunoc.sa.e3.enrollments.core.api.IEnrollmentLookup;
import edu.cunoc.sa.e3.students.core.api.IStudentLookup;
import edu.cunoc.sa.e3.students.core.api.StudentInfo;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Une datos de courses, enrollments y students usando solo sus paquetes core/api.
 * Ningún módulo depende de esta composición.
 */
@Service
public class CourseStudentsComposition {

    private final ICourseLookup courses;
    private final IEnrollmentLookup enrollments;
    private final IStudentLookup students;

    public CourseStudentsComposition(ICourseLookup courses, IEnrollmentLookup enrollments,
            IStudentLookup students) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.students = students;
    }

    @Transactional(readOnly = true)
    public CourseStudentsResult handle(CourseStudentsQuery query) {
        if (!query.from().isBefore(query.to())) {
            throw new InvalidDateRangeException();
        }
        CourseInfo course = courses.findByCode(query.courseCode())
                .orElseThrow(() -> new CourseNotFoundException(query.courseCode()));

        List<EnrollmentEntry> entries = enrollments.findByCourseIdInRange(
                course.id(), query.from(), query.to());

        List<Long> studentIds = entries.stream().map(EnrollmentEntry::studentId).toList();
        Map<Long, StudentInfo> studentMap = students.findAllByIds(studentIds).stream()
                .collect(Collectors.toMap(StudentInfo::id, s -> s));

        List<CourseStudentsResult.StudentItem> items = entries.stream()
                .map(e -> {
                    StudentInfo s = studentMap.get(e.studentId());
                    return new CourseStudentsResult.StudentItem(
                            s.id(), s.carne(), s.nombre(), s.correo(), e.enrolledAt());
                })
                .toList();

        return new CourseStudentsResult(course.codigo(), course.nombre(),
                query.from(), query.to(), items);
    }
}
