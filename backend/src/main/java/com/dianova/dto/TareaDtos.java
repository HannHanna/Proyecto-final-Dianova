package com.dianova.dto;

import com.dianova.domain.Etiqueta;
import com.dianova.domain.Prioridad;
import com.dianova.domain.Tarea;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public final class TareaDtos {

    private TareaDtos() {
    }

    public record EtiquetaDto(Long id, String nombre, String color) {
        public static EtiquetaDto de(Etiqueta etiqueta) {
            return new EtiquetaDto(etiqueta.getId(), etiqueta.getNombre(), etiqueta.getColor());
        }
    }

    public record TareaDto(
            Long id,
            String titulo,
            String descripcion,
            LocalDateTime fechaEntrega,
            Prioridad prioridad,
            boolean completada,
            boolean vencida,
            MateriaDtos.MateriaDto materia,
            List<EtiquetaDto> etiquetas
    ) {
        public static TareaDto de(Tarea tarea) {
            boolean vencida = !tarea.isCompletada()
                    && tarea.getFechaEntrega().isBefore(LocalDateTime.now());
            return new TareaDto(
                    tarea.getId(),
                    tarea.getTitulo(),
                    tarea.getDescripcion(),
                    tarea.getFechaEntrega(),
                    tarea.getPrioridad(),
                    tarea.isCompletada(),
                    vencida,
                    MateriaDtos.MateriaDto.de(tarea.getMateria()),
                    tarea.getEtiquetas().stream()
                            .map(EtiquetaDto::de)
                            .sorted((a, b) -> a.nombre().compareToIgnoreCase(b.nombre()))
                            .toList());
        }
    }

    public record TareaRequest(
            @NotBlank(message = "El titulo es obligatorio")
            @Size(min = 3, max = 150, message = "El titulo debe tener entre 3 y 150 caracteres")
            String titulo,

            @Size(max = 1000, message = "La descripcion no puede pasar de 1000 caracteres")
            String descripcion,

            @NotNull(message = "La fecha de entrega es obligatoria")
            LocalDateTime fechaEntrega,

            @NotNull(message = "La prioridad es obligatoria")
            @Pattern(regexp = "BAJA|MEDIA|ALTA", message = "La prioridad debe ser BAJA, MEDIA o ALTA")
            String prioridad,

            Long materiaId,

            Set<Long> etiquetaIds
    ) {
    }

    public record CompletadaRequest(
            @NotNull(message = "Indica si la tarea queda completada")
            Boolean completada
    ) {
    }

    /** Un dia del calendario con las tareas que vencen en el. */
    public record DiaCalendarioDto(
            LocalDate dia,
            int total,
            List<TareaDto> tareas
    ) {
    }
}
