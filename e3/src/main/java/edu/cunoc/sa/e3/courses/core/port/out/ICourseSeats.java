package edu.cunoc.sa.e3.courses.core.port.out;

/** Puerto de salida para la reserva atómica de cupo en un curso. */
public interface ICourseSeats {

    enum Result { RESERVED, COURSE_FULL, COURSE_NOT_FOUND }

    /**
     * Intenta decrementar {@code cupo_disponible} en 1 de forma atómica.
     * No declara transacción propia; el llamador es responsable de la transacción.
     */
    Result tryReserve(Long courseId);
}
