package com.dianova.repository;

import com.dianova.domain.CanalNotificacion;
import com.dianova.domain.EstadoNotificacion;
import com.dianova.domain.Notificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    /**
     * Bitacora paginada con filtros en el servidor. El usuario se trae con
     * "join fetch" para que armar los DTOs no dispare una consulta por fila.
     */
    @Query(value = """
            select n from Notificacion n
            join fetch n.usuario u
            where (:usuarioId is null or u.id = :usuarioId)
              and (:canal is null or n.canal = :canal)
              and (:estado is null or n.estado = :estado)
              and (:q is null or lower(n.destino) like lower(concat('%', :q, '%'))
                             or lower(n.asunto)  like lower(concat('%', :q, '%')))
            """,
            countQuery = """
            select count(n) from Notificacion n
            join n.usuario u
            where (:usuarioId is null or u.id = :usuarioId)
              and (:canal is null or n.canal = :canal)
              and (:estado is null or n.estado = :estado)
              and (:q is null or lower(n.destino) like lower(concat('%', :q, '%'))
                             or lower(n.asunto)  like lower(concat('%', :q, '%')))
            """)
    Page<Notificacion> buscar(@Param("usuarioId") Long usuarioId,
                              @Param("canal") CanalNotificacion canal,
                              @Param("estado") EstadoNotificacion estado,
                              @Param("q") String q,
                              Pageable pageable);
}
