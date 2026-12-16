package edu.cunoc.sa.execise1.students.features.register.web;

import edu.cunoc.sa.execise1.students.features.register.core.RegisterStudentCommand;
import edu.cunoc.sa.execise1.students.features.register.core.RegisterStudentResult;
import edu.cunoc.sa.execise1.students.features.register.core.RegisterStudentUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.mapstruct.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
class RegisterStudentEndpoint {

    private final RegisterStudentUseCase useCase;
    private final WebMapper mapper;

    RegisterStudentEndpoint(RegisterStudentUseCase useCase, WebMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @PostMapping
    ResponseEntity<Response> handle(@Valid @RequestBody Request request) {
        RegisterStudentResult result = useCase.handle(mapper.toCommand(request));
        Response response = mapper.toResponse(result);
        return ResponseEntity.created(URI.create("/api/students/" + response.id())).body(response);
    }

    record Request(
            @NotBlank(message = "El carné es obligatorio")
            @Size(max = 20, message = "El carné no puede exceder 20 caracteres")
            String carne,

            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
            String nombre,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato válido")
            @Size(max = 254, message = "El correo no puede exceder 254 caracteres")
            String correo) {
    }

    record Response(Long id, String carne, String nombre, String correo) {
    }

    @Mapper(componentModel = "spring")
    interface WebMapper {

        RegisterStudentCommand toCommand(Request request);

        Response toResponse(RegisterStudentResult result);
    }
}
