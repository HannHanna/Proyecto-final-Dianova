package com.dianova.repository;

import com.dianova.domain.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** El rol se trae en la misma consulta: lo necesita Spring Security. */
    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByCorreo(String correo);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByResetToken(String resetToken);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findByTelefono(String telefono);

    Optional<Usuario> findByTokenVerificacion(String tokenVerificacion);

    boolean existsByCorreo(String correo);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdNot(String telefono, Long id);

    @EntityGraph(attributePaths = "rol")
    Optional<Usuario> findWithRolById(Long id);

    /**
     * Listado con filtros y paginacion resueltos en el servidor.
     * El "join fetch" del rol evita el problema N+1 al armar los DTOs.
     */
    @Query(value = """
            select u from Usuario u
            join fetch u.rol r
            where (:q is null or lower(u.nombreCompleto) like lower(concat('%', :q, '%'))
                             or lower(u.correo)          like lower(concat('%', :q, '%')))
              and (:rolNombre is null or r.nombre = :rolNombre)
              and (:activo is null or u.activo = :activo)
            """,
            countQuery = """
            select count(u) from Usuario u
            join u.rol r
            where (:q is null or lower(u.nombreCompleto) like lower(concat('%', :q, '%'))
                             or lower(u.correo)          like lower(concat('%', :q, '%')))
              and (:rolNombre is null or r.nombre = :rolNombre)
              and (:activo is null or u.activo = :activo)
            """)
    Page<Usuario> buscar(@Param("q") String q,
                         @Param("rolNombre") String rolNombre,
                         @Param("activo") Boolean activo,
                         Pageable pageable);
}
