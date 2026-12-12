package edu.cunoc.sa.execise1.shared.errors;

/**
 * Base de las excepciones de aplicación de tipo NotFound. No conoce HTTP:
 * {@link GlobalExceptionHandler} traduce el tipo a un código de estado.
 */
public abstract class NotFoundException extends RuntimeException {

    private final String code;

    protected NotFoundException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Código estable, legible por máquinas, que se publica en el campo "code" del error. */
    public String code() {
        return code;
    }
}
