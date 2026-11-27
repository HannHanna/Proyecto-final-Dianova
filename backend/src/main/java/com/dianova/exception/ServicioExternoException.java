package com.dianova.exception;

/**
 * 503: un servicio externo (servidor de correo, Twilio) no respondio o
 * rechazo el envio. La operacion principal no se pierde: solo falla el aviso.
 */
public class ServicioExternoException extends RuntimeException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

    public ServicioExternoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
