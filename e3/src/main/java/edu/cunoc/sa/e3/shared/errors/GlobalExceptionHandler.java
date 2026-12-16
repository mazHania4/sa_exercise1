package edu.cunoc.sa.e3.shared.errors;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Único traductor de errores de la API. Todas las respuestas de error son
 * Problem Details (RFC 9457, application/problem+json) con las extensiones
 * "code" (estable) y, en validación, "errors" (campo + mensaje).
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String TYPE_PREFIX = "urn:cunoc:problem:";

    public record FieldViolation(String field, String message) {
    }

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Recurso no encontrado", ex.getMessage(), ex.code());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, "business-rule-violation", "Regla de negocio violada",
                ex.getMessage(), ex.code());
    }

    @ExceptionHandler(InvalidInputException.class)
    public ProblemDetail handleInvalidInput(InvalidInputException ex) {
        return problem(HttpStatus.BAD_REQUEST, "invalid-input", "Entrada inválida", ex.getMessage(), ex.code());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldViolation> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldViolation(e.getField(), e.getDefaultMessage()))
                .sorted(Comparator.comparing(FieldViolation::field).thenComparing(FieldViolation::message))
                .toList();
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "validation-error", "Entrada inválida",
                "La solicitud contiene datos inválidos.", "VALIDATION_ERROR");
        pd.setProperty("errors", errors);
        return createResponseEntity(pd, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String detail = "El parámetro '" + ex.getParameterName() + "' es obligatorio.";
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "missing-parameter",
                "Parámetro obligatorio ausente", detail, "MISSING_PARAMETER");
        return createResponseEntity(pd, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "malformed-request", "Solicitud mal formada",
                "El cuerpo de la solicitud no es un JSON válido o contiene valores de tipo incorrecto.",
                "MALFORMED_REQUEST");
        return createResponseEntity(pd, headers, HttpStatus.BAD_REQUEST, request);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String detail = "El valor '" + ex.getValue() + "' no es válido para el parámetro '"
                + ex.getPropertyName() + "'.";
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "invalid-parameter", "Parámetro inválido",
                detail, "INVALID_PARAMETER");
        return createResponseEntity(pd, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Error no controlado", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Error interno",
                "Ocurrió un error inesperado.", "INTERNAL_ERROR");
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, String detail,
            String code) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create(TYPE_PREFIX + type));
        pd.setTitle(title);
        pd.setProperty("code", code);
        return pd;
    }
}
