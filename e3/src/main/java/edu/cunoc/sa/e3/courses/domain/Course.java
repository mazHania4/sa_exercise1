package edu.cunoc.sa.e3.courses.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Course {

    private Long id;
    private String codigo;
    private String nombre;
    private int cupo;
    private int cupoDisponible;


}
