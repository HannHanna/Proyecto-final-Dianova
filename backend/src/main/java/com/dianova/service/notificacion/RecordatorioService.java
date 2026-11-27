package com.dianova.service.notificacion;

import com.dianova.config.DianovaProperties;
import com.dianova.domain.CanalNotificacion;
import com.dianova.domain.EstadoNotificacion;
import com.dianova.domain.MotivoNotificacion;
import com.dianova.domain.Notificacion;
import com.dianova.domain.Tarea;
import com.dianova.domain.Usuario;
import com.dianova.dto.NotificacionDtos;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.exception.ServicioExternoException;
import com.dianova.repository.TareaRepository;
import com.dianova.security.Actual;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Recordatorios de entrega, por dos vias:
 *  1. Manual: el usuario pulsa "Recordarme" en una tarea y elige canal.
 *  2. Automatica: cada manana, un resumen por WhatsApp (o correo si no hay
 *     telefono) de lo que vence en las proximas 24 h.
 *
 * Sin @Transactional a proposito: el registro de la notificacion debe quedar
 * guardado aunque despues se responda con error porque el envio fallo.
 */
@Service
public class RecordatorioService {

    private static final Logger log = LoggerFactory.getLogger(RecordatorioService.class);

    private final TareaRepository tareas;
    private final NotificacionService notificaciones;
    private final DianovaProperties propiedades;

    public RecordatorioService(TareaRepository tareas, NotificacionService notificaciones,
                               DianovaProperties propiedades) {
        this.tareas = tareas;
        this.notificaciones = notificaciones;
        this.propiedades = propiedades;
    }

    public NotificacionDtos.NotificacionDto recordar(Long tareaId, String canalTexto) {
        Tarea tarea = tareas.conDueno(tareaId, Actual.id())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Tarea", tareaId));
        if (tarea.isCompletada()) {
            throw new ReglaNegocioException("tarea", "La tarea ya esta completada: no hace falta recordarla");
        }

        CanalNotificacion canal = CanalNotificacion.valueOf(canalTexto);
        Notificacion enviada = notificaciones.enviar(
                tarea.getUsuario(), canal, MotivoNotificacion.RECORDATORIO, Plantillas.recordatorio(tarea));

        if (enviada.getEstado() == EstadoNotificacion.FALLIDO) {
            throw new ServicioExternoException(
                    "No se pudo enviar el recordatorio por " + canal + ": " + enviada.getDetalle());
        }
        return NotificacionDtos.NotificacionDto.de(enviada);
    }

    /** Todos los dias a las 8:00 (hora del centro de Mexico). */
    @Scheduled(cron = "${dianova.notificaciones.recordatorios.cron:0 0 8 * * *}", zone = "America/Mexico_City")
    public void recordatorioDiario() {
        if (!propiedades.getNotificaciones().getRecordatorios().isHabilitado()) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        List<Tarea> pendientes = tareas.pendientesDeTodosEntre(ahora, ahora.plusHours(24));

        Map<Long, List<Tarea>> porUsuario = new LinkedHashMap<>();
        Map<Long, Usuario> duenos = new LinkedHashMap<>();
        for (Tarea t : pendientes) {
            porUsuario.computeIfAbsent(t.getUsuario().getId(), id -> new java.util.ArrayList<>()).add(t);
            duenos.putIfAbsent(t.getUsuario().getId(), t.getUsuario());
        }

        porUsuario.forEach((id, lista) -> {
            Usuario usuario = duenos.get(id);
            CanalNotificacion canal = usuario.getTelefono() != null
                    ? CanalNotificacion.WHATSAPP : CanalNotificacion.CORREO;
            notificaciones.enviarSiSePuede(usuario, canal, MotivoNotificacion.RECORDATORIO,
                    Plantillas.resumenDiario(usuario, lista));
        });
        log.info("Recordatorio diario: {} tareas de {} usuarios", pendientes.size(), porUsuario.size());
    }
}
