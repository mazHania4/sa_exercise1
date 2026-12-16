package edu.cunoc.sa.e3.courses.infrastructure.persistence;

import edu.cunoc.sa.e3.courses.core.port.out.ICourseSeats;
import org.springframework.stereotype.Repository;

@Repository
class CourseSeatsAdapter implements ICourseSeats {

    private final CourseJpaRepository jpa;

    CourseSeatsAdapter(CourseJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Result tryReserve(Long courseId) {
        if (!jpa.existsById(courseId)) {
            return Result.COURSE_NOT_FOUND;
        }
        int updated = jpa.decrementCupoIfAvailable(courseId);
        return updated > 0 ? Result.RESERVED : Result.COURSE_FULL;
    }
}
