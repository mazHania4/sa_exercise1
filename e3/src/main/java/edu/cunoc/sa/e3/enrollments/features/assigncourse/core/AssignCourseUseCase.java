package edu.cunoc.sa.e3.enrollments.features.assigncourse.core;

import edu.cunoc.sa.e3.courses.core.port.out.ICourseSeats;
import edu.cunoc.sa.e3.enrollments.core.exception.CourseAlreadyAssignedException;
import edu.cunoc.sa.e3.enrollments.core.exception.CourseFullException;
import edu.cunoc.sa.e3.enrollments.core.exception.CourseNotFoundException;
import edu.cunoc.sa.e3.enrollments.core.exception.StudentNotFoundException;
import edu.cunoc.sa.e3.enrollments.core.port.out.IEnrollmentRepository;
import edu.cunoc.sa.e3.enrollments.domain.Enrollment;
import edu.cunoc.sa.e3.students.core.api.IStudentLookup;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Asigna un curso a un estudiante de forma atómica.
 * El cupo se descuenta en la BD con un UPDATE condicional; la transacción
 * deshace el decremento si el INSERT de la inscripción falla por duplicado.
 */
@Service
public class AssignCourseUseCase {

    private final IStudentLookup students;
    private final ICourseSeats courseSeats;
    private final IEnrollmentRepository enrollments;
    private final Clock clock;

    public AssignCourseUseCase(IStudentLookup students, ICourseSeats courseSeats,
            IEnrollmentRepository enrollments, Clock clock) {
        this.students = students;
        this.courseSeats = courseSeats;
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
        if (enrollments.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new CourseAlreadyAssignedException(studentId, courseId);
        }
        switch (courseSeats.tryReserve(courseId)) {
            case COURSE_NOT_FOUND -> throw new CourseNotFoundException(courseId);
            case COURSE_FULL -> throw new CourseFullException(courseId);
            case RESERVED -> { /* cupo decrementado; continuar */ }
        }

        Enrollment saved = enrollments.save(
                new Enrollment(null, studentId, courseId,
                        Instant.now(clock).truncatedTo(ChronoUnit.MICROS)));
        return new AssignCourseResult(saved.getId(), saved.getStudentId(), saved.getCourseId(),
                saved.getEnrolledAt());
    }
}
