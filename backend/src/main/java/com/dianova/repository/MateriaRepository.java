package com.dianova.repository;

import com.dianova.domain.Materia;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MateriaRepository extends JpaRepository<Materia, Long> {

    Optional<Materia> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Materia> findByUsuarioIdOrderByNombreAsc(Long usuarioId);

    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

    boolean existsByUsuarioIdAndNombreIgnoreCaseAndIdNot(Long usuarioId, String nombre, Long id);

    long countByUsuarioId(Long usuarioId);

    /** Listado paginado; con usuarioId nulo (solo ADMIN) devuelve todas. */
    @Query(value = """
            select m from Materia m
            join fetch m.usuario u
            where (:usuarioId is null or u.id = :usuarioId)
              and (:q is null or lower(m.nombre)   like lower(concat('%', :q, '%'))
                             or lower(m.profesor) like lower(concat('%', :q, '%')))
            """,
            countQuery = """
            select count(m) from Materia m
            join m.usuario u
            where (:usuarioId is null or u.id = :usuarioId)
              and (:q is null or lower(m.nombre)   like lower(concat('%', :q, '%'))
                             or lower(m.profesor) like lower(concat('%', :q, '%')))
            """)
    Page<Materia> buscar(@Param("usuarioId") Long usuarioId,
                         @Param("q") String q,
                         Pageable pageable);
}
