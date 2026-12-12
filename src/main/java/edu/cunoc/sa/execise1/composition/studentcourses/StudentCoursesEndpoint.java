package edu.cunoc.sa.execise1.composition.studentcourses;

import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{id}/courses")
class StudentCoursesEndpoint {

    private final StudentCoursesComposition composition;
    private final WebMapper mapper;

    StudentCoursesEndpoint(StudentCoursesComposition composition, WebMapper mapper) {
        this.composition = composition;
        this.mapper = mapper;
    }

    @GetMapping
    Response handle(@PathVariable("id") Long studentId) {
        return mapper.toResponse(composition.handle(new StudentCoursesQuery(studentId)));
    }

    record Response(Long studentId, List<CourseItem> courses) {
    }

    record CourseItem(Long id, String codigo, String nombre, int cupo) {
    }

    @Mapper(componentModel = "spring")
    interface WebMapper {

        Response toResponse(StudentCoursesResult result);

        CourseItem toItem(StudentCoursesResult.CourseItem item);
    }
}
