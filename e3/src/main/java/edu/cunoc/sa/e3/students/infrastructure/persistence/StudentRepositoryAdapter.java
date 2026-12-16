package edu.cunoc.sa.e3.students.infrastructure.persistence;

import edu.cunoc.sa.e3.students.core.exception.DuplicateCarneException;
import edu.cunoc.sa.e3.students.core.port.out.IStudentRepository;
import edu.cunoc.sa.e3.students.domain.Student;
import java.util.Collection;
import java.util.List;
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

    @Override
    public List<Student> findAllByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return jpa.findAllByStudentIds(ids).stream().map(mapper::toDomain).toList();
    }
}
