package edu.cunoc.sa.execise1.enrollments.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Enrollment{
    private Long id;
    private Long studentId;
    private Long courseId;
    private Instant enrolledAt;
}
