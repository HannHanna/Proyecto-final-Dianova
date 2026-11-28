package com.dianova.service.notificacion;

import com.dianova.domain.MotivoNotificacion;

/**
 * Evento que publica el servicio cuando una accion del sistema debe avisar
 * al usuario. Se procesa DESPUES del commit y en otro hilo (AvisosListener),
 * asi la respuesta HTTP no espera al servidor de correo ni a Brevo.
 * token: el de verificacion (registro) o el de recuperacion (contrasena olvidada).
 */
public record AvisoEvento(MotivoNotificacion motivo, Long usuarioId, String token) {

    public static AvisoEvento bienvenida(Long usuarioId, String tokenVerificacion) {
        return new AvisoEvento(MotivoNotificacion.BIENVENIDA, usuarioId, tokenVerificacion);
    }

    public static AvisoEvento recuperacion(Long usuarioId, String tokenRecuperacion) {
        return new AvisoEvento(MotivoNotificacion.RECUPERACION, usuarioId, tokenRecuperacion);
    }
}
