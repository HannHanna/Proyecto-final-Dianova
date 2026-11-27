package com.dianova.dto;

import com.dianova.domain.Materia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class MateriaDtos {

    private MateriaDtos() {
    }

    public record MateriaDto(
            Long id,
            String nombre,
            String profesor,
            String color
    ) {
        public static MateriaDto de(Materia materia) {
            if (materia == null) {
                return null;
            }
            return new MateriaDto(
                    materia.getId(),
                    materia.getNombre(),
                    materia.getProfesor(),
                    materia.getColor());
        }
    }

    public record MateriaRequest(
            @NotBlank(message = "El nombre de la materia es obligatorio")
            @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
            String nombre,

            @NotBlank(message = "El nombre del profesor es obligatorio")
            @Size(min = 3, max = 120, message = "El profesor debe tener entre 3 y 120 caracteres")
            String profesor,

            @NotBlank(message = "El color es obligatorio")
            @Pattern(regexp = "^#[0-9A-Fa-f]{6}$",
                     message = "El color debe ser hexadecimal, por ejemplo #8C5A3B")
            String color
    ) {
    }
}
