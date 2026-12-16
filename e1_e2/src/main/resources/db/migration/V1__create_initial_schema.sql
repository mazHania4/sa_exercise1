CREATE TABLE students (
    id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    carne  VARCHAR(20)  NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(254) NOT NULL,
    CONSTRAINT uq_students_carne UNIQUE (carne)
);

CREATE TABLE courses (
    id     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo VARCHAR(20)  NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    cupo   INTEGER      NOT NULL,
    CONSTRAINT uq_courses_codigo UNIQUE (codigo),
    CONSTRAINT ck_courses_cupo_positive CHECK (cupo > 0)
);

CREATE TABLE enrollments (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    student_id  BIGINT      NOT NULL,
    course_id   BIGINT      NOT NULL,
    enrolled_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES students (id),
    CONSTRAINT fk_enrollments_course  FOREIGN KEY (course_id)  REFERENCES courses (id),
    CONSTRAINT uq_enrollments_student_course UNIQUE (student_id, course_id)
);

CREATE INDEX idx_enrollments_course_id ON enrollments (course_id);
