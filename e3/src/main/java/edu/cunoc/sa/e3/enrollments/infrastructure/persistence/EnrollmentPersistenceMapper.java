package edu.cunoc.sa.e3.enrollments.infrastructure.persistence;

import edu.cunoc.sa.e3.enrollments.domain.Enrollment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface EnrollmentPersistenceMapper {

    Enrollment toDomain(EnrollmentJpaEntity entity);

    EnrollmentJpaEntity toEntity(Enrollment enrollment);
}
