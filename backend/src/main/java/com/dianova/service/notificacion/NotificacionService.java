package com.dianova.service.notificacion;

import com.dianova.domain.CanalNotificacion;
import com.dianova.domain.EstadoNotificacion;
import com.dianova.domain.MotivoNotificacion;
import com.dianova.domain.Notificacion;
import com.dianova.domain.Usuario;
import com.dianova.dto.NotificacionDtos;
import com.dianova.dto.PaginaDto;
import com.dianova.exception.ReglaNegocioException;
import com.dianova.repository.NotificacionRepository;
import com.dianova.service.Consultas;
import com.dianova.security.Actual;
import com.dianova.security.UsuarioPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Punto unico de salida de correos, SMS y WhatsApp. Cada intento queda en
 * la tabla notificaciones con su resultado (ENVIADO, FALLIDO o SIMULADO).
 *
 * enviar() nunca lanza por un fallo del proveedor: lo registra como FALLIDO
 * y lo devuelve, y quien llama decide si eso es un error para el usuario.
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);
    private static final Set<String> ORDEN_PERMITIDO = Set.of("creadoEn", "canal", "estado");

    private final NotificacionRepository notificaciones;
    private final CanalCorreo correo;
    private final CanalTwilio twilio;

    public NotificacionService(NotificacionRepository notificaciones,
                               CanalCorreo correo,
                               CanalTwilio twilio) {
        this.notificaciones = notificaciones;
        this.correo = correo;
        this.twilio = twilio;
    }

    /** Un mensaje listo para enviar: el HTML solo se usa en el correo. */
    public record Mensaje(String asunto, String texto, String html) {
    }

    public Notificacion enviar(Usuario usuario, CanalNotificacion canal,
                               MotivoNotificacion motivo, Mensaje mensaje) {
        String destino = canal == CanalNotificacion.CORREO ? usuario.getCorreo() : usuario.getTelefono();
        if (destino == null || destino.isBlank()) {
            throw new ReglaNegocioException("canal",
                    "No hay telefono registrado: agregalo en tu perfil para recibir " + canal);
        }

        Notificacion registro = new Notificacion();
        registro.setUsuario(usuario);
        registro.setCanal(canal);
        registro.setMotivo(motivo);
        registro.setDestino(destino);
        registro.setAsunto(recortar(mensaje.asunto(), 150));

        if (!canalHabilitado(canal)) {
            registro.setEstado(EstadoNotificacion.SIMULADO);
            registro.setDetalle("Canal deshabilitado en la configuracion");
            log.info("[{} SIMULADO] para {}: {}", canal, destino, mensaje.texto());
            return notificaciones.save(registro);
        }

        try {
            String referencia = switch (canal) {
                case CORREO -> {
                    correo.enviar(destino, mensaje.asunto(), mensaje.texto(), mensaje.html());
                    yield null;
                }
                case SMS -> twilio.enviarSms(destino, mensaje.texto());
                case WHATSAPP -> twilio.enviarWhatsapp(destino, mensaje.texto());
            };
            registro.setEstado(EstadoNotificacion.ENVIADO);
            registro.setDetalle(referencia == null ? null : "SID " + referencia);
        } catch (Exception fallo) {
            log.warn("No se pudo enviar {} a {}: {}", canal, destino, fallo.getMessage());
            registro.setEstado(EstadoNotificacion.FALLIDO);
            registro.setDetalle(recortar(fallo.getMessage(), 500));
        }
        return notificaciones.save(registro);
    }

    /** Envia por todos los canales que se puedan sin interrumpir si uno falla. */
    public void enviarSiSePuede(Usuario usuario, CanalNotificacion canal,
                                MotivoNotificacion motivo, Mensaje mensaje) {
        try {
            enviar(usuario, canal, motivo, mensaje);
        } catch (ReglaNegocioException sinTelefono) {
            log.debug("Se omite {} para el usuario {}: sin telefono", canal, usuario.getId());
        }
    }

    /**
     * Bitacora paginada. El ADMIN ve todas y puede filtrar por usuario;
     * los demas roles solo ven las suyas (el filtro se fuerza aqui).
     */
    @Transactional(readOnly = true)
    public PaginaDto<NotificacionDtos.NotificacionDto> listar(Long usuarioId, String canal, String estado,
                                                              String q, Pageable pageable) {
        UsuarioPrincipal actual = Actual.usuario();
        Long filtroUsuario = actual.esAdmin() ? usuarioId : actual.getId();
        Pageable saneado = Consultas.sanear(pageable, ORDEN_PERMITIDO, "creadoEn");
        return PaginaDto.de(
                notificaciones.buscar(filtroUsuario, aEnum(CanalNotificacion.class, canal, "canal"),
                        aEnum(EstadoNotificacion.class, estado, "estado"), Consultas.limpiar(q), saneado),
                NotificacionDtos.NotificacionDto::de);
    }

    private boolean canalHabilitado(CanalNotificacion canal) {
        return canal == CanalNotificacion.CORREO ? correo.habilitado() : twilio.habilitado();
    }

    private static <E extends Enum<E>> E aEnum(Class<E> tipo, String valor, String campo) {
        String limpio = Consultas.limpiar(valor);
        if (limpio == null) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, limpio.toUpperCase());
        } catch (IllegalArgumentException invalido) {
            throw new ReglaNegocioException(campo, "Valor no valido para " + campo + ": " + limpio);
        }
    }

    private static String recortar(String texto, int max) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= max ? texto : texto.substring(0, max);
    }
}
