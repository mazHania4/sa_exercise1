package edu.cunoc.sa.e3.courses.infrastructure.persistence;

import edu.cunoc.sa.e3.courses.domain.Course;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface CoursePersistenceMapper {

    Course toDomain(CourseJpaEntity entity);

    CourseJpaEntity toEntity(Course course);
}
