package edu.cunoc.sa.e3.composition.coursestudents;

import java.time.Instant;
import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses/{code}/students")
class CourseStudentsEndpoint {

    private final CourseStudentsComposition composition;
    private final WebMapper mapper;

    CourseStudentsEndpoint(CourseStudentsComposition composition, WebMapper mapper) {
        this.composition = composition;
        this.mapper = mapper;
    }

    @GetMapping
    Response handle(
            @PathVariable("code") String courseCode,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        return mapper.toResponse(composition.handle(new CourseStudentsQuery(courseCode, from, to)));
    }

    record Response(String courseCode, String courseName, Instant from, Instant to,
            List<StudentItem> students) {
    }

    record StudentItem(Long studentId, String carne, String nombre, String correo, Instant enrolledAt) {
    }

    @Mapper(componentModel = "spring")
    interface WebMapper {

        Response toResponse(CourseStudentsResult result);

        StudentItem toItem(CourseStudentsResult.StudentItem item);
    }
}
