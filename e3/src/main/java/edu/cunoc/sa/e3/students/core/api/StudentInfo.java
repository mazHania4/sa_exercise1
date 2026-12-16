package edu.cunoc.sa.e3.students.core.api;

/** Vista de un estudiante que el módulo students publica para composiciones. */
public record StudentInfo(Long id, String carne, String nombre, String correo) {
}
