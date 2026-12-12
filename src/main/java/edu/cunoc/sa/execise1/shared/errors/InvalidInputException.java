package edu.cunoc.sa.execise1.shared.errors;

/**
 * Base de las excepciones de aplicación de tipo InvalidInput. No conoce HTTP:
 * {@link GlobalExceptionHandler} traduce el tipo a un código de estado.
 */
public abstract class InvalidInputException extends RuntimeException {

    private final String code;

    protected InvalidInputException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Código estable, legible por máquinas, que se publica en el campo "code" del error. */
    public String code() {
        return code;
    }
}
