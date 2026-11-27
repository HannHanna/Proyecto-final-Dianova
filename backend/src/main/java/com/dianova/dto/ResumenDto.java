package com.dianova.dto;

import java.util.List;

/** Datos de la pantalla de resumen. */
public record ResumenDto(
        long totalMaterias,
        long totalTareas,
        long pendientes,
        long completadas,
        long vencidas,
        long proximos7Dias,
        long pendientesAlta,
        long pendientesMedia,
        long pendientesBaja,
        int porcentajeAvance,
        List<TareaDtos.TareaDto> proximasTareas
) {
}
