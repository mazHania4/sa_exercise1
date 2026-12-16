package edu.cunoc.sa.execise1.courses.features.register.core;

import edu.cunoc.sa.execise1.courses.core.exception.DuplicateCourseCodeException;
import edu.cunoc.sa.execise1.courses.core.exception.InvalidCourseCapacityException;
import edu.cunoc.sa.execise1.courses.core.port.out.ICourseRepository;
import edu.cunoc.sa.execise1.courses.domain.Course;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterCourseUseCase {

    private final ICourseRepository courses;

    public RegisterCourseUseCase(ICourseRepository courses) {
        this.courses = courses;
    }

    @Transactional
    public RegisterCourseResult handle(RegisterCourseCommand command) {
        int cupo = command.cupo();
        if (cupo <= 0) {
            throw new InvalidCourseCapacityException(cupo);
        }
        String codigo = command.codigo().trim();
        if (courses.existsByCodigo(codigo)) {
            throw new DuplicateCourseCodeException(codigo);
        }
        Course saved = courses.save(new Course(null, codigo, command.nombre().trim(), cupo));
        return new RegisterCourseResult(saved.getId(), saved.getCodigo(), saved.getNombre(), saved.getCupo());
    }
}
