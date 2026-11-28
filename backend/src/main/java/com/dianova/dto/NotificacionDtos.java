package com.dianova.dto;

import com.dianova.domain.CanalNotificacion;
import com.dianova.domain.EstadoNotificacion;
import com.dianova.domain.MotivoNotificacion;
import com.dianova.domain.Notificacion;

import java.time.LocalDateTime;

public final class NotificacionDtos {

    private NotificacionDtos() {
    }

    public record NotificacionDto(
            Long id,
            Long usuarioId,
            String usuarioNombre,
            CanalNotificacion canal,
            MotivoNotificacion motivo,
            String destino,
            String asunto,
            EstadoNotificacion estado,
            String detalle,
            LocalDateTime creadoEn
    ) {
        public static NotificacionDto de(Notificacion n) {
            return new NotificacionDto(
                    n.getId(),
                    n.getUsuario().getId(),
                    n.getUsuario().getNombreCompleto(),
                    n.getCanal(),
                    n.getMotivo(),
                    n.getDestino(),
                    n.getAsunto(),
                    n.getEstado(),
                    n.getDetalle(),
                    n.getCreadoEn());
        }
    }
}
