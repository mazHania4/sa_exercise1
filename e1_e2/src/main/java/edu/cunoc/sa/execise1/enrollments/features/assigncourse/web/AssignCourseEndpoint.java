package edu.cunoc.sa.execise1.enrollments.features.assigncourse.web;

import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseCommand;
import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseResult;
import edu.cunoc.sa.execise1.enrollments.features.assigncourse.core.AssignCourseUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.time.Instant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{id}/courses")
class AssignCourseEndpoint {

    private final AssignCourseUseCase useCase;
    private final WebMapper mapper;

    AssignCourseEndpoint(AssignCourseUseCase useCase, WebMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<Response> handle(@PathVariable("id") Long studentId, @Valid @RequestBody Request request) {
        AssignCourseResult result = useCase.handle(mapper.toCommand(studentId, request));
        return ResponseEntity.created(URI.create("/api/students/" + studentId + "/courses"))
                .body(mapper.toResponse(result));
    }

    record Request(
            @NotNull(message = "El identificador del curso es obligatorio")
            @Positive(message = "El identificador del curso debe ser mayor que cero")
            Long courseId) {
    }

    record Response(Long enrollmentId, Long studentId, Long courseId, Instant enrolledAt) {
    }

    @Mapper(componentModel = "spring")
    interface WebMapper {

        @Mapping(target = "studentId", source = "studentId")
        @Mapping(target = "courseId", source = "request.courseId")
        AssignCourseCommand toCommand(Long studentId, Request request);

        Response toResponse(AssignCourseResult result);
    }
}
