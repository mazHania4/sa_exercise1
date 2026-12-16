package edu.cunoc.sa.e3.students.core;

import edu.cunoc.sa.e3.students.core.api.IStudentLookup;
import edu.cunoc.sa.e3.students.core.api.StudentInfo;
import edu.cunoc.sa.e3.students.core.port.out.IStudentRepository;
import java.util.Collection;
import java.util.List;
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

    @Override
    public List<StudentInfo> findAllByIds(Collection<Long> ids) {
        return repository.findAllByIds(ids).stream()
                .map(s -> new StudentInfo(s.getId(), s.getCarne(), s.getNombre(), s.getCorreo()))
                .toList();
    }
}
