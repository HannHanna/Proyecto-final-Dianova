package com.dianova.dto;

import com.dianova.validation.ContrasenaSegura;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** DTOs de autenticacion. Toda la validacion es con Bean Validation. */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            @Size(max = 150, message = "El correo no puede pasar de 150 caracteres")
            String correo,

            @NotBlank(message = "La contrasena es obligatoria")
            String contrasena
    ) {
    }

    public record RegistroRequest(
            @NotBlank(message = "El nombre completo es obligatorio")
            @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
            String nombreCompleto,

            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            @Size(max = 150, message = "El correo no puede pasar de 150 caracteres")
            String correo,

            @NotBlank(message = "La contrasena es obligatoria")
            @ContrasenaSegura
            String contrasena,

            @Pattern(regexp = "^$|^\\+[0-9]{10,15}$",
                     message = "El telefono debe ir en formato internacional, por ejemplo +525512345678")
            String telefono
    ) {
    }

    public record TokenRespuesta(
            String token,
            String tipo,
            long expiraEnMinutos,
            UsuarioDtos.UsuarioDto usuario
    ) {
        public static TokenRespuesta de(String token, long minutos, UsuarioDtos.UsuarioDto usuario) {
            return new TokenRespuesta(token, "Bearer", minutos, usuario);
        }
    }

    public record RecuperarRequest(
            @NotBlank(message = "El correo es obligatorio")
            @Email(message = "El correo no tiene un formato valido")
            String correo
    ) {
    }

    /**
     * Mientras no exista el servidor de correo, el token de recuperacion se
     * devuelve aqui si dianova.auth.exponer-token-recuperacion=true.
     * Con Postfix configurado esa bandera pasa a false y el campo sale null.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record RecuperarRespuesta(
            String mensaje,
            String tokenDemo
    ) {
    }

    public record RestablecerRequest(
            @NotBlank(message = "El token es obligatorio")
            @Size(max = 36, message = "Token invalido")
            String token,

            @NotBlank(message = "La contrasena es obligatoria")
            @ContrasenaSegura
            String contrasena
    ) {
    }

    public record MensajeRespuesta(String mensaje) {
    }
}
