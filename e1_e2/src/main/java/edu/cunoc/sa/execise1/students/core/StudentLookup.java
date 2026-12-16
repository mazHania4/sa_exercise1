package edu.cunoc.sa.execise1.students.core;

import edu.cunoc.sa.execise1.students.core.api.IStudentLookup;
import edu.cunoc.sa.execise1.students.core.port.out.IStudentRepository;
import org.springframework.stereotype.Component;

@Component
class StudentLookup implements IStudentLookup {

    private final IStudentRepository repository;

    StudentLookup(IStudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsById(Long studentId) {
        return repository.existsById(studentId);
    }
}
