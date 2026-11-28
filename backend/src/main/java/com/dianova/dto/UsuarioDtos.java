package com.dianova.dto;

import com.dianova.domain.Rol;
import com.dianova.domain.Usuario;
import com.dianova.validation.ContrasenaSegura;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class UsuarioDtos {

    private UsuarioDtos() {
    }

    public record RolDto(Long id, String nombre, String descripcion) {
        public static RolDto de(Rol rol) {
            return new RolDto(rol.getId(), rol.getNombre(), rol.getDescripcion());
        }
    }

    /** Salida: nunca incluye el hash de la contrasena. */
    public record UsuarioDto(
            Long id,
            String nombreCompleto,
            String correo,
            String telefono,
            String avatarUrl,
            String rol,
            boolean activo,
            LocalDateTime creadoEn
    ) {
        public static UsuarioDto de(Usuario usuario) {
            return new UsuarioDto(
                    usuario.getId(),
                    usuario.getNombreCompleto(),
                    usuario.getCorreo(),
                    usuario.getTelefono(),
                    usuario.getAvatarUrl(),
                    usuario.getRol().getNombre(),
                    usuario.isActivo(),
                    usuario.getCreadoEn());
        }
    }

    public record UsuarioCrearRequest(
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

            @NotBlank(message = "El telefono es obligatorio")
            @Pattern(regexp = "^\\+[0-9]{10,15}$",
                     message = "El telefono debe ir en formato internacional, por ejemplo +525512345678")
            String telefono,

            @NotNull(message = "El rol es obligatorio")
            @Pattern(regexp = "ADMIN|DOCENTE|ESTUDIANTE",
                     message = "El rol debe ser ADMIN, DOCENTE o ESTUDIANTE")
            String rol
    ) {
    }

    /** La contrasena es opcional: si viene vacia, no se cambia. */
    public record UsuarioActualizarRequest(
            @NotBlank(message = "El nombre completo es obligatorio")
            @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
            String nombreCompleto,

            @NotBlank(message = "El telefono es obligatorio")
            @Pattern(regexp = "^\\+[0-9]{10,15}$",
                     message = "El telefono debe ir en formato internacional, por ejemplo +525512345678")
            String telefono,

            @NotNull(message = "El rol es obligatorio")
            @Pattern(regexp = "ADMIN|DOCENTE|ESTUDIANTE",
                     message = "El rol debe ser ADMIN, DOCENTE o ESTUDIANTE")
            String rol,

            @NotNull(message = "Indica si la cuenta queda activa")
            Boolean activo,

            @ContrasenaSegura
            String contrasenaNueva
    ) {
    }
}
