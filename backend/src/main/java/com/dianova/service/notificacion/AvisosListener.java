package com.dianova.service.notificacion;

import com.dianova.config.DianovaProperties;
import com.dianova.domain.CanalNotificacion;
import com.dianova.domain.MotivoNotificacion;
import com.dianova.domain.Usuario;
import com.dianova.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Traduce cada accion del sistema en sus avisos:
 *   registro              -> correo con el enlace para verificar la cuenta
 *   contrasena olvidada   -> SMS con el enlace para restablecerla
 *
 * AFTER_COMMIT: si la transaccion se revierte no se avisa de algo que no paso.
 * @Async: el usuario recibe la respuesta HTTP sin esperar a los proveedores.
 */
@Component
public class AvisosListener {

    private static final Logger log = LoggerFactory.getLogger(AvisosListener.class);

    private final UsuarioRepository usuarios;
    private final NotificacionService notificaciones;
    private final DianovaProperties propiedades;

    public AvisosListener(UsuarioRepository usuarios, NotificacionService notificaciones,
                          DianovaProperties propiedades) {
        this.usuarios = usuarios;
        this.notificaciones = notificaciones;
        this.propiedades = propiedades;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alOcurrir(AvisoEvento evento) {
        Usuario usuario = usuarios.findWithRolById(evento.usuarioId()).orElse(null);
        if (usuario == null) {
            log.warn("Aviso {} para un usuario que ya no existe: {}", evento.motivo(), evento.usuarioId());
            return;
        }
        MotivoNotificacion motivo = evento.motivo();
        switch (motivo) {
            case BIENVENIDA -> notificaciones.enviarSiSePuede(
                    usuario, CanalNotificacion.CORREO, motivo,
                    Plantillas.bienvenida(usuario, enlace("/verificar", evento.token())));
            case RECUPERACION -> {
                long minutos = propiedades.getAuth().getMinutosTokenRecuperacion();
                notificaciones.enviarSiSePuede(
                        usuario, CanalNotificacion.SMS, motivo,
                        Plantillas.recuperacionSms(enlace("/restablecer", evento.token()), minutos));
            }
        }
    }

    /** Enlace a una pagina del frontend con el token: https://<dominio>/verificar?token=... */
    private String enlace(String ruta, String token) {
        return UriComponentsBuilder
                .fromUriString(propiedades.getNotificaciones().getFrontendUrl())
                .path(ruta)
                .queryParam("token", token)
                .toUriString();
    }
}
