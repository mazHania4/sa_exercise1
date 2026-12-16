package edu.cunoc.sa.execise1.students.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StudentJpaRepository extends JpaRepository<StudentJpaEntity, Long> {

    @Query(value = "SELECT EXISTS (SELECT 1 FROM students WHERE carne = :carne)", nativeQuery = true)
    boolean existsByCarne(@Param("carne") String carne);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM students WHERE id = :id)", nativeQuery = true)
    boolean existsByStudentId(@Param("id") Long id);
}
