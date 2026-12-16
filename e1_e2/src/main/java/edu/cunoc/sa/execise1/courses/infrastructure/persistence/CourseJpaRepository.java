package edu.cunoc.sa.execise1.courses.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface CourseJpaRepository extends JpaRepository<CourseJpaEntity, Long> {

    boolean existsByCodigo(@Param("codigo") String codigo);

    @Query(value = "SELECT * FROM courses WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<CourseJpaEntity> findByIdForUpdate(@Param("id") Long id);

    @Query(value = "SELECT * FROM courses WHERE id IN (:ids) ORDER BY codigo", nativeQuery = true)
    List<CourseJpaEntity> findAllByIds(@Param("ids") Collection<Long> ids);
}
