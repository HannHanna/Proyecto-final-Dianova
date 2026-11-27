package com.dianova.domain;

/**
 * Resultado de un envio. SIMULADO: el canal esta deshabilitado en la
 * configuracion (desarrollo local), el mensaje se registra pero no sale.
 */
public enum EstadoNotificacion {
    ENVIADO, FALLIDO, SIMULADO
}
