package com.dianova.service;

import com.dianova.config.DianovaProperties;
import com.dianova.domain.Rol;
import com.dianova.domain.Usuario;
import com.dianova.dto.AuthDtos;
import com.dianova.dto.UsuarioDtos;
import com.dianova.exception.RecursoNoEncontradoException;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.RolRepository;
import com.dianova.repository.UsuarioRepository;
import com.dianova.security.Actual;
import com.dianova.security.JwtService;
import com.dianova.security.UsuarioPrincipal;
import com.dianova.service.notificacion.AvisoEvento;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/** Registro, login, logout y recuperacion de contrasena. */
@Service
public class AuthService {

    private static final String ROL_POR_DEFECTO = "ESTUDIANTE";

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager autenticador;
    private final DianovaProperties propiedades;
    private final ApplicationEventPublisher eventos;

    public AuthService(UsuarioRepository usuarios,
                       RolRepository roles,
                       PasswordEncoder encoder,
                       JwtService jwt,
                       AuthenticationManager autenticador,
                       DianovaProperties propiedades,
                       ApplicationEventPublisher eventos) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.encoder = encoder;
        this.jwt = jwt;
        this.autenticador = autenticador;
        this.propiedades = propiedades;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public AuthDtos.TokenRespuesta login(AuthDtos.LoginRequest peticion) {
        // Lanza BadCredentialsException (401) o DisabledException (401);
        // el @ControllerAdvice las convierte en JSON.
        Authentication autenticacion = autenticador.authenticate(
                new UsernamePasswordAuthenticationToken(
                        peticion.correo().trim().toLowerCase(), peticion.contrasena()));

        UsuarioPrincipal principal = (UsuarioPrincipal) autenticacion.getPrincipal();
        Usuario usuario = usuarios.findWithRolById(principal.getId())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", principal.getId()));

        return AuthDtos.TokenRespuesta.de(
                jwt.emitir(principal),
                jwt.getExpiracionMinutos(),
                UsuarioDtos.UsuarioDto.de(usuario));
    }

    @Transactional
    public AuthDtos.TokenRespuesta registro(AuthDtos.RegistroRequest peticion) {
        String correo = peticion.correo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new ReglaNegocioException("correo", "Ese correo ya esta registrado");
        }

        Rol rol = roles.findByNombre(ROL_POR_DEFECTO)
                .orElseThrow(() -> new ReglaNegocioException(
                        "No existe el rol " + ROL_POR_DEFECTO + ": revisa que Flyway haya corrido"));

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(peticion.nombreCompleto().trim());
        usuario.setCorreo(correo);
        usuario.setContrasenaHash(encoder.encode(peticion.contrasena()));
        usuario.setTelefono(Consultas.limpiar(peticion.telefono()));
        usuario.setRol(rol);
        usuario.setActivo(true);

        Usuario guardado = usuarios.save(usuario);
        // Correo + WhatsApp de bienvenida, despues del commit y en otro hilo.
        eventos.publishEvent(AvisoEvento.bienvenida(guardado.getId()));

        return AuthDtos.TokenRespuesta.de(
                jwt.emitir(UsuarioPrincipal.de(guardado)),
                jwt.getExpiracionMinutos(),
                UsuarioDtos.UsuarioDto.de(guardado));
    }

    /** Incrementa token_version: todos los JWT emitidos hasta ahora quedan invalidos. */
    @Transactional
    public AuthDtos.MensajeRespuesta logout() {
        Usuario usuario = usuarios.findById(Actual.id())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", Actual.id()));
        usuario.revocarSesiones();
        usuarios.save(usuario);
        return new AuthDtos.MensajeRespuesta("Sesion cerrada: el token ya no es valido");
    }

    @Transactional(readOnly = true)
    public UsuarioDtos.UsuarioDto yo() {
        Usuario usuario = usuarios.findWithRolById(Actual.id())
                .orElseThrow(() -> RecursoNoEncontradoException.de("Usuario", Actual.id()));
        return UsuarioDtos.UsuarioDto.de(usuario);
    }

    /**
     * Genera un token de recuperacion. Responde lo mismo exista o no el
     * correo, para no revelar que cuentas estan registradas.
     */
    @Transactional
    public AuthDtos.RecuperarRespuesta recuperar(AuthDtos.RecuperarRequest peticion) {
        String mensaje = "Si el correo esta registrado, enviaremos las instrucciones para restablecer la contrasena";
        String correo = peticion.correo().trim().toLowerCase();

        var encontrado = usuarios.findByCorreo(correo).filter(Usuario::isActivo);
        if (encontrado.isEmpty()) {
            return new AuthDtos.RecuperarRespuesta(mensaje, null);
        }

        Usuario usuario = encontrado.get();
        String token = UUID.randomUUID().toString();
        usuario.setResetToken(token);
        usuario.setResetTokenExpira(
                LocalDateTime.now().plusMinutes(propiedades.getAuth().getMinutosTokenRecuperacion()));
        usuarios.save(usuario);

        // El enlace sale por correo (JavaMailSender -> Postfix) y un SMS avisa
        // de la solicitud. Solo en desarrollo, con la bandera activada, el
        // token tambien viaja en la respuesta.
        eventos.publishEvent(AvisoEvento.recuperacion(usuario.getId(), token));
        String tokenDemo = propiedades.getAuth().isExponerTokenRecuperacion() ? token : null;
        return new AuthDtos.RecuperarRespuesta(mensaje, tokenDemo);
    }

    @Transactional
    public AuthDtos.MensajeRespuesta restablecer(AuthDtos.RestablecerRequest peticion) {
        Usuario usuario = usuarios.findByResetToken(peticion.token().trim())
                .orElseThrow(() -> new ReglaNegocioException("token", "El token de recuperacion no es valido"));

        if (usuario.getResetTokenExpira() == null
                || usuario.getResetTokenExpira().isBefore(LocalDateTime.now())) {
            usuario.limpiarTokenRecuperacion();
            usuarios.save(usuario);
            throw new ReglaNegocioException("token", "El token de recuperacion ya vencio: solicita uno nuevo");
        }

        usuario.setContrasenaHash(encoder.encode(peticion.contrasena()));
        usuario.limpiarTokenRecuperacion();
        // Cambiar la contrasena cierra las sesiones abiertas.
        usuario.revocarSesiones();
        usuarios.save(usuario);
        eventos.publishEvent(AvisoEvento.contrasenaCambiada(usuario.getId()));

        return new AuthDtos.MensajeRespuesta("Contrasena actualizada: inicia sesion de nuevo");
    }
}
