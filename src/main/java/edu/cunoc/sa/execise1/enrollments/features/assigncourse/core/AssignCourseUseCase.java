package edu.cunoc.sa.execise1.enrollments.features.assigncourse.core;

import edu.cunoc.sa.execise1.courses.core.api.CourseInfo;
import edu.cunoc.sa.execise1.courses.core.api.ICourseLookup;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseAlreadyAssignedException;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseFullException;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseNotFoundException;
import edu.cunoc.sa.execise1.enrollments.core.exception.StudentNotFoundException;
import edu.cunoc.sa.execise1.enrollments.core.port.out.IEnrollmentRepository;
import edu.cunoc.sa.execise1.enrollments.domain.Enrollment;
import edu.cunoc.sa.execise1.students.core.api.IStudentLookup;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asigna un curso a un estudiante. Reglas: el estudiante y el curso existen,
 * el curso no está repetido y hay cupo. La fila del curso se bloquea durante la
 * transacción para que dos asignaciones simultáneas no superen el cupo.
 */
@Service
public class AssignCourseUseCase {

    private final IStudentLookup students;
    private final ICourseLookup courses;
    private final IEnrollmentRepository enrollments;
    private final Clock clock;

    public AssignCourseUseCase(IStudentLookup students, ICourseLookup courses,
            IEnrollmentRepository enrollments, Clock clock) {
        this.students = students;
        this.courses = courses;
        this.enrollments = enrollments;
        this.clock = clock;
    }

    @Transactional
    public AssignCourseResult handle(AssignCourseCommand command) {
        Long studentId = command.studentId();
        Long courseId = command.courseId();

        if (!students.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        CourseInfo course = courses.findByIdForUpdate(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        if (enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new CourseAlreadyAssignedException(studentId, courseId);
        }
        if (enrollments.countByCourseId(courseId) >= course.cupo()) {
            throw new CourseFullException(courseId, course.cupo());
        }

        Enrollment saved = enrollments.save(new Enrollment(null, studentId, courseId, Instant.now(clock)));
        return new AssignCourseResult(saved.getId(), saved.getStudentId(), saved.getCourseId(), saved.getEnrolledAt());
    }
}
