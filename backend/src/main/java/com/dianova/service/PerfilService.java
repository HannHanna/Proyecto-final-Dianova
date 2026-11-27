package com.dianova.service;

import com.dianova.domain.Usuario;
import com.dianova.dto.AuthDtos;
import com.dianova.dto.PerfilDtos;
import com.dianova.dto.UsuarioDtos;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.UsuarioRepository;
import com.dianova.security.Actual;
import com.dianova.security.JwtService;
import com.dianova.security.UsuarioPrincipal;
import com.dianova.service.notificacion.AvisoEvento;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Datos propios del usuario autenticado. Cualquier rol puede usarlo. */
@Service
public class PerfilService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final ApplicationEventPublisher eventos;

    public PerfilService(UsuarioRepository usuarios, PasswordEncoder encoder,
                         JwtService jwt, ApplicationEventPublisher eventos) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public UsuarioDtos.UsuarioDto obtener() {
        return UsuarioDtos.UsuarioDto.de(propio());
    }

    @Transactional
    public UsuarioDtos.UsuarioDto actualizar(PerfilDtos.PerfilRequest peticion) {
        Usuario usuario = propio();
        usuario.setNombreCompleto(peticion.nombreCompleto().trim());
        usuario.setTelefono(Consultas.limpiar(peticion.telefono()));
        usuario.setAvatarUrl(Consultas.limpiar(peticion.avatarUrl()));
        return UsuarioDtos.UsuarioDto.de(usuarios.save(usuario));
    }

    /**
     * Cambia la contrasena conociendo la actual. Revoca todos los tokens
     * anteriores (otros dispositivos quedan fuera) y devuelve uno nuevo para
     * que esta sesion siga abierta. Avisa por SMS/correo del cambio.
     */
    @Transactional
    public AuthDtos.TokenRespuesta cambiarContrasena(PerfilDtos.CambiarContrasenaRequest peticion) {
        Usuario usuario = propio();

        if (!encoder.matches(peticion.contrasenaActual(), usuario.getContrasenaHash())) {
            throw new ReglaNegocioException("contrasenaActual", "La contrasena actual no es correcta");
        }
        if (encoder.matches(peticion.contrasenaNueva(), usuario.getContrasenaHash())) {
            throw new ReglaNegocioException("contrasenaNueva", "La contrasena nueva debe ser distinta a la actual");
        }

        usuario.setContrasenaHash(encoder.encode(peticion.contrasenaNueva()));
        usuario.revocarSesiones();
        Usuario guardado = usuarios.save(usuario);

        eventos.publishEvent(AvisoEvento.contrasenaCambiada(guardado.getId()));

        return AuthDtos.TokenRespuesta.de(
                jwt.emitir(UsuarioPrincipal.de(guardado)),
                jwt.getExpiracionMinutos(),
                UsuarioDtos.UsuarioDto.de(guardado));
    }

    private Usuario propio() {
        Long id = Actual.id();
        return usuarios.findWithRolById(id)
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", id));
    }
}
