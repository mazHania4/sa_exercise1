-- El backfill calcula cupo - inscripciones existentes para datos previos.
ALTER TABLE courses ADD COLUMN cupo_disponible INTEGER;

UPDATE courses
SET cupo_disponible = cupo - (
    SELECT COUNT(*) FROM enrollments WHERE course_id = courses.id
);

ALTER TABLE courses ALTER COLUMN cupo_disponible SET NOT NULL;

ALTER TABLE courses ADD CONSTRAINT ck_courses_cupo_disponible
    CHECK (cupo_disponible >= 0 AND cupo_disponible <= cupo);

-- Índice para consultas de inscripciones por curso en rango de fechas.
CREATE INDEX idx_enrollments_course_enrolled ON enrollments (course_id, enrolled_at);
