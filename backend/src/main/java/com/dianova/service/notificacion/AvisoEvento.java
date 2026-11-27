package com.dianova.service.notificacion;

import com.dianova.domain.MotivoNotificacion;

/**
 * Evento que publica el servicio cuando una accion del sistema debe avisar
 * al usuario. Se procesa DESPUES del commit y en otro hilo (AvisosListener),
 * asi la respuesta HTTP no espera al servidor de correo ni a Twilio.
 */
public record AvisoEvento(MotivoNotificacion motivo, Long usuarioId, String tokenRecuperacion) {

    public static AvisoEvento bienvenida(Long usuarioId) {
        return new AvisoEvento(MotivoNotificacion.BIENVENIDA, usuarioId, null);
    }

    public static AvisoEvento recuperacion(Long usuarioId, String token) {
        return new AvisoEvento(MotivoNotificacion.RECUPERACION, usuarioId, token);
    }

    public static AvisoEvento contrasenaCambiada(Long usuarioId) {
        return new AvisoEvento(MotivoNotificacion.CONTRASENA_CAMBIADA, usuarioId, null);
    }
}
