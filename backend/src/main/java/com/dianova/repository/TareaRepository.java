package com.dianova.repository;

import com.dianova.domain.Prioridad;
import com.dianova.domain.Tarea;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

    Optional<Tarea> findByIdAndUsuarioId(Long id, Long usuarioId);

    /**
     * Listado con filtros y paginacion REALES del lado del servidor.
     * "left join fetch" sobre materia: es opcional, asi que un inner join
     * dejaria fuera las tareas sin materia. Las etiquetas no se traen aqui
     * con fetch (seria paginar en memoria); se cargan por lotes con @BatchSize.
     */
    @Query(value = """
            select t from Tarea t
            left join fetch t.materia m
            where t.usuario.id = :usuarioId
              and (:q is null or lower(t.titulo) like lower(concat('%', :q, '%')))
              and (:materiaId is null or m.id = :materiaId)
              and (:completada is null or t.completada = :completada)
              and (:prioridad is null or t.prioridad = :prioridad)
              and (:desde is null or t.fechaEntrega >= :desde)
              and (:hasta is null or t.fechaEntrega <= :hasta)
            """,
            countQuery = """
            select count(t) from Tarea t
            left join t.materia m
            where t.usuario.id = :usuarioId
              and (:q is null or lower(t.titulo) like lower(concat('%', :q, '%')))
              and (:materiaId is null or m.id = :materiaId)
              and (:completada is null or t.completada = :completada)
              and (:prioridad is null or t.prioridad = :prioridad)
              and (:desde is null or t.fechaEntrega >= :desde)
              and (:hasta is null or t.fechaEntrega <= :hasta)
            """)
    Page<Tarea> buscar(@Param("usuarioId") Long usuarioId,
                       @Param("q") String q,
                       @Param("materiaId") Long materiaId,
                       @Param("completada") Boolean completada,
                       @Param("prioridad") Prioridad prioridad,
                       @Param("desde") LocalDateTime desde,
                       @Param("hasta") LocalDateTime hasta,
                       Pageable pageable);

    /** Tareas de un rango de fechas: es lo que dibuja el calendario. */
    @Query("""
            select t from Tarea t
            left join fetch t.materia m
            where t.usuario.id = :usuarioId
              and t.fechaEntrega >= :desde
              and t.fechaEntrega <= :hasta
            order by t.fechaEntrega asc
            """)
    List<Tarea> enRango(@Param("usuarioId") Long usuarioId,
                        @Param("desde") LocalDateTime desde,
                        @Param("hasta") LocalDateTime hasta);

    /** Proximas pendientes, para el panel de resumen. */
    @Query("""
            select t from Tarea t
            left join fetch t.materia m
            where t.usuario.id = :usuarioId
              and t.completada = false
              and t.fechaEntrega >= :desde
            order by t.fechaEntrega asc
            """)
    List<Tarea> proximasPendientes(@Param("usuarioId") Long usuarioId,
                                   @Param("desde") LocalDateTime desde,
                                   Pageable pageable);

    /** Tarea propia con su dueno y su materia ya cargados (para armar un recordatorio). */
    @Query("""
            select t from Tarea t
            join fetch t.usuario u
            left join fetch t.materia m
            where t.id = :id and u.id = :usuarioId
            """)
    Optional<Tarea> conDueno(@Param("id") Long id, @Param("usuarioId") Long usuarioId);

    /**
     * Pendientes de TODOS los usuarios activos que vencen en el rango: es lo
     * que recorre el recordatorio diario. Dueno y materia en la misma consulta.
     */
    @Query("""
            select t from Tarea t
            join fetch t.usuario u
            left join fetch t.materia m
            where t.completada = false
              and u.activo = true
              and t.fechaEntrega >= :desde
              and t.fechaEntrega <= :hasta
            order by u.id asc, t.fechaEntrega asc
            """)
    List<Tarea> pendientesDeTodosEntre(@Param("desde") LocalDateTime desde,
                                       @Param("hasta") LocalDateTime hasta);

    long countByUsuarioId(Long usuarioId);

    long countByUsuarioIdAndCompletada(Long usuarioId, boolean completada);

    long countByUsuarioIdAndCompletadaFalseAndFechaEntregaBefore(Long usuarioId, LocalDateTime momento);

    long countByUsuarioIdAndCompletadaFalseAndFechaEntregaBetween(Long usuarioId,
                                                                  LocalDateTime desde,
                                                                  LocalDateTime hasta);

    long countByUsuarioIdAndCompletadaFalseAndPrioridad(Long usuarioId, Prioridad prioridad);

    long countByMateriaId(Long materiaId);
}
