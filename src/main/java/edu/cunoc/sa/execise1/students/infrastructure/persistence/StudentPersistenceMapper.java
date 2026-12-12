package edu.cunoc.sa.execise1.students.infrastructure.persistence;

import edu.cunoc.sa.execise1.students.domain.Student;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface StudentPersistenceMapper {

    Student toDomain(StudentJpaEntity entity);

    StudentJpaEntity toEntity(Student student);
}
