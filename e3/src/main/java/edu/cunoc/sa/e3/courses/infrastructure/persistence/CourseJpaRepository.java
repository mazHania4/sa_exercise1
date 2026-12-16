package edu.cunoc.sa.e3.courses.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface CourseJpaRepository extends JpaRepository<CourseJpaEntity, Long> {

    boolean existsByCodigo(@Param("codigo") String codigo);

    @Query(value = "SELECT * FROM courses WHERE codigo = :codigo", nativeQuery = true)
    Optional<CourseJpaEntity> findByCodigo(@Param("codigo") String codigo);

    @Query(value = "SELECT * FROM courses WHERE id IN (:ids) ORDER BY codigo", nativeQuery = true)
    List<CourseJpaEntity> findAllByIds(@Param("ids") Collection<Long> ids);

    @Modifying
    @Query(value = "UPDATE courses SET cupo_disponible = cupo_disponible - 1 WHERE id = :id AND cupo_disponible > 0", nativeQuery = true)
    int decrementCupoIfAvailable(@Param("id") Long id);
}
