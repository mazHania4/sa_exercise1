package edu.cunoc.sa.execise1.students.features.register.core;

import edu.cunoc.sa.execise1.students.core.exception.DuplicateCarneException;
import edu.cunoc.sa.execise1.students.core.port.out.IStudentRepository;
import edu.cunoc.sa.execise1.students.domain.Student;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterStudentUseCase {

    private final IStudentRepository students;

    public RegisterStudentUseCase(IStudentRepository students) {
        this.students = students;
    }

    @Transactional
    public RegisterStudentResult handle(RegisterStudentCommand command) {
        String carne = command.carne().trim();
        if (students.existsByCarne(carne)) {
            throw new DuplicateCarneException(carne);
        }
        Student saved = students.save(new Student(null, carne, command.nombre().trim(), command.correo().trim()));
        return new RegisterStudentResult(saved.getId(), saved.getCarne(), saved.getNombre(), saved.getCorreo());
    }
}
