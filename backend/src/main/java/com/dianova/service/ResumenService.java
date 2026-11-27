package com.dianova.service;

import com.dianova.domain.Prioridad;
import com.dianova.dto.ResumenDto;
import com.dianova.dto.TareaDtos;
import com.dianova.repository.MateriaRepository;
import com.dianova.repository.TareaRepository;
import com.dianova.security.Actual;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Datos del panel de resumen, todos contados en la base de datos. */
@Service
public class ResumenService {

    private static final int PROXIMAS_A_MOSTRAR = 5;

    private final TareaRepository tareas;
    private final MateriaRepository materias;

    public ResumenService(TareaRepository tareas, MateriaRepository materias) {
        this.tareas = tareas;
        this.materias = materias;
    }

    @Transactional(readOnly = true)
    public ResumenDto resumen() {
        Long usuarioId = Actual.id();
        LocalDateTime ahora = LocalDateTime.now();

        long totalMaterias = materias.countByUsuarioId(usuarioId);
        long totalTareas = tareas.countByUsuarioId(usuarioId);
        long completadas = tareas.countByUsuarioIdAndCompletada(usuarioId, true);
        long pendientes = totalTareas - completadas;
        long vencidas = tareas.countByUsuarioIdAndCompletadaFalseAndFechaEntregaBefore(usuarioId, ahora);
        long proximos7 = tareas.countByUsuarioIdAndCompletadaFalseAndFechaEntregaBetween(
                usuarioId, ahora, ahora.plusDays(7));

        long alta = tareas.countByUsuarioIdAndCompletadaFalseAndPrioridad(usuarioId, Prioridad.ALTA);
        long media = tareas.countByUsuarioIdAndCompletadaFalseAndPrioridad(usuarioId, Prioridad.MEDIA);
        long baja = tareas.countByUsuarioIdAndCompletadaFalseAndPrioridad(usuarioId, Prioridad.BAJA);

        int porcentaje = totalTareas == 0
                ? 0
                : (int) Math.round((completadas * 100.0) / totalTareas);

        List<TareaDtos.TareaDto> proximas = tareas
                .proximasPendientes(usuarioId, ahora, PageRequest.of(0, PROXIMAS_A_MOSTRAR))
                .stream()
                .map(TareaDtos.TareaDto::de)
                .toList();

        return new ResumenDto(totalMaterias, totalTareas, pendientes, completadas,
                vencidas, proximos7, alta, media, baja, porcentaje, proximas);
    }
}
