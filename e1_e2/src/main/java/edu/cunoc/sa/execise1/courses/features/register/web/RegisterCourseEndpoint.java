package edu.cunoc.sa.execise1.courses.features.register.web;

import edu.cunoc.sa.execise1.courses.features.register.core.RegisterCourseCommand;
import edu.cunoc.sa.execise1.courses.features.register.core.RegisterCourseResult;
import edu.cunoc.sa.execise1.courses.features.register.core.RegisterCourseUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.mapstruct.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
class RegisterCourseEndpoint {

    private final RegisterCourseUseCase useCase;
    private final WebMapper mapper;

    RegisterCourseEndpoint(RegisterCourseUseCase useCase, WebMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<Response> handle(@Valid @RequestBody Request request) {
        RegisterCourseResult result = useCase.handle(mapper.toCommand(request));
        Response response = mapper.toResponse(result);
        return ResponseEntity.created(URI.create("/api/courses/" + response.id())).body(response);
    }

    record Request(
            @NotBlank(message = "El código es obligatorio")
            @Size(max = 20, message = "El código no puede exceder 20 caracteres")
            String codigo,

            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
            String nombre,

            @NotNull(message = "El cupo es obligatorio")
            @Positive(message = "El cupo debe ser mayor que cero")
            @Max(value = 100000, message = "El cupo no puede exceder 100000")
            Integer cupo) {
    }

    record Response(Long id, String codigo, String nombre, int cupo) {
    }

    @Mapper(componentModel = "spring")
    interface WebMapper {

        RegisterCourseCommand toCommand(Request request);

        Response toResponse(RegisterCourseResult result);
    }
}
