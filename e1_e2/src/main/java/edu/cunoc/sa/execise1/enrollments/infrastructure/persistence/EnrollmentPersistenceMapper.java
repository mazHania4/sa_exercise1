package edu.cunoc.sa.execise1.enrollments.infrastructure.persistence;

import edu.cunoc.sa.execise1.enrollments.domain.Enrollment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface EnrollmentPersistenceMapper {

    Enrollment toDomain(EnrollmentJpaEntity entity);

    EnrollmentJpaEntity toEntity(Enrollment enrollment);
}
