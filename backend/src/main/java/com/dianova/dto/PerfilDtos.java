package com.dianova.dto;

import com.dianova.validation.ContrasenaSegura;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTOs del perfil del usuario autenticado (pantalla "Mi perfil" de la navbar). */
public final class PerfilDtos {

    private PerfilDtos() {
    }

    /** El correo y el rol no se cambian desde el perfil: eso lo hace el ADMIN. */
    public record PerfilRequest(
            @NotBlank(message = "El nombre completo es obligatorio")
            @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
            String nombreCompleto,

            @NotBlank(message = "El telefono es obligatorio")
            @Pattern(regexp = "^\\+[0-9]{10,15}$",
                     message = "El telefono debe ir en formato internacional, por ejemplo +525512345678")
            String telefono,

            @Size(max = 255, message = "La URL del avatar no puede pasar de 255 caracteres")
            @Pattern(regexp = "^$|^https?://\\S+$",
                     message = "El avatar debe ser una URL que empiece con http:// o https://")
            String avatarUrl
    ) {
    }

    public record CambiarContrasenaRequest(
            @NotBlank(message = "Escribe tu contrasena actual")
            String contrasenaActual,

            @NotBlank(message = "La contrasena nueva es obligatoria")
            @ContrasenaSegura
            String contrasenaNueva,

            @NotBlank(message = "Confirma la contrasena nueva")
            String confirmacion
    ) {
        /**
         * Regla entre dos campos, tambien con Bean Validation: el error sale
         * en "detalles" con campo "confirmacionCoincide".
         */
        @AssertTrue(message = "La confirmacion no coincide con la contrasena nueva")
        public boolean isConfirmacionCoincide() {
            return contrasenaNueva == null || contrasenaNueva.equals(confirmacion);
        }
    }
}
