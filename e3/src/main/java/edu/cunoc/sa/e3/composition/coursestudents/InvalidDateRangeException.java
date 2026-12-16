package edu.cunoc.sa.e3.composition.coursestudents;

import edu.cunoc.sa.e3.shared.errors.InvalidInputException;

class InvalidDateRangeException extends InvalidInputException {

    InvalidDateRangeException() {
        super("INVALID_DATE_RANGE", "El parámetro 'from' debe ser anterior a 'to'.");
    }
}
