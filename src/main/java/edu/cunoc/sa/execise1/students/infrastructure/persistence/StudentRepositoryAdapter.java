package edu.cunoc.sa.execise1.students.infrastructure.persistence;

import edu.cunoc.sa.execise1.students.core.exception.DuplicateCarneException;
import edu.cunoc.sa.execise1.students.core.port.out.IStudentRepository;
import edu.cunoc.sa.execise1.students.domain.Student;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class StudentRepositoryAdapter implements IStudentRepository {

    private final StudentJpaRepository jpa;
    private final StudentPersistenceMapper mapper;

    StudentRepositoryAdapter(StudentJpaRepository jpa, StudentPersistenceMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Student save(Student student) {
        try {
            return mapper.toDomain(jpa.saveAndFlush(mapper.toEntity(student)));
        } catch (DataIntegrityViolationException ex) {
            // Carrera entre la verificación previa y el INSERT: la restricción única de la BD decide.
            throw new DuplicateCarneException(student.getCarne());
        }
    }

    @Override
    public boolean existsByCarne(String carne) {
        return jpa.existsByCarne(carne);
    }

    @Override
    public boolean existsById(Long id) {
        return jpa.existsByStudentId(id);
    }
}
