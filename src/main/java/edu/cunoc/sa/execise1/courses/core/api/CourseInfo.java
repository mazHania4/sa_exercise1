package edu.cunoc.sa.execise1.courses.core.api;

/** Vista de un curso que el módulo courses publica para otros módulos. */
public record CourseInfo(Long id, String codigo, String nombre, int cupo) {
}
