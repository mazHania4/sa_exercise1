package edu.cunoc.sa.execise1.enrollments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.cunoc.sa.execise1.courses.core.api.CourseInfo;
import edu.cunoc.sa.execise1.courses.core.api.ICourseLookup;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseAlreadyAssignedException;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseFullException;
import edu.cunoc.sa.execise1.enrollments.core.exception.CourseNotFoundException;
import edu.cunoc.sa.execise1.enrollments.core.exception.StudentNotFoundException;
import edu.cunoc.sa.execise1.enrollments.core.port.out.IEnrollmentRepository;
import edu.cunoc.sa.execise1.enrollments.domain.Enrollment;
import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseCommand;
import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseResult;
import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseUseCase;
import edu.cunoc.sa.execise1.students.core.api.IStudentLookup;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AssignCourseUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T10:00:00Z");

    private IStudentLookup students;
    private ICourseLookup courses;
    private IEnrollmentRepository enrollments;
    private AssignCourseUseCase useCase;

    @BeforeEach
    void setUp() {
        students = mock(IStudentLookup.class);
        courses = mock(ICourseLookup.class);
        enrollments = mock(IEnrollmentRepository.class);
        useCase = new AssignCourseUseCase(students, courses, enrollments, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void assignsCourseWhenAllRulesHold() {
        when(students.existsById(1L)).thenReturn(true);
        when(courses.findByIdForUpdate(2L)).thenReturn(Optional.of(new CourseInfo(2L, "MAT101", "Matemática", 2)));
        when(enrollments.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(enrollments.countByCourseId(2L)).thenReturn(1L);
        when(enrollments.save(any())).thenReturn(new Enrollment(9L, 1L, 2L, NOW));

        AssignCourseResult result = useCase.handle(new AssignCourseCommand(1L, 2L));

        assertThat(result).isEqualTo(new AssignCourseResult(9L, 1L, 2L, NOW));
    }

    @Test
    void failsWhenStudentDoesNotExist() {
        when(students.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> useCase.handle(new AssignCourseCommand(1L, 2L)))
                .isInstanceOf(StudentNotFoundException.class);
        verify(enrollments, never()).save(any());
    }

    @Test
    void failsWhenCourseDoesNotExist() {
        when(students.existsById(1L)).thenReturn(true);
        when(courses.findByIdForUpdate(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.handle(new AssignCourseCommand(1L, 2L)))
                .isInstanceOf(CourseNotFoundException.class);
        verify(enrollments, never()).save(any());
    }

    @Test
    void failsWhenCourseAlreadyAssigned() {
        when(students.existsById(1L)).thenReturn(true);
        when(courses.findByIdForUpdate(2L)).thenReturn(Optional.of(new CourseInfo(2L, "MAT101", "Matemática", 5)));
        when(enrollments.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> useCase.handle(new AssignCourseCommand(1L, 2L)))
                .isInstanceOf(CourseAlreadyAssignedException.class);
        verify(enrollments, never()).save(any());
    }

    @Test
    void failsWhenCourseHasNoCapacityLeft() {
        when(students.existsById(1L)).thenReturn(true);
        when(courses.findByIdForUpdate(2L)).thenReturn(Optional.of(new CourseInfo(2L, "MAT101", "Matemática", 2)));
        when(enrollments.existsByStudentIdAndCourseId(1L, 2L)).thenReturn(false);
        when(enrollments.countByCourseId(2L)).thenReturn(2L);

        assertThatThrownBy(() -> useCase.handle(new AssignCourseCommand(1L, 2L)))
                .isInstanceOf(CourseFullException.class);
        verify(enrollments, never()).save(any());
    }
}
