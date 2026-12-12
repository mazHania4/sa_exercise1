package edu.cunoc.sa.execise1.students.core.api;

/** Contrato que el módulo students publica para otros módulos. */
public interface IStudentLookup {

    boolean existsById(Long studentId);
}
