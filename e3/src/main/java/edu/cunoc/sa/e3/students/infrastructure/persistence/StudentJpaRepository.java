package edu.cunoc.sa.e3.students.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface StudentJpaRepository extends JpaRepository<StudentJpaEntity, Long> {

    @Query(value = "SELECT EXISTS (SELECT 1 FROM students WHERE carne = :carne)", nativeQuery = true)
    boolean existsByCarne(@Param("carne") String carne);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM students WHERE id = :id)", nativeQuery = true)
    boolean existsByStudentId(@Param("id") Long id);

    @Query(value = "SELECT * FROM students WHERE id IN (:ids)", nativeQuery = true)
    List<StudentJpaEntity> findAllByStudentIds(@Param("ids") Collection<Long> ids);
}
